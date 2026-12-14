package com.demo.app.model;

public class Incident {
    public  String id; // incident id
    public String serviceId;
    public Severity severity;
    public String title;
    public Status status;
    public NotificationStatus notificationStatus;

    public Incident(String id, String serviceId, Severity severity, String title) {
        this.id = id;
        this.serviceId = serviceId;
        this.severity = severity;
        this.title = title;
        this.status = Status.TRIGGERED;
    }
}
