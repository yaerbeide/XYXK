package com.example.mapper;

import com.example.entity.CourseSchedule;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CourseScheduleMapper {
    void insert(CourseSchedule s);
    void updateById(CourseSchedule s);
    void deleteById(Integer id);
    CourseSchedule selectById(Integer id);
    List<CourseSchedule> selectAll(CourseSchedule s);
    List<CourseSchedule> selectByCourseId(Integer courseId);
    java.util.List<java.util.Map<String, Object>> selectCourseScheduleCounts();
    void updateWeeksByCourseId(@org.apache.ibatis.annotations.Param("courseId") Integer courseId,
                               @org.apache.ibatis.annotations.Param("weekFrom") Integer weekFrom,
                               @org.apache.ibatis.annotations.Param("weekTo") Integer weekTo);
    List<java.util.Map<String, Object>> selectStudentSchedule(Integer studentId);
    List<java.util.Map<String, Object>> selectTeacherSchedule(Integer teacherId);
}
