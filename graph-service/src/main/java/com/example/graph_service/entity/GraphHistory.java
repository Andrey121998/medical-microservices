package com.example.graph_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "graph_history")
public class GraphHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long factId;
    private String actionType; // "REGISTER", "DELETE", "CHAIN_UPDATE"
    private Integer oldChainNumber;
    private Integer newChainNumber;
    private LocalDateTime timestamp;

    public GraphHistory() {}

    // Геттеры и сеттеры (Alt+Insert)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFactId() { return factId; }
    public void setFactId(Long factId) { this.factId = factId; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public Integer getOldChainNumber() { return oldChainNumber; }
    public void setOldChainNumber(Integer oldChainNumber) { this.oldChainNumber = oldChainNumber; }
    public Integer getNewChainNumber() { return newChainNumber; }
    public void setNewChainNumber(Integer newChainNumber) { this.newChainNumber = newChainNumber; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}