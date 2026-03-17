package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import com.ics.edu.scheduling.core.model.ExportRequest;
import com.ics.edu.scheduling.core.model.ExportResult;
import com.ics.edu.scheduling.api.service.ExcelExportService;
import com.ics.edu.scheduling.api.service.PdfExportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/export")
public class ExportController {

    private final ExcelExportService excelExportService;
    private final PdfExportService pdfExportService;

    public ExportController(ExcelExportService excelExportService, PdfExportService pdfExportService) {
        this.excelExportService = excelExportService;
        this.pdfExportService = pdfExportService;
    }

    @SaCheckPermission("export:excel")
    @PostMapping("/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestBody @Valid ExportRequestDto request) {
        ExportRequest exportRequest = new ExportRequest(
            request.semesterId(),
            ExportRequest.ExportDimension.valueOf(request.dimension()),
            request.entityIds() != null ? request.entityIds() : List.of(),
            ExportRequest.ExportFormat.EXCEL
        );
        
        ExportResult result = excelExportService.exportTimetable(exportRequest);
        
        if (!result.success()) {
            return ResponseEntity.badRequest().build();
        }
        
        String encodedFileName = URLEncoder.encode(result.fileName(), StandardCharsets.UTF_8)
            .replaceAll("\\+", "%20");
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(result.fileData());
    }

    @SaCheckPermission("export:pdf")
    @PostMapping("/pdf")
    public ResponseEntity<byte[]> exportPdf(@RequestBody @Valid ExportRequestDto request) {
        ExportRequest exportRequest = new ExportRequest(
            request.semesterId(),
            ExportRequest.ExportDimension.valueOf(request.dimension()),
            request.entityIds() != null ? request.entityIds() : List.of(),
            ExportRequest.ExportFormat.PDF
        );
        
        ExportResult result = pdfExportService.exportTimetable(exportRequest);
        
        if (!result.success()) {
            return ResponseEntity.badRequest().build();
        }
        
        String encodedFileName = URLEncoder.encode(result.fileName(), StandardCharsets.UTF_8)
            .replaceAll("\\+", "%20");
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
            .contentType(MediaType.APPLICATION_PDF)
            .body(result.fileData());
    }

    @SaCheckPermission("export:query")
    @PostMapping("/preview")
    public ApiResponse<ExportPreviewResponse> preview(@RequestBody @Valid ExportRequestDto request) {
        ExportRequest exportRequest = new ExportRequest(
            request.semesterId(),
            ExportRequest.ExportDimension.valueOf(request.dimension()),
            request.entityIds() != null ? request.entityIds() : List.of(),
            ExportRequest.ExportFormat.EXCEL
        );
        
        ExportResult result = excelExportService.exportTimetable(exportRequest);
        
        ExportPreviewResponse response = new ExportPreviewResponse(
            result.success(),
            result.fileName(),
            result.recordCount(),
            result.exportTimeMs(),
            result.errorMessage()
        );
        
        return ApiResponse.success(response, TraceContext.getOrCreateTraceId());
    }

    public record ExportRequestDto(
        @NotBlank String semesterId,
        @NotBlank String dimension,
        List<Long> entityIds
    ) {}

    public record ExportPreviewResponse(
        boolean success,
        String fileName,
        int recordCount,
        long exportTimeMs,
        String errorMessage
    ) {}
}
