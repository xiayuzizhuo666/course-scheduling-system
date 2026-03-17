package com.ics.edu.scheduling.core.service;

import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleResult;

public interface ScheduleSolverService {

    ScheduleResult solve(String semesterId, ScheduleProblem problem);
}
