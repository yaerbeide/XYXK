package com.example.controller;

import com.example.common.Result;
import com.example.entity.Notification;
import com.example.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/notification")
public class NotificationController {
    @Resource
    private NotificationService service;

    @PostMapping("/add")
    public Result add(@RequestBody Notification n) {
        service.add(n);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        service.deleteById(id);
        return Result.success();
    }

    @PutMapping("/read/{id}")
    public Result read(@PathVariable Integer id) {
        service.read(id);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Notification n) {
        return Result.success(service.selectAll(n));
    }
}
