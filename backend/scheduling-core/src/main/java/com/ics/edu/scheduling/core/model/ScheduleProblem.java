package com.ics.edu.scheduling.core.model;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;

import java.util.List;

public record ScheduleProblem(List<Teacher> teachers,
                              List<ClassGroup> classGroups,
                              List<Room> rooms,
                              List<Timeslot> timeslots,
                              List<Course> courses) {
}
