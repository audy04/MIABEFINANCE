package com.memoire.miabefinance.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Active les méthodes @Async (envoi d'e-mails) et les tâches planifiées (rapports).
 * Le pool de threads est configuré par spring.task.* dans application.yml.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfiguration {}
