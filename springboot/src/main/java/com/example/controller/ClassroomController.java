package com.example.controller;

import com.example.common.Result;
import com.example.entity.Classroom;
import com.example.service.ClassroomService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/classroom")
public class ClassroomController {
    @Resource
    private ClassroomService service;

    @PostMapping("/add")
    public Result add(@RequestBody Classroom classroom) { service.add(classroom); return Result.success(); }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) { service.deleteById(id); return Result.success(); }
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody java.util.List<Integer> ids) { service.deleteBatch(ids); return Result.success(); }
    @PutMapping("/update")
    public Result update(@RequestBody Classroom classroom) { service.updateById(classroom); return Result.success(); }
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) { return Result.success(service.selectById(id)); }
    @GetMapping("/selectAll")
    public Result selectAll(Classroom classroom) { List<Classroom> list = service.selectAll(classroom); return Result.success(list); }
    @GetMapping("/selectPage")
    public Result selectPage(Classroom classroom, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) { PageInfo<Classroom> page = service.selectPage(classroom, pageNum, pageSize); return Result.success(page); }
}
