package com.example.graph_service.dto;

import java.time.LocalDateTime;

public class FactDto {
    private Long id;
    private Long patientId;
    private String factType;
    private LocalDateTime eventDate;

    // Геттеры и сеттеры (Alt+Insert)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getFactType() { return factType; }
    public void setFactType(String factType) { this.factType = factType; }
    public LocalDateTime getEventDate() { return eventDate; }
    public void setEventDate(LocalDateTime eventDate) { this.eventDate = eventDate; }
}