package com.example.fact_service.controller;

import com.example.fact_service.entity.MedicalFact;
import com.example.fact_service.repository.MedicalFactRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.example.fact_service.dto.SyncRequest;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/facts")
public class FactController {

    private final MedicalFactRepository repository;

    public FactController(MedicalFactRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MedicalFact> getAllFacts() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public MedicalFact getFactById(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }
    // Удалить один факт по ID
    @GetMapping("/delete/{id}") // Используем GET для удобства тестирования из браузера
    public String deleteSingleFact(@PathVariable Long id) {
        MedicalFact fact = repository.findById(id).orElse(null);
        if (fact == null) {
            return "Факт с ID " + id + " не найден.";
        }

        repository.delete(fact);
        System.out.println("Первый сервис: удален факт с ID " + id);

        // Отправляем уведомление во второй сервис
        SyncRequest request = new SyncRequest();
        request.setFactIds(java.util.List.of(id));
        request.setAction("DELETE");

        try {
            new RestTemplate().postForObject("http://localhost:8082/api/graph/sync", request, String.class);
            return "Факт " + id + " успешно удален и уведомление отправлено.";
        } catch (Exception e) {
            return "Факт удален, но произошла ошибка при отправке уведомления: " + e.getMessage();
        }
    }
    // === НОВЫЙ МЕТОД ДЛЯ ОЧИСТКИ ВСЕГО ===
    @GetMapping("/clear-all")
    public String clearAllFacts() {
        // 1. Получаем все факты
        List<MedicalFact> allFacts = repository.findAll();
        if (allFacts.isEmpty()) {
            return "База первого сервиса уже пуста. Нечего удалять.";
        }

        // 2. Собираем их ID
        List<Long> idsToDelete = allFacts.stream().map(MedicalFact::getId).toList();

        // 3. Удаляем из базы первого сервиса
        repository.deleteAll();
        System.out.println("Первый сервис: удалено " + idsToDelete.size() + " фактов из БД.");

        // 4. Формируем запрос на синхронизацию во второй сервис
        SyncRequest request = new SyncRequest();
        request.setFactIds(idsToDelete);
        request.setAction("DELETE");

        // 5. Отправляем (используем new RestTemplate() прямо здесь для простоты)
        try {
            new RestTemplate().postForObject("http://localhost:8082/api/graph/sync", request, String.class);
            System.out.println("Первый сервис: уведомление об удалении успешно отправлено.");
        } catch (Exception e) {
            System.err.println("Ошибка отправки уведомления: " + e.getMessage());
        }

        return "Успешно удалено " + idsToDelete.size() + " фактов. ID отправлены во второй сервис: " + idsToDelete;
    }

}