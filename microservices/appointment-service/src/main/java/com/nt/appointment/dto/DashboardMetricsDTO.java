package com.nt.appointment.dto;

import lombok.Data;
import java.util.List;

@Data
public class DashboardMetricsDTO {
    private long totalPatients;
    private long activeDoctors;
    private long todayAppointments;
    private long totalDepartments;
    private Object bloodGroupDistribution;
    private List<AppointmentDTO> upcomingAppointments;
}
