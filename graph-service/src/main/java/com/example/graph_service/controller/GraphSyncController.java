package com.example.graph_service.controller;

import com.example.graph_service.dto.SyncRequest;
import com.example.graph_service.service.GraphService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.graph_service.repository.GraphNodeRepository;
import com.example.graph_service.entity.GraphNode;

@RestController
@RequestMapping("/api/graph")
public class GraphSyncController {

    private final GraphService graphService;

    // Внедряем репозиторий через конструктор
    private final GraphNodeRepository nodeRepository;

    public GraphSyncController(GraphService graphService, GraphNodeRepository nodeRepository) {
        this.graphService = graphService;
        this.nodeRepository = nodeRepository;
    }

    @PostMapping("/sync")
    public ResponseEntity<String> sync(@RequestBody SyncRequest request) {
        System.out.println("Получен запрос на синхронизацию: " + request.getAction() + " для " + request.getFactIds().size() + " фактов.");
        graphService.processSync(request);
        return ResponseEntity.ok("Синхронизация успешна");
    }

    // Добавляем метод для просмотра всех узлов
    @GetMapping("/nodes")
    public java.util.List<GraphNode> getAllNodes() {
        return nodeRepository.findAll();
    }
    // Эндпоинт: Жизненный цикл факта
    @GetMapping("/facts/{factId}/lifecycle")
    public org.springframework.http.ResponseEntity<?> getFactLifecycle(@PathVariable Long factId) {
        try {
            return org.springframework.http.ResponseEntity.ok(graphService.getFactLifecycle(factId));
        } catch (RuntimeException e) {
            return org.springframework.http.ResponseEntity.status(404).body("Факт не найден");
        }
    }

    // Эндпоинт: Цепочка на дату
    @GetMapping("/patients/{patientId}/chain")
    public java.util.List<com.example.graph_service.entity.GraphNode> getChainOnDate(
            @PathVariable Long patientId,
            @RequestParam("date") @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime date) {
        return graphService.getPatientChainOnDate(patientId, date);
    }
}