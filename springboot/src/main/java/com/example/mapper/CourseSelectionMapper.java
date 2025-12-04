package com.example.mapper;

import com.example.entity.CourseSelection;
import com.example.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseSelectionMapper {
    int insert(CourseSelection s);
    int deleteById(Integer id);
    int deleteByStudentAndCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);
    void updateStatus(@Param("id") Integer id, @Param("status") String status);
    void updateStatusByStudentAndCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId, @Param("status") String status);
    CourseSelection selectById(Integer id);
    List<CourseSelection> selectAll(CourseSelection s);
    CourseSelection selectByStudentAndCourse(@Param("studentId") Integer studentId, @Param("courseId") Integer courseId);
    List<CourseSelection> selectByStudentId(@Param("studentId") Integer studentId);
    int countByStatusAndCourse(@Param("status") String status, @Param("courseId") Integer courseId);
    List<CourseSelection> selectByCourseId(@Param("courseId") Integer courseId);
    List<Student> selectStudentsByCourseId(@Param("courseId") Integer courseId);
    List<java.util.Map<String, Object>> selectCreditsByStudent();
    List<java.util.Map<String, Object>> countStatusGroupByCourse(@Param("status") String status);
}

