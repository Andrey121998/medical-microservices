package com.example.graph_service.repository;

import com.example.graph_service.entity.GraphNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GraphNodeRepository extends JpaRepository<GraphNode, Long> {
    // Найти все активные узлы конкретного пациента, отсортированные по дате
    List<GraphNode> findByPatientIdAndDeletedAtIsNullOrderByEventDateAsc(Long patientId);

    // Найти узел по ID факта
    Optional<GraphNode> findByFactId(Long factId);
}