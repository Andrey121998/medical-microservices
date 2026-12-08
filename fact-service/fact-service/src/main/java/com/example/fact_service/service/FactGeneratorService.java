package com.example.fact_service.service;

import com.example.fact_service.dto.SyncRequest;
import com.example.fact_service.entity.MedicalFact;
import com.example.fact_service.repository.MedicalFactRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class FactGeneratorService {

    private final MedicalFactRepository repository;
    private final RestTemplate restTemplate;
    private final Random random = new Random();

    // URL второго сервиса (мы его скоро создадим, он будет на 8082)
    private final String GRAPH_SERVICE_URL = "http://localhost:8082/api/graph/sync";

    public FactGeneratorService(MedicalFactRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    // @Scheduled(fixedRate = 10000) означает: запускать каждые 10 секунд (10000 мс)
    @Scheduled(fixedRate = 10000)
    public void generateFactsBatch() {
        List<MedicalFact> newFacts = new ArrayList<>();
        int batchSize = random.nextInt(3) + 1; // Генерируем от 1 до 3 фактов за раз

        for (int i = 0; i < batchSize; i++) {
            MedicalFact fact = new MedicalFact();
            fact.setPatientId((long) (random.nextInt(3) + 1)); // Пациенты с ID 1, 2, 3
            fact.setFactType(getRandomFactType());
            fact.setDescription("Сгенерированное событие: " + fact.getFactType());
            fact.setEventDate(LocalDateTime.now().minusMinutes(random.nextInt(60)));
            fact.setCreatedAt(LocalDateTime.now());
            newFacts.add(fact);
        }

        // 1. Сохраняем в нашу БД
        List<MedicalFact> savedFacts = repository.saveAll(newFacts);
        System.out.println("Сгенерировано и сохранено фактов: " + savedFacts.size());

        // 2. Собираем их ID и отправляем во второй сервис
        List<Long> factIds = savedFacts.stream().map(MedicalFact::getId).toList();

        SyncRequest request = new SyncRequest(factIds, "ADD");

        try {
            restTemplate.postForObject(GRAPH_SERVICE_URL, request, String.class);
            System.out.println("Уведомление успешно отправлено в Graph Service!");
        } catch (Exception e) {
            System.err.println("Ошибка при отправке в Graph Service (он еще не запущен?): " + e.getMessage());
        }
    }

    private String getRandomFactType() {
        String[] types = {"VISIT", "PRESCRIPTION", "LAB_RESULT"};
        return types[random.nextInt(types.length)];
    }
}