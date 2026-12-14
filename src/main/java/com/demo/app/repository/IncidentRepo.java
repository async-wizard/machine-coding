package com.demo.app.repository;

import com.demo.app.model.Incident;

import java.util.List;

public interface IncidentRepo {
    Incident save(Incident incident);
    List<Incident> findAll();
}
