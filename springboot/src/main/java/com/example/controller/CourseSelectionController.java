package com.example.controller;

import com.example.common.Result;
import com.example.service.CourseSelectionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/selection")
public class CourseSelectionController {
    @Resource
    private CourseSelectionService service;

    @PostMapping("/enroll/{courseId}")
    public Result enroll(@PathVariable Integer courseId) { service.enroll(courseId); return Result.success(); }

    @DeleteMapping("/cancel/{courseId}")
    public Result cancel(@PathVariable Integer courseId) { service.cancel(courseId); return Result.success(); }

    @GetMapping("/mine")
    public Result mine() { return Result.success(service.mine()); }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) { service.delete(id); return Result.success(); }

    @GetMapping("/course/{courseId}")
    public Result getStudentsByCourseId(@PathVariable Integer courseId) {
        return Result.success(service.getStudentsByCourseId(courseId));
    }
}

