const jwt = require('jsonwebtoken');
const bcrypt = require('bcryptjs');

/** ---------- In-memory user store (replace with DB later) ---------- */
const usersById = new Map();
const usersByEmail = new Map();
let nextId = 1;

function createUser({ email, fullName, password }) {
  const id = `u_${nextId++}`;
  const passwordHash = bcrypt.hashSync(password, 10);
  const user = { id, email, fullName, passwordHash, roles: ['user'], active: true };
  usersById.set(id, user);
  usersByEmail.set(email.toLowerCase(), user);
  return user;
}

// Seed a demo user so Login works immediately if you want to skip Register
if (!usersByEmail.size) {
  createUser({ email: 'user@example.com', fullName: 'Demo User', password: 'secret' });
}

/** ---------- Helpers ---------- */
function fault(code, message) {
  return { Fault: { faultcode: code || 'tns:Server', faultstring: message || 'Server error' } };
}

// headers.SecurityHeader.token (allow case variants)
function getTokenFromHeaders(headers) {
  const h = headers && (headers.SecurityHeader || headers.securityheader);
  return h && (h.token || h.Token);
}

function requireToken(headers) {
  const token = getTokenFromHeaders(headers);
  if (!token) throw fault('tns:Auth', 'Missing token in SecurityHeader');
  try {
    return jwt.verify(token, process.env.JWT_SECRET);
  } catch {
    throw fault('tns:Auth', 'Invalid or expired token');
  }
}

/** ---------- SOAP Service ---------- */
module.exports = {
  AuthService: {
    AuthPort: {
      // Sanity check
      Ping(args) {
        return { echo: args.msg };
      },

      // RegisterUser(email, password, fullName) -> userId
      RegisterUser(args) {
        const { email, password, fullName } = args || {};
        if (!email || !password || !fullName) {
          throw fault('tns:Validation', 'email, password and fullName are required');
        }

        const key = String(email).toLowerCase();
        if (usersByEmail.has(key)) {
          throw fault('tns:Validation', 'Email already registered');
        }

        const user = createUser({ email, fullName, password });
        return { userId: user.id };
      },

      // LoginUser(email, password) -> token, expiresInSeconds
      LoginUser(args) {
        const { email, password } = args || {};
        if (!email || !password) throw fault('tns:Validation', 'email and password are required');

        const user = usersByEmail.get(String(email).toLowerCase());
        if (!user || !user.active) throw fault('tns:Auth', 'Invalid credentials');

        const ok = bcrypt.compareSync(password, user.passwordHash);
        if (!ok) throw fault('tns:Auth', 'Invalid credentials');

        // NOTE: sub = userId (not email) so we can authorize actions by user id
        const payload = { sub: user.id, email: user.email, roles: user.roles };
        const token = jwt.sign(payload, process.env.JWT_SECRET, { expiresIn: '10m' });

        return { token, expiresInSeconds: 600 };
      },

      // DeregisterUser(userId) [SECURED]
      // Only the same user (sub == userId) or role 'admin' may deregister.
      DeregisterUser(args, _cb, headers) {
        const { userId } = args || {};
        if (!userId) throw fault('tns:Validation', 'userId is required');

        const decoded = requireToken(headers);
        const isSelf = decoded.sub === userId;
        const isAdmin = Array.isArray(decoded.roles) && decoded.roles.includes('admin');
        if (!isSelf && !isAdmin) throw fault('tns:Auth', 'Not authorized to deregister this user');

        const user = usersById.get(userId);
        if (!user) throw fault('tns:NotFound', 'User not found');

        usersById.delete(userId);
        usersByEmail.delete(user.email.toLowerCase());

        return { success: true };
      },

      // Example secured op to demonstrate header handling
      SecureEcho(args, _cb, headers) {
        requireToken(headers); // just verifies
        return { text: args.text };
      }
    }
  }
};
