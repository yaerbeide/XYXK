package com.example.mapper;

import com.example.entity.Floor;

import java.util.List;

public interface FloorMapper {
    int insert(Floor floor);
    int deleteById(Integer id);
    int updateById(Floor floor);
    Floor selectById(Integer id);
    List<Floor> selectAll(Floor floor);
}

