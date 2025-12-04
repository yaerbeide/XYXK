package com.example.controller;

import com.example.common.Result;
import com.example.entity.CourseSchedule;
import com.example.service.CourseScheduleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/schedule")
public class CourseScheduleController {
    @Resource
    private CourseScheduleService service;

    @PostMapping("/add")
    public Result add(@RequestBody CourseSchedule s) { service.add(s); return Result.success(); }
    @PutMapping("/update")
    public Result update(@RequestBody CourseSchedule s) { service.updateById(s); return Result.success(); }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) { service.deleteById(id); return Result.success(); }
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) { return Result.success(service.selectById(id)); }
    @GetMapping("/selectAll")
    public Result selectAll(CourseSchedule s) { List<CourseSchedule> list = service.selectAll(s); return Result.success(list); }
    @GetMapping("/byCourse/{courseId}")
    public Result byCourse(@PathVariable Integer courseId) { return Result.success(service.selectByCourseId(courseId)); }
    @PostMapping("/conflicts")
    public Result conflicts(@RequestBody CourseSchedule s) { return Result.success(service.checkConflicts(s)); }
    @GetMapping("/statusMap")
    public Result statusMap() { return Result.success(service.statusMap()); }
    @PutMapping("/updateCourseWeeks")
    public Result updateCourseWeeks(@RequestParam Integer courseId,
                                    @RequestParam Integer weekFrom,
                                    @RequestParam Integer weekTo) {
        service.updateCourseWeeks(courseId, weekFrom, weekTo);
        return Result.success();
    }

    @GetMapping("/student/{studentId}")
    public Result studentSchedule(@PathVariable Integer studentId) {
        return Result.success(service.getStudentSchedule(studentId));
    }

    @GetMapping("/teacher/{teacherId}")
    public Result teacherSchedule(@PathVariable Integer teacherId) {
        return Result.success(service.getTeacherSchedule(teacherId));
    }
}
