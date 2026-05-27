package com.nt.appointment.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class AppointmentDTO {
    private Long id;
    private LocalDateTime appointmentTime;
    private String status;
    private String reason;
    private Map<String, Object> patient;
    private Map<String, Object> doctor;
}
