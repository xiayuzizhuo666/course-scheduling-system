package com.ics.edu.scheduling.infrastructure.config;

import com.ics.edu.scheduling.infrastructure.repository.ClassGroupJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.CourseJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.DataHistoryJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.RoomJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.TeacherJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.TimetableAssignmentJpaRepository;
import com.ics.edu.scheduling.infrastructure.service.InMemoryPersistentRepository;
import com.ics.edu.scheduling.infrastructure.service.JpaPersistentRepository;
import com.ics.edu.scheduling.infrastructure.service.PersistentRepository;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EntityScan("com.ics.edu.scheduling.infrastructure.entity")
@EnableJpaRepositories(basePackages = "com.ics.edu.scheduling.infrastructure.repository")
@EnableTransactionManagement
public class RepositoryConfig {
    
    @Bean
    @Primary
    @ConditionalOnProperty(name = "scheduling.storage.type", havingValue = "jpa", matchIfMissing = false)
    public PersistentRepository jpaPersistentRepository(TeacherJpaRepository teacherJpaRepository,
                                                        RoomJpaRepository roomJpaRepository,
                                                        ClassGroupJpaRepository classGroupJpaRepository,
                                                        CourseJpaRepository courseJpaRepository,
                                                        TimetableAssignmentJpaRepository assignmentJpaRepository,
                                                        DataHistoryJpaRepository historyJpaRepository) {
        return new JpaPersistentRepository(teacherJpaRepository, roomJpaRepository,
                                           classGroupJpaRepository, courseJpaRepository,
                                           assignmentJpaRepository, historyJpaRepository);
    }
    
    @Bean
    @ConditionalOnProperty(name = "scheduling.storage.type", havingValue = "memory", matchIfMissing = true)
    public PersistentRepository inMemoryPersistentRepository() {
        return new InMemoryPersistentRepository();
    }
}
