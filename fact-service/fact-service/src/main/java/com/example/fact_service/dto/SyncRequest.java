package com.example.fact_service.dto;

import java.util.List;

public class SyncRequest {
    private List<Long> factIds;
    private String action; // "ADD" или "DELETE"

    public SyncRequest() {}

    public SyncRequest(List<Long> factIds, String action) {
        this.factIds = factIds;
        this.action = action;
    }

    // Геттеры и сеттеры (сгенерируй через Alt+Insert)
    public List<Long> getFactIds() { return factIds; }
    public void setFactIds(List<Long> factIds) { this.factIds = factIds; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
}