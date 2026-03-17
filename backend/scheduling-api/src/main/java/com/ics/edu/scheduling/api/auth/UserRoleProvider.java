package com.ics.edu.scheduling.api.auth;

import cn.dev33.satoken.stp.StpInterface;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserRoleProvider implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        if ("1".equals(String.valueOf(loginId))) {
            return List.of(
                "schedule:generate", "schedule:query", "resource:manage", "dashboard:read", "audit:read",
                "semester:read", "semester:manage",
                "notification:read", "notification:manage",
                "preference:read", "preference:manage",
                "export:excel", "export:pdf", "export:query"
            );
        }
        if ("2".equals(String.valueOf(loginId))) {
            return List.of("schedule:query", "preference:read", "preference:manage", "notification:read");
        }
        return List.of("schedule:query");
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        if ("1".equals(String.valueOf(loginId))) {
            return List.of("SYS_ADMIN");
        }
        if ("2".equals(String.valueOf(loginId))) {
            return List.of("TEACHER");
        }
        return List.of("STUDENT");
    }
}
