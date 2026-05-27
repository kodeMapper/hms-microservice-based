package com.nt.appointment.service;

import com.nt.appointment.client.DoctorClient;
import com.nt.appointment.client.PatientClient;
import com.nt.appointment.dto.AppointmentDTO;
import com.nt.appointment.dto.AppointmentRequest;
import com.nt.appointment.entity.Appointment;
import com.nt.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientClient patientClient;
    private final DoctorClient doctorClient;

    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAll(Sort.by(Sort.Direction.DESC, "appointmentTime"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AppointmentDTO createAppointment(AppointmentRequest request) {
        // Fetch names from other services to cache them
        Map<String, Object> patientData = patientClient.getPatientById(request.getPatientId());
        Map<String, Object> doctorData = doctorClient.getDoctorById(request.getDoctorId());
        
        String patientName = patientData != null && patientData.get("name") != null ? patientData.get("name").toString() : "Unknown";
        String doctorName = doctorData != null && doctorData.get("name") != null ? doctorData.get("name").toString() : "Unknown";

        Appointment appointment = new Appointment();
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setPatientId(request.getPatientId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setPatientName(patientName);
        appointment.setDoctorName(doctorName);
        
        Appointment saved = appointmentRepository.save(appointment);
        return convertToDTO(saved);
    }

    public AppointmentDTO convertToDTO(Appointment app) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(app.getId());
        dto.setAppointmentTime(app.getAppointmentTime());
        dto.setStatus(app.getStatus());
        dto.setReason(app.getReason());
        
        Map<String, Object> p = new HashMap<>();
        p.put("id", app.getPatientId());
        p.put("name", app.getPatientName());
        dto.setPatient(p);
        
        Map<String, Object> d = new HashMap<>();
        d.put("id", app.getDoctorId());
        d.put("name", app.getDoctorName());
        dto.setDoctor(d);
        
        return dto;
    }
}
