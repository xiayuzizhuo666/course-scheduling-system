package com.ics.edu.scheduling.api;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest(classes = SchedulingApiApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void testLoginFlow() throws Exception {
        String loginBody = "{\"username\":\"admin\",\"password\":\"123456\"}";
        
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody))
            .andExpect(status().isOk())
            .andReturn();
        
        String response = result.getResponse().getContentAsString();
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.contains("\"code\":0") || response.contains("\"token\""));
    }

    @Test
    void testResourceOverview() throws Exception {
        mockMvc.perform(get("/api/v1/resources/overview"))
            .andExpect(status().isOk());
    }

    @Test
    void testGenerateTimetable() throws Exception {
        String generateBody = "{\"semesterId\":\"2024-2025-1\"}";
        
        mockMvc.perform(post("/api/v1/timetable/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(generateBody))
            .andExpect(status().isOk());
    }

    @Test
    void testGetTimetable() throws Exception {
        mockMvc.perform(get("/api/v1/timetable/2024-2025-1"))
            .andExpect(status().isOk());
    }

    @Test
    void testValidateTimetable() throws Exception {
        mockMvc.perform(post("/api/v1/timetable/2024-2025-1/validate")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    void testSemesterList() throws Exception {
        mockMvc.perform(get("/api/v1/semesters"))
            .andExpect(status().isOk());
    }

    @Test
    void testGetCurrentSemester() throws Exception {
        mockMvc.perform(get("/api/v1/semesters/current"))
            .andExpect(status().isOk());
    }

    @Test
    void testCreateSemester() throws Exception {
        String semesterBody = "{\"semesterId\":\"2025-2026-1\",\"name\":\"2025-2026学年第一学期\",\"startDate\":\"2025-09-01\",\"endDate\":\"2026-01-15\",\"teachingWeeks\":20}";
        
        mockMvc.perform(post("/api/v1/semesters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(semesterBody))
            .andExpect(status().isOk());
    }

    @Test
    void testNotificationUnreadCount() throws Exception {
        mockMvc.perform(get("/api/v1/notifications/unread-count"))
            .andExpect(status().isOk());
    }

    @Test
    void testExportPreview() throws Exception {
        String exportBody = "{\"semesterId\":\"2024-2025-1\",\"dimension\":\"ALL\"}";
        
        mockMvc.perform(post("/api/v1/export/preview")
                .contentType(MediaType.APPLICATION_JSON)
                .content(exportBody))
            .andExpect(status().isOk());
    }
}
