package com.example.fact_service.repository;

import com.example.fact_service.entity.MedicalFact; // <-- Добавь этот импорт!
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicalFactRepository extends JpaRepository<MedicalFact, Long> {
}