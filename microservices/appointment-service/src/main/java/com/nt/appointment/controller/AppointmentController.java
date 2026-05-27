package com.nt.appointment.controller;

import com.nt.appointment.dto.AppointmentDTO;
import com.nt.appointment.dto.AppointmentRequest;
import com.nt.appointment.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    public List<AppointmentDTO> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    @PostMapping
    public AppointmentDTO createAppointment(@RequestBody AppointmentRequest request) {
        return appointmentService.createAppointment(request);
    }
}
