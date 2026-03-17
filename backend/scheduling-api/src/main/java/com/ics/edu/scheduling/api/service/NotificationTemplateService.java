package com.ics.edu.scheduling.api.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationTemplateService {

    public static final String TEMPLATE_SCHEDULE_COMPLETE = "SCHEDULE_COMPLETE";
    public static final String TEMPLATE_SCHEDULE_CHANGE = "SCHEDULE_CHANGE";
    public static final String TEMPLATE_CONFLICT_WARNING = "CONFLICT_WARNING";
    
    private final Map<String, NotificationTemplate> templates = new ConcurrentHashMap<>();
    
    public NotificationTemplateService() {
        initDefaultTemplates();
    }
    
    private void initDefaultTemplates() {
        registerTemplate(TEMPLATE_SCHEDULE_COMPLETE,
            "排课完成通知 - {semesterId}",
            "尊敬的用户，{semesterId}学期的排课工作已完成，请登录系统查看您的课表安排。");
        
        registerTemplate(TEMPLATE_SCHEDULE_CHANGE,
            "课表变更通知 - {semesterId}",
            "尊敬的用户，{semesterId}学期的课程安排发生变更，变更内容：{description}，请及时查看调整后的课表。");
        
        registerTemplate(TEMPLATE_CONFLICT_WARNING,
            "排课冲突预警 - {semesterId}",
            "尊敬的管理员，{semesterId}学期排课过程中检测到冲突：{conflict}，请及时处理。");
    }
    
    public void registerTemplate(String templateId, String titleTemplate, String contentTemplate) {
        templates.put(templateId, new NotificationTemplate(templateId, titleTemplate, contentTemplate));
    }
    
    public String renderTitle(String templateId, Object... params) {
        NotificationTemplate template = templates.get(templateId);
        if (template == null) {
            return "系统通知";
        }
        return render(template.titleTemplate(), params);
    }
    
    public String renderContent(String templateId, Object... params) {
        NotificationTemplate template = templates.get(templateId);
        if (template == null) {
            return "您有一条新通知";
        }
        return render(template.contentTemplate(), params);
    }
    
    private String render(String template, Object... params) {
        String result = template;
        if (params.length > 0) {
            result = result.replace("{semesterId}", String.valueOf(params[0]));
        }
        if (params.length > 1) {
            result = result.replace("{courseId}", String.valueOf(params[1]));
        }
        if (params.length > 2) {
            result = result.replace("{description}", String.valueOf(params[2]));
            result = result.replace("{conflict}", String.valueOf(params[2]));
        }
        return result;
    }
    
    public record NotificationTemplate(
        String id,
        String titleTemplate,
        String contentTemplate
    ) {}
}
