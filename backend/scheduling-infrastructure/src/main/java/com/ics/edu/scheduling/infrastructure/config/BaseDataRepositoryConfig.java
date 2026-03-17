package com.ics.edu.scheduling.infrastructure.config;

import com.ics.edu.scheduling.infrastructure.repository.InMemoryBaseDataRepository;
import com.ics.edu.scheduling.infrastructure.service.PersistentRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BaseDataRepositoryConfig {
    
    @Bean
    public InMemoryBaseDataRepository inMemoryBaseDataRepository(PersistentRepository persistentRepository) {
        return new InMemoryBaseDataRepository(persistentRepository);
    }
}
