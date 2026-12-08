package com.example.graph_service.service;

import com.example.graph_service.dto.FactDto;
import com.example.graph_service.dto.SyncRequest;
import com.example.graph_service.entity.GraphHistory;
import com.example.graph_service.entity.GraphNode;
import com.example.graph_service.repository.GraphHistoryRepository;
import com.example.graph_service.repository.GraphNodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GraphService {

    private final GraphNodeRepository nodeRepository;
    private final GraphHistoryRepository historyRepository;
    private final RestTemplate restTemplate;

    // Адрес первого сервиса
    private final String FACT_SERVICE_URL = "http://localhost:8081/facts/";

    public GraphService(GraphNodeRepository nodeRepository,
                        GraphHistoryRepository historyRepository,
                        RestTemplate restTemplate) {
        this.nodeRepository = nodeRepository;
        this.historyRepository = historyRepository;
        this.restTemplate = restTemplate;
    }

    public void processSync(SyncRequest request) {
        if ("ADD".equals(request.getAction())) {
            for (Long factId : request.getFactIds()) {
                processAddFact(factId);
            }
        } else if ("DELETE".equals(request.getAction())) {
            for (Long factId : request.getFactIds()) {
                processDeleteFact(factId);
            }
        }
    }

    private void processAddFact(Long factId) {
        // 1. Запрашиваем данные у Сервиса 1
        FactDto fact = restTemplate.getForObject(FACT_SERVICE_URL + factId, FactDto.class);
        if (fact == null) return;

        // 2. Считаем порядковый номер в цепочке
        List<GraphNode> existingNodes = nodeRepository.findByPatientIdAndDeletedAtIsNullOrderByEventDateAsc(fact.getPatientId());
        int chainNumber = existingNodes.size() + 1;

        // 3. Создаем узел
        GraphNode node = new GraphNode();
        node.setFactId(fact.getId());
        node.setPatientId(fact.getPatientId());
        node.setFactType(fact.getFactType());
        node.setEventDate(fact.getEventDate());
        node.setChainNumber(chainNumber);
        node.setRegisteredAt(LocalDateTime.now());

        nodeRepository.save(node);

        // 4. Пишем в историю
        GraphHistory history = new GraphHistory();
        history.setFactId(fact.getId());
        history.setActionType("REGISTER");
        history.setNewChainNumber(chainNumber);
        history.setTimestamp(LocalDateTime.now());
        historyRepository.save(history);

        System.out.println("Узел для факта " + factId + " добавлен. Номер в цепочке: " + chainNumber);
    }

    private void processDeleteFact(Long factId) {
        GraphNode node = nodeRepository.findByFactId(factId).orElse(null);
        if (node != null && node.getDeletedAt() == null) {
            node.setDeletedAt(LocalDateTime.now());
            nodeRepository.save(node);

            // 1. Записываем факт удаления
            GraphHistory historyDelete = new GraphHistory();
            historyDelete.setFactId(factId);
            historyDelete.setActionType("DELETE");
            historyDelete.setOldChainNumber(node.getChainNumber());
            historyDelete.setTimestamp(LocalDateTime.now());
            historyRepository.save(historyDelete);

            // 2. Сдвигаем цепочку для остальных фактов этого пациента
            List<GraphNode> patientNodes = nodeRepository.findByPatientIdAndDeletedAtIsNullOrderByEventDateAsc(node.getPatientId());
            for (GraphNode n : patientNodes) {
                if (n.getChainNumber() > node.getChainNumber()) {
                    int oldNum = n.getChainNumber();
                    int newNum = oldNum - 1;
                    n.setChainNumber(newNum);
                    nodeRepository.save(n);

                    // Записываем изменение номера в историю
                    GraphHistory historyUpdate = new GraphHistory();
                    historyUpdate.setFactId(n.getFactId());
                    historyUpdate.setActionType("CHAIN_UPDATE");
                    historyUpdate.setOldChainNumber(oldNum);
                    historyUpdate.setNewChainNumber(newNum);
                    historyUpdate.setTimestamp(LocalDateTime.now());
                    historyRepository.save(historyUpdate);
                }
            }
            System.out.println("Узел для факта " + factId + " удален. Цепочка перестроена.");
        }
    }
    public com.example.graph_service.dto.FactLifecycleResponse getFactLifecycle(Long factId) {
        com.example.graph_service.entity.GraphNode node = nodeRepository.findByFactId(factId)
                .orElseThrow(() -> new RuntimeException("Факт не найден в графе"));

        com.example.graph_service.dto.FactLifecycleResponse response = new com.example.graph_service.dto.FactLifecycleResponse();
        response.setFactId(factId);
        response.setRegisteredAt(node.getRegisteredAt());
        response.setInitialChainNumber(node.getChainNumber());
        response.setDeletedAt(node.getDeletedAt());

        // Ищем историю изменений номера в цепочке для этого факта
        java.util.List<com.example.graph_service.entity.GraphHistory> historyList =
                historyRepository.findByFactIdOrderByTimestampAsc(factId);

        java.util.List<com.example.graph_service.dto.FactLifecycleResponse.ChainChange> changes = new java.util.ArrayList<>();
        for (com.example.graph_service.entity.GraphHistory h : historyList) {
            if ("CHAIN_UPDATE".equals(h.getActionType())) {
                changes.add(new com.example.graph_service.dto.FactLifecycleResponse.ChainChange(
                        h.getTimestamp(), h.getOldChainNumber(), h.getNewChainNumber()
                ));
            }
        }
        response.setChainChanges(changes);

        return response;
    }

    // 2. Актуальная цепочка на дату для пациента
    public java.util.List<com.example.graph_service.entity.GraphNode> getPatientChainOnDate(Long patientId, java.time.LocalDateTime date) {
        // Получаем все узлы пациента (включая удаленные)
        java.util.List<com.example.graph_service.entity.GraphNode> allNodes =
                nodeRepository.findAll().stream()
                        .filter(n -> n.getPatientId().equals(patientId))
                        .toList();

        return allNodes.stream()
                // Условие: событие произошло ДО или В указанную дату
                .filter(n -> n.getEventDate().isBefore(date) || n.getEventDate().isEqual(date))
                // Условие: на указанную дату факт еще не был удален
                .filter(n -> n.getDeletedAt() == null || n.getDeletedAt().isAfter(date))
                // Сортируем по дате события
                .sorted(java.util.Comparator.comparing(com.example.graph_service.entity.GraphNode::getEventDate))
                .toList();
    }
}