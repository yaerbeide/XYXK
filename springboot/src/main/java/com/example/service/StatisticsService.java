package com.example.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.enums.RoleEnum;
import com.example.entity.*;
import com.example.mapper.*;
import com.example.utils.TokenUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Resource
    private CourseMapper courseMapper;
    @Resource
    private CourseSelectionMapper selectionMapper;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private SelectionRuleMapper ruleMapper;
    @Resource
    private DataStatisticsMapper statsMapper;
    @Resource
    private CollegeMapper collegeMapper;

    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();
        // 1. Selection Completion Rate
        List<Student> allStudents = studentMapper.selectAll(null);
        List<Map<String, Object>> studentCredits = selectionMapper.selectCreditsByStudent();
        Map<Integer, Double> creditMap = new HashMap<>();
        for (Map<String, Object> m : studentCredits) {
            creditMap.put(Integer.parseInt(m.get("studentId").toString()), Double.parseDouble(m.get("totalCredit").toString()));
        }
        long completedCount = allStudents.stream().filter(s -> creditMap.containsKey(s.getId())).count();
        double completionRate = allStudents.isEmpty() ? 0 : NumberUtil.div(completedCount * 100, allStudents.size(), 2);
        result.put("completionRate", completionRate);

        // 2. Courses Data
        List<Course> allCourses = courseMapper.selectAll(null);
        List<Map<String, Object>> dropCounts = selectionMapper.countStatusGroupByCourse("DROPPED");
        Map<Integer, Integer> dropMap = new HashMap<>();
        for (Map<String, Object> m : dropCounts) {
            dropMap.put(Integer.parseInt(m.get("courseId").toString()), Integer.parseInt(m.get("count").toString()));
        }

        // Calculate rates for each course
        List<Map<String, Object>> courseStats = new ArrayList<>();
        int fullCourseCount = 0;
        int warnCourseCount = 0;
        long totalSelection = 0;

        for (Course c : allCourses) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", c.getId());
            item.put("name", c.getName());
            int selected = c.getSelectedCount() == null ? 0 : c.getSelectedCount();
            int max = c.getMaxEnroll() == null ? 0 : c.getMaxEnroll();
            int drop = dropMap.getOrDefault(c.getId(), 0);
            double fullRate = max == 0 ? 0 : NumberUtil.div(selected * 100, max, 2);
            double dropRate = (selected + drop) == 0 ? 0 : NumberUtil.div(drop * 100, selected + drop, 2);
            item.put("fullRate", fullRate);
            item.put("dropRate", dropRate);
            courseStats.add(item);

            // Total Selection
            totalSelection += selected;

            // Full Course Count: Status is PUBLISHED or ENDED, and selected >= max
            String status = c.getStatus();
            if (("PUBLISHED".equals(status) || "ENDED".equals(status)) && max > 0 && selected >= max) {
                fullCourseCount++;
            }

            // Warning Course Count: Drop Rate > 30%
            if (dropRate > 30) {
                warnCourseCount++;
            }
        }

        result.put("fullCourseCount", fullCourseCount);
        result.put("warnCourseCount", warnCourseCount);
        result.put("totalSelection", totalSelection);

        // Top 10 Full
        List<Map<String, Object>> topFull = courseStats.stream()
                .sorted((a, b) -> Double.compare((Double) b.get("fullRate"), (Double) a.get("fullRate")))
                .limit(10)
                .collect(Collectors.toList());
        result.put("topFull", topFull);

        // Top 10 Drop
        List<Map<String, Object>> topDrop = courseStats.stream()
                .sorted((a, b) -> Double.compare((Double) b.get("dropRate"), (Double) a.get("dropRate")))
                .limit(10)
                .collect(Collectors.toList());
        result.put("topDrop", topDrop);

        return result;
    }

    public List<Map<String, Object>> getCourseStats(Course courseQuery) {
        Account user = TokenUtils.getCurrentUser();
        List<Course> courses;
        if (RoleEnum.TEACHER.name().equals(user.getRole())) {
            courseQuery.setTeacherId(user.getId());
            courses = courseMapper.selectAll(courseQuery);
        } else {
            courses = courseMapper.selectAll(courseQuery);
        }

        List<Map<String, Object>> dropCounts = selectionMapper.countStatusGroupByCourse("DROPPED");
        Map<Integer, Integer> dropMap = new HashMap<>();
        for (Map<String, Object> m : dropCounts) {
            dropMap.put(Integer.parseInt(m.get("courseId").toString()), Integer.parseInt(m.get("count").toString()));
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Course c : courses) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            map.put("code", c.getCode());
            map.put("collegeId", c.getCollegeId()); // Should fetch name if needed
            map.put("type", c.getType());
            int selected = c.getSelectedCount() == null ? 0 : c.getSelectedCount();
            int max = c.getMaxEnroll() == null ? 0 : c.getMaxEnroll();
            int drop = dropMap.getOrDefault(c.getId(), 0);
            
            map.put("selected", selected);
            map.put("max", max);
            map.put("drop", drop);
            
            double selectRate = max == 0 ? 0 : NumberUtil.div(selected * 100, max, 2);
            double dropRate = (selected + drop) == 0 ? 0 : NumberUtil.div(drop * 100, selected + drop, 2);
            double fullRate = selected >= max ? 100.0 : selectRate; // Simple definition for full rate per course? Or just selectRate? User said "Full Rate = Full Courses / Total". For single course, maybe just "Is Full" or "Fill Rate". I'll use Fill Rate (Select Rate).

            map.put("selectRate", selectRate);
            map.put("dropRate", dropRate);
            map.put("isFull", selected >= max);
            list.add(map);
        }
        return list;
    }

    @Resource
    private SpecialityMapper specialityMapper;

    public List<Map<String, Object>> getCollegeStats() {
        List<College> colleges = collegeMapper.selectAll(null);
        List<Student> allStudents = studentMapper.selectAll(null);
        List<Course> allCourses = courseMapper.selectAll(null);
        List<Speciality> allSpecialities = specialityMapper.selectAll(new Speciality());
        
        // Student Credits Map (students with valid selections)
        List<Map<String, Object>> studentCredits = selectionMapper.selectCreditsByStudent();
        Map<Integer, Double> creditMap = new HashMap<>();
        for (Map<String, Object> m : studentCredits) {
            creditMap.put(Integer.parseInt(m.get("studentId").toString()), Double.parseDouble(m.get("totalCredit").toString()));
        }

        // Drop Counts Map
        List<Map<String, Object>> dropCounts = selectionMapper.countStatusGroupByCourse("DROPPED");
        Map<Integer, Integer> dropMap = new HashMap<>();
        for (Map<String, Object> m : dropCounts) {
            dropMap.put(Integer.parseInt(m.get("courseId").toString()), Integer.parseInt(m.get("count").toString()));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (College c : colleges) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", c.getId());
            item.put("name", c.getName());

            // 1. Filter College Data
            List<Course> collegeCourses = allCourses.stream()
                    .filter(co -> ObjectUtil.equal(co.getCollegeId(), c.getId()))
                    .collect(Collectors.toList());
            List<Student> collegeStudents = allStudents.stream()
                    .filter(s -> ObjectUtil.equal(s.getCollegeId(), c.getId()))
                    .collect(Collectors.toList());

            // 2. Course Offering Count (By Type)
            Map<String, Long> courseTypeCount = collegeCourses.stream()
                    .collect(Collectors.groupingBy(co -> co.getType() == null ? "未知" : co.getType(), Collectors.counting()));
            item.put("courseTypeCount", courseTypeCount);
            item.put("courseCount", collegeCourses.size());

            // 3. College Selection Completion Rate
            long completed = collegeStudents.stream().filter(s -> creditMap.containsKey(s.getId())).count();
            double compRate = collegeStudents.isEmpty() ? 0 : NumberUtil.div(completed * 100, collegeStudents.size(), 2);
            item.put("completionRate", compRate);
            item.put("studentCount", collegeStudents.size());

            // 4. Warning Course Stats
            long warnCount = 0;
            for (Course co : collegeCourses) {
                int selected = co.getSelectedCount() == null ? 0 : co.getSelectedCount();
                int drop = dropMap.getOrDefault(co.getId(), 0);
                int historyTotal = selected + drop;
                double dropRate = historyTotal == 0 ? 0 : NumberUtil.div(drop * 100, historyTotal, 2);
                if (dropRate >= 30) { // Default Threshold 30%
                    warnCount++;
                }
            }
            item.put("warnCourseCount", warnCount);
            item.put("warnCourseRatio", collegeCourses.isEmpty() ? 0 : NumberUtil.div(warnCount * 100, collegeCourses.size(), 2));

            // 5. Major Stats (Speciality)
            List<Speciality> collegeSpecs = allSpecialities.stream()
                    .filter(sp -> ObjectUtil.equal(sp.getCollegeId(), c.getId()))
                    .collect(Collectors.toList());
            
            List<Map<String, Object>> specStats = new ArrayList<>();
            for (Speciality sp : collegeSpecs) {
                Map<String, Object> spMap = new HashMap<>();
                spMap.put("id", sp.getId());
                spMap.put("name", sp.getName());

                List<Student> spStudents = collegeStudents.stream()
                        .filter(s -> ObjectUtil.equal(s.getSpecialityId(), sp.getId()))
                        .collect(Collectors.toList());
                
                // Major Completion Rate
                long spCompleted = spStudents.stream().filter(s -> creditMap.containsKey(s.getId())).count();
                double spCompRate = spStudents.isEmpty() ? 0 : NumberUtil.div(spCompleted * 100, spStudents.size(), 2);
                spMap.put("completionRate", spCompRate);

                // Major Avg Credits
                double totalCredits = spStudents.stream()
                        .mapToDouble(s -> creditMap.getOrDefault(s.getId(), 0.0))
                        .sum();
                double avgCredits = spStudents.isEmpty() ? 0 : NumberUtil.div(totalCredits, spStudents.size(), 2);
                spMap.put("avgCredits", avgCredits);

                // Major Course Full Rate & Warning Rate (Based on College Courses as "Available")
                // Note: Using collegeCourses as the set of "Available Courses"
                long fullCourseCount = collegeCourses.stream().filter(co -> {
                     int sel = co.getSelectedCount() == null ? 0 : co.getSelectedCount();
                     int max = co.getMaxEnroll() == null ? 0 : co.getMaxEnroll();
                     return max > 0 && sel >= max;
                }).count();
                double fullRate = collegeCourses.isEmpty() ? 0 : NumberUtil.div(fullCourseCount * 100, collegeCourses.size(), 2);
                spMap.put("fullRate", fullRate);

                // Major Warning Ratio (Same as College for now as scope is same)
                spMap.put("warnRatio", item.get("warnCourseRatio"));

                specStats.add(spMap);
            }
            item.put("specialities", specStats);

            result.add(item);
        }

        // Sort by courseCount desc (most courses first)
        result.sort((a, b) -> {
            Integer countA = (Integer) a.get("courseCount");
            Integer countB = (Integer) b.get("courseCount");
            return countB.compareTo(countA);
        });

        return result;
    }

    @Scheduled(cron = "0 0 0 * * ?") // Daily midnight
    public void saveDailyStats() {
        // 1. Overview
        Map<String, Object> overview = getOverview();
        DataStatistics ds = new DataStatistics();
        ds.setType("OVERVIEW");
        ds.setDataJson(JSONUtil.toJsonStr(overview));
        ds.setStatDate(new Date());
        ds.setCreatedTime(new Date());
        statsMapper.insert(ds);
        // Can add more daily snapshots here if needed
    }
    
    public void export(String type, HttpServletResponse response) {
        try {
            List<Map<String, Object>> rows = new ArrayList<>();
            if ("COURSE".equals(type)) {
                rows = getCourseStats(new Course());
            } else if ("OVERVIEW".equals(type)) {
                // For overview export, maybe just export Top 10 lists?
                Map<String, Object> ov = getOverview();
                rows.add(ov); // This structure is complex for simple excel
            }
            // Simple export implementation for Course Stats
            ExcelWriter writer = ExcelUtil.getWriter(true);
            writer.write(rows, true);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
            String fileName = "report-" + type + ".xlsx";
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
            ServletOutputStream out = response.getOutputStream();
            writer.flush(out, true);
            writer.close();
            IoUtil.close(out);
        } catch (Exception e) {
            throw new RuntimeException("导出失败");
        }
    }
}
