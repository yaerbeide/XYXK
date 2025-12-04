package com.example.controller;

import com.example.common.Result;
import com.example.entity.Course;
import com.example.service.CourseService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/course")
public class CourseController {
    @Resource
    private CourseService service;

    @PostMapping("/add")
    public Result add(@RequestBody Course course) {
        service.add(course);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        service.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        service.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Course course) {
        service.updateById(course);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Course c = service.selectById(id);
        return Result.success(c);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Course course) {
        List<Course> list = service.selectAll(course);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Course course, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Course> page = service.selectPage(course, pageNum, pageSize);
        return Result.success(page);
    }

    @PutMapping("/submitAudit/{id}")
    public Result submitAudit(@PathVariable Integer id) {
        service.submitAudit(id);
        return Result.success();
    }

    @PutMapping("/audit/approve/{id}")
    public Result auditApprove(@PathVariable Integer id) {
        service.auditApprove(id);
        return Result.success();
    }

    @PutMapping("/audit/reject/{id}")
    public Result auditReject(@PathVariable Integer id, @RequestBody Course course) {
        service.auditReject(id, course.getAuditRemark());
        return Result.success();
    }

    @PutMapping("/publish/{id}")
    public Result publish(@PathVariable Integer id) {
        service.auditApprove(id);
        return Result.success();
    }

    @PutMapping("/end/{id}")
    public Result end(@PathVariable Integer id) {
        service.end(id);
        return Result.success();
    }

    @PutMapping("/teacher/updateDetail")
    public Result teacherUpdateDetail(@RequestBody Course course) {
        service.teacherUpdateDetail(course);
        return Result.success();
    }

    @PutMapping("/teacher/submitChange")
    public Result teacherSubmitChange(@RequestBody Course course) {
        service.teacherSubmitChange(course);
        return Result.success();
    }

    @PutMapping("/teacher/saveDraft")
    public Result teacherSaveDraft(@RequestBody Course course) {
        service.teacherSaveDraft(course);
        return Result.success();
    }

    @PutMapping("/teacher/submitDetail/{id}")
    public Result teacherSubmitDetail(@PathVariable Integer id) {
        service.teacherSubmitDetail(id);
        return Result.success();
    }

    @PostMapping("/import")
    public Result importExcel(@RequestParam("file") MultipartFile file) {
        service.importExcel(file);
        return Result.success();
    }

    @GetMapping("/export")
    public Result export(Course course) {
        String url = service.export(course);
        return Result.success(url);
    }
}
