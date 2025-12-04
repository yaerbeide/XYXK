package com.example.controller;

import com.example.common.Result;
import com.example.entity.CourseChangeRequest;
import com.example.service.CourseChangeRequestService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/courseChange")
public class CourseChangeController {
    @Resource
    private CourseChangeRequestService service;

    @PostMapping("/add")
    public Result add(@RequestBody CourseChangeRequest r) {
        r.setStatus("PENDING");
        service.add(r);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        service.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody CourseChangeRequest r) {
        service.updateById(r);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        CourseChangeRequest r = service.selectById(id);
        return Result.success(r);
    }

    @GetMapping("/selectAll")
    public Result selectAll(CourseChangeRequest r) {
        List<CourseChangeRequest> list = service.selectAll(r);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(CourseChangeRequest r, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<CourseChangeRequest> page = service.selectPage(r, pageNum, pageSize);
        return Result.success(page);
    }

    @PutMapping("/approve/{id}")
    public Result approve(@PathVariable Integer id) {
        service.approve(id);
        return Result.success();
    }

    @PutMapping("/reject/{id}")
    public Result reject(@PathVariable Integer id, @RequestBody CourseChangeRequest r) {
        service.reject(id, r.getAuditRemark());
        return Result.success();
    }
}

