package com.example.entity;

import java.io.Serializable;

public class CourseSchedule implements Serializable {
    private Integer id;
    private Integer courseId;
    private Integer teacherId;
    private Integer classroomId;
    private String term;
    private Integer dayOfWeek;
    private Integer weekFrom;
    private Integer weekTo;
    private Integer periodFrom;
    private Integer periodTo;
    private String createdTime;
    private String updatedTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }
    public Integer getClassroomId() { return classroomId; }
    public void setClassroomId(Integer classroomId) { this.classroomId = classroomId; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public Integer getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(Integer dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public Integer getWeekFrom() { return weekFrom; }
    public void setWeekFrom(Integer weekFrom) { this.weekFrom = weekFrom; }
    public Integer getWeekTo() { return weekTo; }
    public void setWeekTo(Integer weekTo) { this.weekTo = weekTo; }
    public Integer getPeriodFrom() { return periodFrom; }
    public void setPeriodFrom(Integer periodFrom) { this.periodFrom = periodFrom; }
    public Integer getPeriodTo() { return periodTo; }
    public void setPeriodTo(Integer periodTo) { this.periodTo = periodTo; }
    public String getCreatedTime() { return createdTime; }
    public void setCreatedTime(String createdTime) { this.createdTime = createdTime; }
    public String getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(String updatedTime) { this.updatedTime = updatedTime; }
}

