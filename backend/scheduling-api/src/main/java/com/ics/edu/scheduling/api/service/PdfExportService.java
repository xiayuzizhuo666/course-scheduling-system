package com.ics.edu.scheduling.api.service;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.model.ExportRequest;
import com.ics.edu.scheduling.core.model.ExportResult;
import com.ics.edu.scheduling.core.model.TimetableExportData;
import com.ics.edu.scheduling.core.service.TimetableExportService;
import com.ics.edu.scheduling.infrastructure.repository.InMemoryBaseDataRepository;
import com.ics.edu.scheduling.infrastructure.service.PersistentRepository;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class PdfExportService implements TimetableExportService {

    private static final Logger log = LoggerFactory.getLogger(PdfExportService.class);
    
    private final PersistentRepository persistentRepository;
    private final InMemoryBaseDataRepository baseDataRepository;
    
    private static final String[] DAY_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
    private static final String[] PERIOD_NAMES = {"", "第1节", "第2节", "第3节", "第4节", "第5节", "第6节", "第7节", "第8节", "第9节", "第10节", "第11节", "第12节"};
    
    private static final DeviceRgb PRIMARY_COLOR = new DeviceRgb(255, 107, 53);
    private static final DeviceRgb HEADER_BG = new DeviceRgb(45, 55, 72);
    private static final DeviceRgb ROW_ALT_BG = new DeviceRgb(247, 250, 252);
    private static final DeviceRgb BORDER_COLOR = new DeviceRgb(226, 232, 240);
    
    private PdfFont chineseFont;

    public PdfExportService(PersistentRepository persistentRepository,
                            InMemoryBaseDataRepository baseDataRepository) {
        this.persistentRepository = persistentRepository;
        this.baseDataRepository = baseDataRepository;
        initChineseFont();
    }
    
    private void initChineseFont() {
        try {
            ClassPathResource fontResource = new ClassPathResource("fonts/NotoSansSC-Regular.ttf");
            if (fontResource.exists()) {
                try (InputStream is = fontResource.getInputStream()) {
                    byte[] fontBytes = is.readAllBytes();
                    chineseFont = PdfFontFactory.createFont(fontBytes, PdfEncodings.IDENTITY_H, 
                        PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
                    log.info("已加载嵌入式中文字体");
                }
            } else {
                String[] fontPaths = {
                    "C:/Windows/Fonts/msyh.ttc",
                    "C:/Windows/Fonts/simhei.ttf",
                    "C:/Windows/Fonts/simsun.ttc",
                    "/System/Library/Fonts/PingFang.ttc",
                    "/usr/share/fonts/truetype/wqy/wqy-microhei.ttc"
                };
                for (String path : fontPaths) {
                    try {
                        java.io.File fontFile = new java.io.File(path);
                        if (fontFile.exists()) {
                            chineseFont = PdfFontFactory.createFont(path, PdfEncodings.IDENTITY_H,
                                PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
                            log.info("已加载系统字体: {}", path);
                            break;
                        }
                    } catch (Exception e) {
                        log.debug("字体加载失败 {}: {}", path, e.getMessage());
                    }
                }
            }
            if (chineseFont == null) {
                log.warn("未找到中文字体，将使用默认字体");
            }
        } catch (Exception e) {
            log.warn("字体初始化失败: {}", e.getMessage());
        }
    }

    @Override
    public ExportResult exportTimetable(ExportRequest request) {
        long startTime = System.currentTimeMillis();
        AtomicInteger processedCount = new AtomicInteger(0);
        
        try {
            log.info("开始PDF导出, 学期: {}, 维度: {}", request.semesterId(), request.dimension());
            
            List<LessonAssignment> allAssignments = persistentRepository.findAssignmentsBySemesterId(request.semesterId());
            
            if (allAssignments.isEmpty()) {
                log.warn("学期 {} 无课表数据", request.semesterId());
                return ExportResult.failure("该学期暂无课表数据，请先生成课表");
            }
            
            Map<Long, Teacher> teacherMap = baseDataRepository.teachers().stream()
                .collect(Collectors.toMap(Teacher::id, t -> t));
            Map<Long, ClassGroup> classMap = baseDataRepository.classGroups().stream()
                .collect(Collectors.toMap(ClassGroup::id, c -> c));
            Map<Long, Room> roomMap = baseDataRepository.rooms().stream()
                .collect(Collectors.toMap(Room::id, r -> r));
            
            List<TimetableExportData> exportDataList = new ArrayList<>();
            
            switch (request.dimension()) {
                case CLASS_GROUP -> {
                    List<Long> classIds = request.entityIds() != null && !request.entityIds().isEmpty() 
                        ? request.entityIds() 
                        : classMap.keySet().stream().toList();
                    for (Long classId : classIds) {
                        List<LessonAssignment> filtered = allAssignments.stream()
                            .filter(a -> a.classGroupId().equals(classId))
                            .sorted(Comparator.comparing(LessonAssignment::dayOfWeek)
                                .thenComparing(LessonAssignment::period))
                            .collect(Collectors.toList());
                        if (!filtered.isEmpty()) {
                            ClassGroup classGroup = classMap.get(classId);
                            String entityName = classGroup != null ? classGroup.name() : "班级" + classId;
                            exportDataList.add(buildExportData(request.semesterId(), "班级课表", entityName, 
                                filtered, teacherMap, classMap, roomMap));
                            processedCount.addAndGet(filtered.size());
                        }
                    }
                }
                case TEACHER -> {
                    List<Long> teacherIds = request.entityIds() != null && !request.entityIds().isEmpty() 
                        ? request.entityIds() 
                        : teacherMap.keySet().stream().toList();
                    for (Long teacherId : teacherIds) {
                        List<LessonAssignment> filtered = allAssignments.stream()
                            .filter(a -> a.teacherId().equals(teacherId))
                            .sorted(Comparator.comparing(LessonAssignment::dayOfWeek)
                                .thenComparing(LessonAssignment::period))
                            .collect(Collectors.toList());
                        if (!filtered.isEmpty()) {
                            Teacher teacher = teacherMap.get(teacherId);
                            String entityName = teacher != null ? teacher.name() : "教师" + teacherId;
                            exportDataList.add(buildExportData(request.semesterId(), "教师课表", entityName, 
                                filtered, teacherMap, classMap, roomMap));
                            processedCount.addAndGet(filtered.size());
                        }
                    }
                }
                case ROOM -> {
                    List<Long> roomIds = request.entityIds() != null && !request.entityIds().isEmpty() 
                        ? request.entityIds() 
                        : roomMap.keySet().stream().toList();
                    for (Long roomId : roomIds) {
                        List<LessonAssignment> filtered = allAssignments.stream()
                            .filter(a -> a.roomId().equals(roomId))
                            .sorted(Comparator.comparing(LessonAssignment::dayOfWeek)
                                .thenComparing(LessonAssignment::period))
                            .collect(Collectors.toList());
                        if (!filtered.isEmpty()) {
                            Room room = roomMap.get(roomId);
                            String entityName = room != null ? room.code() : "教室" + roomId;
                            exportDataList.add(buildExportData(request.semesterId(), "教室课表", entityName, 
                                filtered, teacherMap, classMap, roomMap));
                            processedCount.addAndGet(filtered.size());
                        }
                    }
                }
                case ALL -> {
                    List<LessonAssignment> sorted = allAssignments.stream()
                        .sorted(Comparator.comparing(LessonAssignment::dayOfWeek)
                            .thenComparing(LessonAssignment::period))
                        .collect(Collectors.toList());
                    exportDataList.add(buildExportData(request.semesterId(), "完整课表", "全校课表", 
                        sorted, teacherMap, classMap, roomMap));
                    processedCount.set(sorted.size());
                }
            }
            
            if (exportDataList.isEmpty()) {
                return ExportResult.failure("未找到符合条件的课表数据");
            }
            
            log.info("开始生成PDF, 数据量: {} 条", processedCount.get());
            byte[] fileData = generatePdf(exportDataList);
            String fileName = generateFileName(request, 
                exportDataList.size() == 1 ? exportDataList.get(0).entityName() : "汇总");
            
            long exportTime = System.currentTimeMillis() - startTime;
            int totalRecords = exportDataList.stream().mapToInt(d -> d.assignments().size()).sum();
            
            log.info("PDF导出完成, 文件大小: {} KB, 耗时: {} ms, 记录数: {}", 
                fileData.length / 1024, exportTime, totalRecords);
            
            return ExportResult.success(fileName, fileData, totalRecords, exportTime);
            
        } catch (OutOfMemoryError e) {
            log.error("PDF导出内存溢出: {}", e.getMessage());
            System.gc();
            return ExportResult.failure("导出数据量过大，请尝试分批导出");
        } catch (Exception e) {
            log.error("PDF导出失败", e);
            return ExportResult.failure("导出失败: " + e.getMessage());
        }
    }
    
    @Override
    public String generateFileName(ExportRequest request, String entityName) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String dimensionName = switch (request.dimension()) {
            case CLASS_GROUP -> "班级课表";
            case TEACHER -> "教师课表";
            case ROOM -> "教室课表";
            case ALL -> "全校课表";
        };
        return dimensionName + "_" + entityName + "_" + date + ".pdf";
    }
    
    private TimetableExportData buildExportData(String semesterId, String dimensionName, String entityName,
                                                  List<LessonAssignment> assignments,
                                                  Map<Long, Teacher> teacherMap,
                                                  Map<Long, ClassGroup> classMap,
                                                  Map<Long, Room> roomMap) {
        List<TimetableExportData.LessonAssignmentDetail> details = new ArrayList<>();
        
        for (LessonAssignment a : assignments) {
            Teacher teacher = teacherMap.get(a.teacherId());
            ClassGroup classGroup = classMap.get(a.classGroupId());
            Room room = roomMap.get(a.roomId());
            
            String timeSlot = DAY_NAMES[Math.min(a.dayOfWeek(), 7)] + " " + 
                PERIOD_NAMES[Math.min(a.period(), 12)];
            
            details.add(new TimetableExportData.LessonAssignmentDetail(
                a.assignmentId(),
                a.courseName(),
                teacher != null ? teacher.name() : "待定",
                classGroup != null ? classGroup.name() : "待定",
                a.roomCode(),
                timeSlot,
                a.dayOfWeek(),
                a.period()
            ));
        }
        
        return new TimetableExportData(semesterId, dimensionName, entityName, assignments, details);
    }
    
    private byte[] generatePdf(List<TimetableExportData> dataList) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            pdfDoc.getDocumentInfo().setTitle("课程表");
            pdfDoc.getDocumentInfo().setAuthor("智慧排课系统");
            pdfDoc.getDocumentInfo().setCreator("Scheduling System v2.0");
            
            Document document = new Document(pdfDoc, PageSize.A4.rotate());
            document.setMargins(40, 40, 40, 40);
            
            for (int i = 0; i < dataList.size(); i++) {
                TimetableExportData data = dataList.get(i);
                
                if (i > 0) {
                    document.add(new Paragraph("\n").setMarginBottom(20));
                }
                
                addDocumentHeader(document, data);
                addTimetableTable(document, data);
                addDocumentFooter(document, data);
                
                if (i < dataList.size() - 1) {
                    pdfDoc.addNewPage();
                }
            }
            
            document.close();
            return outputStream.toByteArray();
        }
    }
    
    private void addDocumentHeader(Document document, TimetableExportData data) {
        Paragraph title = createParagraph(data.dimensionName() + " - " + data.entityName(), 20, true)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(5);
        document.add(title);
        
        Paragraph subtitle = createParagraph("学期: " + data.semesterId() + " | 生成时间: " + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), 10, false)
            .setTextAlignment(TextAlignment.CENTER)
            .setFontColor(ColorConstants.GRAY)
            .setMarginBottom(15);
        document.add(subtitle);
    }
    
    private void addTimetableTable(Document document, TimetableExportData data) {
        float[] columnWidths = {8, 18, 12, 15, 10, 12, 10, 15};
        Table table = new Table(UnitValue.createPercentArray(columnWidths))
            .setWidth(UnitValue.createPercentValue(100))
            .setHorizontalAlignment(HorizontalAlignment.CENTER)
            .setBorder(new SolidBorder(BORDER_COLOR, 1));
        
        addTableHeader(table);
        addTableData(table, data);
        
        document.add(table);
    }
    
    private void addTableHeader(Table table) {
        String[] headers = {"序号", "课程名称", "授课教师", "上课班级", "教室", "上课时间", "星期", "备注"};
        
        for (String header : headers) {
            Cell cell = new Cell()
                .add(createParagraph(header, 10, true).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(HEADER_BG)
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(8)
                .setBorder(new SolidBorder(BORDER_COLOR, 1));
            table.addHeaderCell(cell);
        }
    }
    
    private void addTableData(Table table, TimetableExportData data) {
        int rowNum = 0;
        for (TimetableExportData.LessonAssignmentDetail detail : data.details()) {
            rowNum++;
            boolean isAltRow = rowNum % 2 == 0;
            
            addDataCell(table, String.valueOf(rowNum), isAltRow, 10);
            addDataCell(table, detail.courseName(), isAltRow, 10);
            addDataCell(table, detail.teacherName(), isAltRow, 10);
            addDataCell(table, detail.className(), isAltRow, 10);
            addDataCell(table, detail.roomCode(), isAltRow, 10);
            addDataCell(table, detail.timeSlot(), isAltRow, 10);
            addDataCell(table, DAY_NAMES[Math.min(detail.dayOfWeek(), 7)], isAltRow, 10);
            addDataCell(table, "", isAltRow, 10);
        }
        
        if (data.details().isEmpty()) {
            Cell emptyCell = new Cell(1, 8)
                .add(createParagraph("暂无课表数据", 12, false).setFontColor(ColorConstants.GRAY))
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(20);
            table.addCell(emptyCell);
        }
    }
    
    private void addDataCell(Table table, String text, boolean isAltRow, int fontSize) {
        Cell cell = new Cell()
            .add(createParagraph(text != null ? text : "", fontSize, false))
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(6)
            .setBorder(new SolidBorder(BORDER_COLOR, 0.5f));
        
        if (isAltRow) {
            cell.setBackgroundColor(ROW_ALT_BG);
        }
        
        table.addCell(cell);
    }
    
    private void addDocumentFooter(Document document, TimetableExportData data) {
        Paragraph footer = createParagraph(
            "共 " + data.details().size() + " 条记录 | " +
            "智慧排课系统 v2.0 自动生成", 9, false)
            .setTextAlignment(TextAlignment.RIGHT)
            .setFontColor(ColorConstants.GRAY)
            .setMarginTop(15);
        document.add(footer);
    }
    
    private Paragraph createParagraph(String text, float fontSize, boolean bold) {
        Paragraph p = new Paragraph(text);
        if (chineseFont != null) {
            p.setFont(chineseFont);
        }
        p.setFontSize(fontSize);
        if (bold) {
            p.setBold();
        }
        return p;
    }
}
