package com.example.mapper;

import com.example.entity.CourseChangeRequest;

import java.util.List;

public interface CourseChangeRequestMapper {
    int insert(CourseChangeRequest request);
    int deleteById(Integer id);
    int updateById(CourseChangeRequest request);
    CourseChangeRequest selectById(Integer id);
    List<CourseChangeRequest> selectAll(CourseChangeRequest request);
}

