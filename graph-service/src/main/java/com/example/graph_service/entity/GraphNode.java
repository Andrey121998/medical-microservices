package com.example.graph_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "graph_nodes")
public class GraphNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long factId; // Ссылка на факт в первом сервисе
    private Long patientId;
    private String factType;
    private LocalDateTime eventDate;
    private Integer chainNumber; // Порядковый номер в цепочке
    private LocalDateTime registeredAt; // Когда узел создан
    private LocalDateTime deletedAt; // Когда узел удален (null, если активен)

    public GraphNode() {}

    // Геттеры и сеттеры (Alt+Insert -> Getter and Setter)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFactId() { return factId; }
    public void setFactId(Long factId) { this.factId = factId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getFactType() { return factType; }
    public void setFactType(String factType) { this.factType = factType; }
    public LocalDateTime getEventDate() { return eventDate; }
    public void setEventDate(LocalDateTime eventDate) { this.eventDate = eventDate; }
    public Integer getChainNumber() { return chainNumber; }
    public void setChainNumber(Integer chainNumber) { this.chainNumber = chainNumber; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}