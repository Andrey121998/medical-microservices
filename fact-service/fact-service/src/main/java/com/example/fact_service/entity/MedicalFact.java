package com.example.fact_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_facts")
public class MedicalFact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId; // ID пациента
    private String factType; // VISIT, PRESCRIPTION, LAB_RESULT
    private String description; // Описание события
    private LocalDateTime eventDate; // Когда произошло
    private LocalDateTime createdAt; // Когда создана запись в БД

    // Пустой конструктор обязателен для JPA
    public MedicalFact() {}

    // Геттеры и сеттеры (можешь сгенерировать в IDEA: Alt+Insert -> Getter and Setter)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getFactType() { return factType; }
    public void setFactType(String factType) { this.factType = factType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getEventDate() { return eventDate; }
    public void setEventDate(LocalDateTime eventDate) { this.eventDate = eventDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}