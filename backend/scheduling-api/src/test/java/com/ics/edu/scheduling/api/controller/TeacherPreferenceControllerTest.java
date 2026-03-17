package com.ics.edu.scheduling.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ics.edu.scheduling.infrastructure.entity.TeacherPreferenceEntity;
import com.ics.edu.scheduling.infrastructure.repository.TeacherPreferenceJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TeacherPreferenceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TeacherPreferenceJpaRepository preferenceRepository;

    private String token;
    private TeacherPreferenceEntity testPreference;

    @BeforeEach
    void setUp() throws Exception {
        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"123456\"}"))
                .andReturn().getResponse().getContentAsString();
        
        int tokenStart = loginResponse.indexOf("\"token\":\"") + 9;
        int tokenEnd = loginResponse.indexOf("\"", tokenStart);
        if (tokenStart > 8 && tokenEnd > tokenStart) {
            token = loginResponse.substring(tokenStart, tokenEnd);
        }

        testPreference = new TeacherPreferenceEntity();
        testPreference.setId(1L);
        testPreference.setTeacherId(1L);
        testPreference.setSemesterId("2024-1");
        testPreference.setPreferenceType("UNAVAILABLE");
        testPreference.setDayOfWeek(1);
        testPreference.setStartPeriod(1);
        testPreference.setEndPeriod(2);
        testPreference.setPriority(1);
        testPreference.setWeight(1.0);
        testPreference.setIsActive(true);
        testPreference.setCreatedAt(LocalDateTime.now());
    }

    @Nested
    @DisplayName("按教师查询偏好测试")
    class GetByTeacherTests {

        @Test
        @DisplayName("正常查询应返回偏好列表")
        void validQuery_shouldReturnList() throws Exception {
            when(preferenceRepository.findByTeacherIdAndIsActiveTrue(1L))
                    .thenReturn(Arrays.asList(testPreference));

            mockMvc.perform(get("/api/v1/teacher-preferences/teacher/1")
                    .header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0].teacherId").value(1));
        }

        @Test
        @DisplayName("带学期参数查询应返回过滤结果")
        void withSemester_shouldReturnFiltered() throws Exception {
            when(preferenceRepository.findByTeacherIdAndSemesterId(1L, "2024-1"))
                    .thenReturn(Arrays.asList(testPreference));

            mockMvc.perform(get("/api/v1/teacher-preferences/teacher/1")
                    .param("semesterId", "2024-1")
                    .header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data[0].semesterId").value("2024-1"));
        }

        @Test
        @DisplayName("无数据应返回空列表")
        void noData_shouldReturnEmptyList() throws Exception {
            when(preferenceRepository.findByTeacherIdAndIsActiveTrue(anyLong()))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/v1/teacher-preferences/teacher/999")
                    .header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    @Nested
    @DisplayName("按学期查询偏好测试")
    class GetBySemesterTests {

        @Test
        @DisplayName("正常查询应返回偏好列表")
        void validQuery_shouldReturnList() throws Exception {
            when(preferenceRepository.findBySemesterIdAndIsActiveTrue("2024-1"))
                    .thenReturn(Arrays.asList(testPreference));

            mockMvc.perform(get("/api/v1/teacher-preferences/semester/2024-1")
                    .header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data[0].semesterId").value("2024-1"));
        }
    }

    @Nested
    @DisplayName("创建偏好测试")
    class CreatePreferenceTests {

        @Test
        @DisplayName("正常创建应返回偏好信息")
        void validCreate_shouldReturnPreference() throws Exception {
            when(preferenceRepository.save(any(TeacherPreferenceEntity.class)))
                    .thenReturn(testPreference);

            String requestBody = """
                {
                    "semesterId": "2024-1",
                    "preferenceType": "UNAVAILABLE",
                    "dayOfWeek": 1,
                    "startPeriod": 1,
                    "endPeriod": 2
                }
                """;

            mockMvc.perform(post("/api/v1/teacher-preferences")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.semesterId").value("2024-1"));
        }
    }

    @Nested
    @DisplayName("更新偏好测试")
    class UpdatePreferenceTests {

        @Test
        @DisplayName("正常更新应返回更新后的偏好")
        void validUpdate_shouldReturnUpdated() throws Exception {
            when(preferenceRepository.findById(1L)).thenReturn(Optional.of(testPreference));
            when(preferenceRepository.save(any(TeacherPreferenceEntity.class)))
                    .thenReturn(testPreference);

            String requestBody = """
                {
                    "dayOfWeek": 2,
                    "startPeriod": 3,
                    "endPeriod": 4
                }
                """;

            mockMvc.perform(put("/api/v1/teacher-preferences/1")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }
    }

    @Nested
    @DisplayName("删除偏好测试")
    class DeletePreferenceTests {

        @Test
        @DisplayName("正常删除应返回成功")
        void validDelete_shouldReturnSuccess() throws Exception {
            mockMvc.perform(delete("/api/v1/teacher-preferences/1")
                    .header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }

        @Test
        @DisplayName("按教师和学期删除应返回成功")
        void deleteByTeacherAndSemester_shouldReturnSuccess() throws Exception {
            mockMvc.perform(delete("/api/v1/teacher-preferences/teacher/1/semester/2024-1")
                    .header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }
    }

    @Nested
    @DisplayName("偏好预览测试")
    class PreviewTests {

        @Test
        @DisplayName("正常预览应返回偏好概览")
        void validPreview_shouldReturnOverview() throws Exception {
            when(preferenceRepository.findByTeacherIdAndSemesterId(1L, "2024-1"))
                    .thenReturn(Arrays.asList(testPreference));

            mockMvc.perform(get("/api/v1/teacher-preferences/preview/1")
                    .param("semesterId", "2024-1")
                    .header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.teacherId").value(1))
                    .andExpect(jsonPath("$.data.unavailableSlots").isArray());
        }
    }
}
