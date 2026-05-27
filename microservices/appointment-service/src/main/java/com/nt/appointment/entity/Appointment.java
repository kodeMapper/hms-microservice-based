package com.nt.appointment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString
@Table(name = "appointment")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime appointmentTime;

    @Column(nullable = false)
    private String status = "Confirmed";

    @Column(length = 255)
    private String reason;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // References to other microservices
    @Column(nullable = false)
    private Long patientId;

    @Column(nullable = false)
    private Long doctorId;
    
    // Cached names (as per user request: "Store IDs + cache patient/doctor names in the appointment")
    private String patientName;
    private String doctorName;
}
