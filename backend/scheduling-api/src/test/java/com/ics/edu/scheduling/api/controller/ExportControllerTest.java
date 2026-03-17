package com.ics.edu.scheduling.api.controller;

import com.ics.edu.scheduling.core.model.ExportRequest;
import com.ics.edu.scheduling.core.model.ExportResult;
import com.ics.edu.scheduling.infrastructure.repository.InMemoryBaseDataRepository;
import com.ics.edu.scheduling.infrastructure.service.PersistentRepository;
import com.ics.edu.scheduling.api.service.ExcelExportService;
import com.ics.edu.scheduling.api.service.PdfExportService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExcelExportService excelExportService;

    @MockBean
    private PdfExportService pdfExportService;

    @MockBean
    private PersistentRepository persistentRepository;

    @MockBean
    private InMemoryBaseDataRepository baseDataRepository;

    private String token;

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
    }

    @Nested
    @DisplayName("导出预览接口测试")
    class PreviewTests {

        @Test
        @DisplayName("正常请求应返回预览结果")
        void validRequest_shouldReturnPreview() throws Exception {
            ExportResult mockResult = ExportResult.success("test.xlsx", new byte[100], 10, 100L);
            when(excelExportService.exportTimetable(any(ExportRequest.class))).thenReturn(mockResult);

            mockMvc.perform(post("/api/v1/export/preview")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"semesterId\":\"2024-1\",\"dimension\":\"CLASS_GROUP\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.success").value(true))
                    .andExpect(jsonPath("$.data.fileName").value("test.xlsx"))
                    .andExpect(jsonPath("$.data.recordCount").value(10));
        }

        @Test
        @DisplayName("无课表数据应返回友好提示")
        void noData_shouldReturnFriendlyMessage() throws Exception {
            ExportResult mockResult = ExportResult.failure("该学期暂无课表数据，请先生成排课");
            when(excelExportService.exportTimetable(any(ExportRequest.class))).thenReturn(mockResult);

            mockMvc.perform(post("/api/v1/export/preview")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"semesterId\":\"2024-1\",\"dimension\":\"CLASS_GROUP\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.success").value(false))
                    .andExpect(jsonPath("$.data.errorMessage").value("该学期暂无课表数据，请先生成排课"));
        }

        @Test
        @DisplayName("空entityIds时应自动推断")
        void emptyEntityIds_shouldInfer() throws Exception {
            ExportResult mockResult = ExportResult.success("test.xlsx", new byte[100], 10, 100L);
            when(excelExportService.exportTimetable(any(ExportRequest.class))).thenReturn(mockResult);

            mockMvc.perform(post("/api/v1/export/preview")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"semesterId\":\"2024-1\",\"dimension\":\"CLASS_GROUP\",\"entityIds\":[]}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.success").value(true));
        }
    }

    @Nested
    @DisplayName("Excel导出接口测试")
    class ExcelExportTests {

        @Test
        @DisplayName("正常导出应返回文件")
        void validExport_shouldReturnFile() throws Exception {
            byte[] mockData = "test excel content".getBytes();
            ExportResult mockResult = ExportResult.success("班级课表-计科2201-20240101.xlsx", mockData, 10, 100L);
            when(excelExportService.exportTimetable(any(ExportRequest.class))).thenReturn(mockResult);

            mockMvc.perform(post("/api/v1/export/excel")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"semesterId\":\"2024-1\",\"dimension\":\"CLASS_GROUP\",\"entityIds\":[1]}"))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("Content-Disposition"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_OCTET_STREAM));
        }

        @Test
        @DisplayName("导出失败应返回400")
        void exportFailed_shouldReturn400() throws Exception {
            ExportResult mockResult = ExportResult.failure("导出失败");
            when(excelExportService.exportTimetable(any(ExportRequest.class))).thenReturn(mockResult);

            mockMvc.perform(post("/api/v1/export/excel")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"semesterId\":\"2024-1\",\"dimension\":\"CLASS_GROUP\"}"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PDF导出接口测试")
    class PdfExportTests {

        @Test
        @DisplayName("正常导出应返回PDF文件")
        void validExport_shouldReturnPdf() throws Exception {
            byte[] mockData = "%PDF-1.4 test content".getBytes();
            ExportResult mockResult = ExportResult.success("班级课表-计科2201-20240101.pdf", mockData, 10, 100L);
            when(pdfExportService.exportTimetable(any(ExportRequest.class))).thenReturn(mockResult);

            mockMvc.perform(post("/api/v1/export/pdf")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"semesterId\":\"2024-1\",\"dimension\":\"CLASS_GROUP\",\"entityIds\":[1]}"))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("Content-Disposition"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PDF));
        }
    }
}
