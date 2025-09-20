// require('dotenv').config();
// const http = require('http');
// const fs = require('fs');
// const path = require('path');
// const soap = require('soap');

// const PORT = process.env.PORT || 9090;

// // load WSDL
// const authWsdl = fs.readFileSync(path.join(__dirname, 'wsdl', 'auth.wsdl'), 'utf8');
// const authService = require('./services/authService');

// // create server
// const server = http.createServer((req, res) => {
//   if (req.url === '/health') {
//     res.writeHead(200, { 'Content-Type': 'text/plain' });
//     res.end('ok');
//     return;
//   }
//   res.writeHead(404, { 'Content-Type': 'text/plain' });
//   res.end('Not found');
// });

// server.listen(PORT, () => {
//   soap.listen(server, '/ws/auth', authService, authWsdl);
//   console.log(`SOAP server running at http://localhost:${PORT}/ws/auth?wsdl`);
// });

require('dotenv').config();
const http = require('http');
const fs = require('fs');
const path = require('path');
const soap = require('soap');

const PORT = process.env.PORT || 9090;

// Load WSDLs
const authWsdl = fs.readFileSync(path.join(__dirname, 'wsdl', 'auth.wsdl'), 'utf8');
const examWsdl = fs.readFileSync(path.join(__dirname, 'wsdl', 'exam.wsdl'), 'utf8');

// Load service implementations
const authService = require('./services/authService');
const examService = require('./services/examService');

// HTTP server
const server = http.createServer((req, res) => {
  if (req.url === '/health') { res.writeHead(200); res.end('ok'); return; }
  res.writeHead(404); res.end('Not found');
});

server.listen(PORT, () => {
  soap.listen(server, '/ws/auth', authService, authWsdl);
  soap.listen(server, '/ws/exam', examService, examWsdl);
  console.log(`SOAP running:
    console.log('auth.wsdl bytes:', authWsdl.length);
console.log('exam.wsdl bytes:', examWsdl.length);

  - Auth WSDL:  http://localhost:${PORT}/ws/auth?wsdl
  - Exam WSDL:  http://localhost:${PORT}/ws/exam?wsdl`);
});
