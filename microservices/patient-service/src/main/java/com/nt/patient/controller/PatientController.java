package com.nt.patient.controller;

import com.nt.patient.entity.Patient;
import com.nt.patient.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    @GetMapping
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @PostMapping
    public Patient createPatient(@RequestBody Patient patient) {
        return patientRepository.save(patient);
    }

    @GetMapping("/{id}")
    public Patient getPatientById(@PathVariable Long id) {
        return patientRepository.findById(id).orElseThrow(() -> new RuntimeException("Patient not found"));
    }

    @GetMapping("/count")
    public Long getPatientCount() {
        return patientRepository.count();
    }

    @GetMapping("/blood-groups")
    public Object getBloodGroupDistribution() {
        return patientRepository.getBloodGroupDistribution();
    }
}
