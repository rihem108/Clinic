package com.rihem.clinic.dto;

import java.time.LocalDateTime;

// One free block, e.g. 09:00 -> 09:30
public class SlotDTO {

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public SlotDTO() {}

    public SlotDTO(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
}
