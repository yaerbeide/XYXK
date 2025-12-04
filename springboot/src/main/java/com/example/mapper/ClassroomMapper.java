package com.example.mapper;

import com.example.entity.Classroom;

import java.util.List;

public interface ClassroomMapper {
    int insert(Classroom classroom);
    int deleteById(Integer id);
    int updateById(Classroom classroom);
    Classroom selectById(Integer id);
    List<Classroom> selectAll(Classroom classroom);
}

