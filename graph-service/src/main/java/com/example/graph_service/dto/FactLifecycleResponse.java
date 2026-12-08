package com.example.graph_service.dto;

import java.time.LocalDateTime;
import java.util.List;

public class FactLifecycleResponse {
    private Long factId;
    private LocalDateTime registeredAt;
    private Integer initialChainNumber;
    private List<ChainChange> chainChanges;
    private LocalDateTime deletedAt;

    public FactLifecycleResponse() {}

    // Геттеры и сеттеры
    public Long getFactId() { return factId; }
    public void setFactId(Long factId) { this.factId = factId; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
    public Integer getInitialChainNumber() { return initialChainNumber; }
    public void setInitialChainNumber(Integer initialChainNumber) { this.initialChainNumber = initialChainNumber; }
    public List<ChainChange> getChainChanges() { return chainChanges; }
    public void setChainChanges(List<ChainChange> chainChanges) { this.chainChanges = chainChanges; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    // Вложенный класс для изменений цепочки
    public static class ChainChange {
        private LocalDateTime timestamp;
        private Integer oldNumber;
        private Integer newNumber;

        public ChainChange(LocalDateTime timestamp, Integer oldNumber, Integer newNumber) {
            this.timestamp = timestamp;
            this.oldNumber = oldNumber;
            this.newNumber = newNumber;
        }
        // Геттеры и сеттеры (сгенерируй Alt+Insert)
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        public Integer getOldNumber() { return oldNumber; }
        public void setOldNumber(Integer oldNumber) { this.oldNumber = oldNumber; }
        public Integer getNewNumber() { return newNumber; }
        public void setNewNumber(Integer newNumber) { this.newNumber = newNumber; }
    }
}