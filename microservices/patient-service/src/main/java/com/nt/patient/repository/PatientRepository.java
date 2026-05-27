package com.nt.patient.repository;

import com.nt.patient.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    @Query("SELECT p.bloodGroup as bloodGroupType, COUNT(p) as count FROM Patient p GROUP BY p.bloodGroup")
    List<Map<String, Object>> getBloodGroupDistribution();
}
