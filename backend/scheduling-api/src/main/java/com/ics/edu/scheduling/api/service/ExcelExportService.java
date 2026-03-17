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
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExcelExportService implements TimetableExportService {

    private static final Logger log = LoggerFactory.getLogger(ExcelExportService.class);

    private final PersistentRepository persistentRepository;
    private final InMemoryBaseDataRepository baseDataRepository;
    
    private static final String[] DAY_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
    private static final String[] PERIOD_NAMES = {"", "第1节", "第2节", "第3节", "第4节", "第5节", "第6节", "第7节", "第8节"};

    public ExcelExportService(PersistentRepository persistentRepository, 
                              InMemoryBaseDataRepository baseDataRepository) {
        this.persistentRepository = persistentRepository;
        this.baseDataRepository = baseDataRepository;
    }

    @Override
    public ExportResult exportTimetable(ExportRequest request) {
        long startTime = System.currentTimeMillis();
        
        if (request == null) {
            return ExportResult.failure("导出请求不能为空");
        }
        
        if (request.semesterId() == null || request.semesterId().isBlank()) {
            return ExportResult.failure("学期ID不能为空");
        }
        
        try {
            List<LessonAssignment> allAssignments = persistentRepository.findAssignmentsBySemesterId(request.semesterId());
            
            if (allAssignments.isEmpty()) {
                return ExportResult.failure("该学期暂无课表数据，请先生成排课");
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
                    List<Long> entityIds = getOrInferEntityIds(request.entityIds(), 
                        allAssignments.stream().map(LessonAssignment::classGroupId).distinct().collect(Collectors.toList()));
                    
                    if (entityIds.isEmpty()) {
                        return ExportResult.failure("未找到可导出的班级数据");
                    }
                    
                    for (Long classId : entityIds) {
                        List<LessonAssignment> filtered = allAssignments.stream()
                            .filter(a -> a.classGroupId().equals(classId))
                            .collect(Collectors.toList());
                        if (!filtered.isEmpty()) {
                            ClassGroup classGroup = classMap.get(classId);
                            String entityName = classGroup != null ? classGroup.name() : "班级" + classId;
                            exportDataList.add(buildExportData(request.semesterId(), "班级", entityName, 
                                filtered, teacherMap, classMap, roomMap));
                        }
                    }
                }
                case TEACHER -> {
                    List<Long> entityIds = getOrInferEntityIds(request.entityIds(), 
                        allAssignments.stream().map(LessonAssignment::teacherId).distinct().collect(Collectors.toList()));
                    
                    if (entityIds.isEmpty()) {
                        return ExportResult.failure("未找到可导出的教师数据");
                    }
                    
                    for (Long teacherId : entityIds) {
                        List<LessonAssignment> filtered = allAssignments.stream()
                            .filter(a -> a.teacherId().equals(teacherId))
                            .collect(Collectors.toList());
                        if (!filtered.isEmpty()) {
                            Teacher teacher = teacherMap.get(teacherId);
                            String entityName = teacher != null ? teacher.name() : "教师" + teacherId;
                            exportDataList.add(buildExportData(request.semesterId(), "教师", entityName, 
                                filtered, teacherMap, classMap, roomMap));
                        }
                    }
                }
                case ROOM -> {
                    List<Long> entityIds = getOrInferEntityIds(request.entityIds(), 
                        allAssignments.stream().map(LessonAssignment::roomId).distinct().collect(Collectors.toList()));
                    
                    if (entityIds.isEmpty()) {
                        return ExportResult.failure("未找到可导出的教室数据");
                    }
                    
                    for (Long roomId : entityIds) {
                        List<LessonAssignment> filtered = allAssignments.stream()
                            .filter(a -> a.roomId().equals(roomId))
                            .collect(Collectors.toList());
                        if (!filtered.isEmpty()) {
                            Room room = roomMap.get(roomId);
                            String entityName = room != null ? room.code() : "教室" + roomId;
                            exportDataList.add(buildExportData(request.semesterId(), "教室", entityName, 
                                filtered, teacherMap, classMap, roomMap));
                        }
                    }
                }
                case ALL -> {
                    exportDataList.add(buildExportData(request.semesterId(), "全部", "完整课表", 
                        allAssignments, teacherMap, classMap, roomMap));
                }
            }
            
            if (exportDataList.isEmpty()) {
                return ExportResult.failure("没有符合条件的数据可供导出");
            }
            
            byte[] fileData = generateExcel(exportDataList);
            String fileName = generateFileName(request, exportDataList.get(0).entityName());
            
            long exportTime = System.currentTimeMillis() - startTime;
            int totalRecords = exportDataList.stream().mapToInt(d -> d.assignments().size()).sum();
            
            log.info("导出成功: 文件名={}, 记录数={}, 耗时={}ms", fileName, totalRecords, exportTime);
            
            return ExportResult.success(fileName, fileData, totalRecords, exportTime);
            
        } catch (IOException e) {
            log.error("导出IO异常: {}", e.getMessage(), e);
            return ExportResult.failure("文件生成失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("导出异常: {}", e.getMessage(), e);
            return ExportResult.failure("导出失败: " + e.getMessage());
        }
    }
    
    private List<Long> getOrInferEntityIds(List<Long> requestedIds, List<Long> availableIds) {
        if (requestedIds == null || requestedIds.isEmpty()) {
            return availableIds != null ? availableIds : new ArrayList<>();
        }
        return requestedIds;
    }
    
    @Override
    public String generateFileName(ExportRequest request, String entityName) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String dimensionName = switch (request.dimension()) {
            case CLASS_GROUP -> "班级课表";
            case TEACHER -> "教师课表";
            case ROOM -> "教室课表";
            case ALL -> "完整课表";
        };
        String safeEntityName = entityName != null ? entityName.replaceAll("[\\\\/:*?\"<>|]", "_") : "未知";
        return dimensionName + "-" + safeEntityName + "-" + date + ".xlsx";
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
            
            int dayIndex = Math.max(0, Math.min(a.dayOfWeek(), DAY_NAMES.length - 1));
            int periodIndex = Math.max(0, Math.min(a.period(), PERIOD_NAMES.length - 1));
            String timeSlot = DAY_NAMES[dayIndex] + " " + PERIOD_NAMES[periodIndex];
            
            details.add(new TimetableExportData.LessonAssignmentDetail(
                a.assignmentId(),
                a.courseName() != null ? a.courseName() : "未知课程",
                teacher != null ? teacher.name() : "未知教师",
                classGroup != null ? classGroup.name() : "未知班级",
                a.roomCode() != null ? a.roomCode() : "未知教室",
                timeSlot,
                a.dayOfWeek(),
                a.period()
            ));
        }
        
        return new TimetableExportData(semesterId, dimensionName, entityName, assignments, details);
    }
    
    private byte[] generateExcel(List<TimetableExportData> dataList) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle cellStyle = createCellStyle(workbook);
            
            for (TimetableExportData data : dataList) {
                Sheet sheet = workbook.createSheet(sanitizeSheetName(data.entityName()));
                
                createTitleRow(sheet, data, titleStyle);
                createHeaderRow(sheet, headerStyle);
                createDataRows(sheet, data, cellStyle);
                
                for (int i = 0; i < 6; i++) {
                    sheet.autoSizeColumn(i);
                }
            }
            
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    private void createTitleRow(Sheet sheet, TimetableExportData data, CellStyle style) {
        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(30);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(data.dimensionName() + "课表 - " + data.entityName() + " (" + data.semesterId() + ")");
        titleCell.setCellStyle(style);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));
    }
    
    private void createHeaderRow(Sheet sheet, CellStyle style) {
        Row headerRow = sheet.createRow(1);
        headerRow.setHeightInPoints(25);
        String[] headers = {"课程名称", "授课教师", "上课班级", "上课地点", "上课时间", "备注"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }
    
    private void createDataRows(Sheet sheet, TimetableExportData data, CellStyle style) {
        int rowNum = 2;
        for (TimetableExportData.LessonAssignmentDetail detail : data.details()) {
            Row row = sheet.createRow(rowNum++);
            row.setHeightInPoints(22);
            
            createCell(row, 0, detail.courseName(), style);
            createCell(row, 1, detail.teacherName(), style);
            createCell(row, 2, detail.className(), style);
            createCell(row, 3, detail.roomCode(), style);
            createCell(row, 4, detail.timeSlot(), style);
            createCell(row, 5, "", style);
        }
    }
    
    private void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }
    
    private CellStyle createHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        return style;
    }
    
    private CellStyle createTitleStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        return style;
    }
    
    private CellStyle createCellStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }
    
    private String sanitizeSheetName(String name) {
        if (name == null || name.isBlank()) return "Sheet";
        String sanitized = name.replaceAll("[\\\\/*?\\[\\]:]", "_");
        return sanitized.length() > 31 ? sanitized.substring(0, 31) : sanitized;
    }
}
