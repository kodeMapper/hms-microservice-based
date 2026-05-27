package com.nt.appointment.controller;

import com.nt.appointment.client.DoctorClient;
import com.nt.appointment.client.PatientClient;
import com.nt.appointment.dto.DashboardMetricsDTO;
import com.nt.appointment.dto.AppointmentDTO;
import com.nt.appointment.repository.AppointmentRepository;
import com.nt.appointment.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentService appointmentService;
    private final PatientClient patientClient;
    private final DoctorClient doctorClient;

    @GetMapping("/metrics")
    public DashboardMetricsDTO getMetrics() {
        DashboardMetricsDTO dto = new DashboardMetricsDTO();
        
        try {
            dto.setTotalPatients(patientClient.getPatientCount());
            dto.setBloodGroupDistribution(patientClient.getBloodGroupDistribution());
        } catch (Exception e) {
            System.err.println("Error calling patient service: " + e.getMessage());
        }

        try {
            dto.setActiveDoctors(doctorClient.getDoctorCount());
            dto.setTotalDepartments(doctorClient.getDepartmentCount());
        } catch (Exception e) {
            System.err.println("Error calling doctor service: " + e.getMessage());
        }

        // Count today's appointments
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        long todayCount = appointmentRepository.findAll().stream()
            .filter(a -> a.getAppointmentTime().isAfter(startOfDay) && a.getAppointmentTime().isBefore(endOfDay))
            .count();
        dto.setTodayAppointments(todayCount);

        // Upcoming appointments
        List<AppointmentDTO> upcoming = appointmentRepository.findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "appointmentTime")))
                .stream()
                .map(appointmentService::convertToDTO)
                .collect(Collectors.toList());
        dto.setUpcomingAppointments(upcoming);

        return dto;
    }
}
