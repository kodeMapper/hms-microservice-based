package com.nt.appointment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "patient-service")
public interface PatientClient {
    @GetMapping("/patients/{id}")
    Map<String, Object> getPatientById(@PathVariable("id") Long id);
    
    @GetMapping("/patients/count")
    Long getPatientCount();

    @GetMapping("/patients/blood-groups")
    Object getBloodGroupDistribution();
}
