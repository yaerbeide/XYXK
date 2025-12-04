package com.example.mapper;

import com.example.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NotificationMapper {
    void insert(Notification n);
    void deleteById(Integer id);
    void updateById(Notification n);
    Notification selectById(Integer id);
    List<Notification> selectAll(Notification n);
}
