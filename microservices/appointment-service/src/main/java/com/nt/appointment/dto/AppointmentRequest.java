package com.nt.appointment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    private LocalDateTime appointmentTime;
    private String reason;
    private Long patientId;
    private Long doctorId;
}
