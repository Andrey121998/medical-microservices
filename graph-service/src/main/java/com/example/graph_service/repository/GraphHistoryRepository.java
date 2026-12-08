package com.example.graph_service.repository;

import com.example.graph_service.entity.GraphHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GraphHistoryRepository extends JpaRepository<GraphHistory, Long> {
    List<GraphHistory> findByFactIdOrderByTimestampAsc(Long factId);
}