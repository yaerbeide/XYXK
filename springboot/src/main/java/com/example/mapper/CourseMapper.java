package com.example.mapper;

import com.example.entity.Course;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CourseMapper {
    int insert(Course course);
    int deleteById(Integer id);
    int updateById(Course course);
    Course selectById(Integer id);
    List<Course> selectAll(Course course);
    @Select("select * from course where code = #{code}")
    Course selectByCode(String code);
    @org.apache.ibatis.annotations.Update("update course set selected_count = selected_count + 1 where id = #{id} and (max_enroll is not null and selected_count < max_enroll)")
    int incrementSelectedCountIfNotFull(@org.apache.ibatis.annotations.Param("id") Integer id);
    @org.apache.ibatis.annotations.Update("update course set selected_count = case when selected_count>0 then selected_count - 1 else 0 end where id = #{id}")
    int decrementSelectedCountIfPositive(@org.apache.ibatis.annotations.Param("id") Integer id);
}
