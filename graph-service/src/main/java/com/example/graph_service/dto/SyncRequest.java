package com.example.graph_service.dto;

import java.util.List;

public class SyncRequest {
    private List<Long> factIds;
    private String action;

    public SyncRequest() {}

    public List<Long> getFactIds() { return factIds; }
    public void setFactIds(List<Long> factIds) { this.factIds = factIds; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
}