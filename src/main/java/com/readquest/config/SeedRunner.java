package com.readquest.config;

import com.readquest.services.SeedService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements CommandLineRunner {
    private final SeedService seedService;
    public SeedRunner(SeedService seedService) { this.seedService = seedService; }
    @Override public void run(String... args) { seedService.seedIfEmpty(); }
}