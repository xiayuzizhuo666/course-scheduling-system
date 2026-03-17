package com.ics.edu.scheduling.core.service;

import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.model.ConflictItem;

import java.util.List;

public interface ConflictDetectionService {

    List<ConflictItem> detect(List<LessonAssignment> assignments);
}
