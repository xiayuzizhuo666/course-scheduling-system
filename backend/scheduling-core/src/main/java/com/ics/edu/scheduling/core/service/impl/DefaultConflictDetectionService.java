package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.model.ConflictItem;
import com.ics.edu.scheduling.core.service.ConflictDetectionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DefaultConflictDetectionService implements ConflictDetectionService {

    @Override
    public List<ConflictItem> detect(List<LessonAssignment> assignments) {
        if (assignments == null || assignments.size() < 2) {
            return List.of();
        }

        Map<String, List<LessonAssignment>> timeBuckets = assignments.stream()
                .collect(Collectors.groupingBy(item -> item.dayOfWeek() + "-" + item.period()));

        List<ConflictItem> conflicts = new ArrayList<>();
        for (List<LessonAssignment> bucket : timeBuckets.values()) {
            if (bucket.size() < 2) {
                continue;
            }
            collectDimensionConflicts(bucket, conflicts, "ROOM_CONFLICT", "同一时间教室冲突", true, false, false);
            collectDimensionConflicts(bucket, conflicts, "TEACHER_CONFLICT", "同一时间教师冲突", false, true, false);
            collectDimensionConflicts(bucket, conflicts, "CLASS_CONFLICT", "同一时间班级冲突", false, false, true);
        }
        return conflicts;
    }

    private void collectDimensionConflicts(List<LessonAssignment> bucket,
                                           List<ConflictItem> conflicts,
                                           String type,
                                           String reason,
                                           boolean byRoom,
                                           boolean byTeacher,
                                           boolean byClassGroup) {
        Map<Long, List<LessonAssignment>> grouped = new HashMap<>();
        for (LessonAssignment item : bucket) {
            Long key;
            if (byRoom) {
                key = item.roomId();
            } else if (byTeacher) {
                key = item.teacherId();
            } else if (byClassGroup) {
                key = item.classGroupId();
            } else {
                continue;
            }
            grouped.computeIfAbsent(key, unused -> new ArrayList<>()).add(item);
        }

        for (List<LessonAssignment> group : grouped.values()) {
            if (group.size() < 2) {
                continue;
            }
            for (int i = 0; i < group.size(); i++) {
                for (int j = i + 1; j < group.size(); j++) {
                    conflicts.add(new ConflictItem(type, reason, group.get(i).courseId(), group.get(j).courseId()));
                }
            }
        }
    }
}
