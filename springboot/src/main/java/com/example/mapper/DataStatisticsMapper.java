package com.example.mapper;

import com.example.entity.DataStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface DataStatisticsMapper {
    int insert(DataStatistics ds);
    List<DataStatistics> selectByTypeAndDate(@Param("type") String type, @Param("date") String date);
    List<DataStatistics> selectByDate(@Param("date") String date);
    List<DataStatistics> selectByType(@Param("type") String type);
}
