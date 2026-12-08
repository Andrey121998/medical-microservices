package com.example.fact_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // <-- Проверь этот импорт

@SpringBootApplication
@EnableScheduling // <-- ОБЯЗАТЕЛЬНО должна быть эта строчка
public class FactServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FactServiceApplication.class, args);
    }
}