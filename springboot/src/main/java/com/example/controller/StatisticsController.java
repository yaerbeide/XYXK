package com.example.controller;

import com.example.common.Result;
import com.example.entity.Course;
import com.example.service.StatisticsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Resource
    private StatisticsService statisticsService;

    @GetMapping("/overview")
    public Result getOverview() {
        return Result.success(statisticsService.getOverview());
    }

    @GetMapping("/course")
    public Result getCourseStats(Course course) {
        return Result.success(statisticsService.getCourseStats(course));
    }

    @GetMapping("/college")
    public Result getCollegeStats() {
        return Result.success(statisticsService.getCollegeStats());
    }

    @GetMapping("/export/{type}")
    public void export(@PathVariable String type, HttpServletResponse response) {
        statisticsService.export(type, response);
    }
}
