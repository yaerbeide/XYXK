package com.example.service;

import com.example.entity.Notification;
import com.example.mapper.NotificationMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class NotificationService {
    @Resource
    private NotificationMapper mapper;

    public void add(Notification n) {
        mapper.insert(n);
    }

    public void deleteById(Integer id) {
        mapper.deleteById(id);
    }

    public void read(Integer id) {
        Notification n = new Notification();
        n.setId(id);
        n.setIsRead(1);
        mapper.updateById(n);
    }

    public List<Notification> selectAll(Notification n) {
        return mapper.selectAll(n);
    }
    
    public void send(Integer userId, String role, String title, String content) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setRole(role);
        n.setTitle(title);
        n.setContent(content);
        add(n);
    }
}
