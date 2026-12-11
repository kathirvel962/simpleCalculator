package com.calculator.dto;

import java.time.Instant;

/**
 * Response payload for the backend health check endpoint.
 */
public class HealthResponse {

    private String status;
    private String service;
    private Instant timestamp;
    private int historyCount;

    public HealthResponse() {
    }

    public HealthResponse(String status, String service, Instant timestamp, int historyCount) {
        this.status = status;
        this.service = service;
        this.timestamp = timestamp;
        this.historyCount = historyCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public int getHistoryCount() {
        return historyCount;
    }

    public void setHistoryCount(int historyCount) {
        this.historyCount = historyCount;
    }
}
