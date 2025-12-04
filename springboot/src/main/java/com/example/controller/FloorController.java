package com.example.controller;

import com.example.common.Result;
import com.example.entity.Floor;
import com.example.service.FloorService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/floor")
public class FloorController {
    @Resource
    private FloorService service;

    @PostMapping("/add")
    public Result add(@RequestBody Floor floor) { service.add(floor); return Result.success(); }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) { service.deleteById(id); return Result.success(); }
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody java.util.List<Integer> ids) { service.deleteBatch(ids); return Result.success(); }
    @PutMapping("/update")
    public Result update(@RequestBody Floor floor) { service.updateById(floor); return Result.success(); }
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) { return Result.success(service.selectById(id)); }
    @GetMapping("/selectAll")
    public Result selectAll(Floor floor) { List<Floor> list = service.selectAll(floor); return Result.success(list); }
    @GetMapping("/selectPage")
    public Result selectPage(Floor floor, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) { PageInfo<Floor> page = service.selectPage(floor, pageNum, pageSize); return Result.success(page); }
}
