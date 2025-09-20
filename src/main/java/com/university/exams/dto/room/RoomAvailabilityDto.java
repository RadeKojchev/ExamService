package com.university.exams.dto.room;

import com.university.exams.domain.Room;

public class RoomAvailabilityDto {
    public Long id;
    public String code;
    public Integer capacity;

    public static RoomAvailabilityDto of(Room r) {
        var dto = new RoomAvailabilityDto();
        dto.id = r.getId();
        dto.code = r.getCode();
        dto.capacity = r.getCapacity();
        return dto;
    }
}
