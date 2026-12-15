package com.gatekeeper.apimanagementservice.dto;

import java.time.LocalTime;

public class HealthResponse {
    private String serviceStatus;
    private String databaseStatus;
    private LocalTime time;

    public HealthResponse(String serviceStatus, String databaseStatus, LocalTime time) {
        this.serviceStatus = serviceStatus;
        this.databaseStatus = databaseStatus;
        this.time = time;
    }

    public String getServiceStatus() {
        return serviceStatus;
    }

    public void setServiceStatus(String serviceStatus) {
        this.serviceStatus = serviceStatus;
    }

    public String getDatabaseStatus() {
        return databaseStatus;
    }

    public void setDatabaseStatus(String databaseStatus) {
        this.databaseStatus = databaseStatus;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }
}
