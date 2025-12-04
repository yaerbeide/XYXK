package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.RoleEnum;
import com.example.common.enums.ResultCodeEnum;
import com.example.exception.CustomException;
import com.example.entity.Account;
import com.example.entity.Course;
import com.example.entity.CourseSchedule;
import com.example.entity.CourseSelection;
import com.example.entity.Student;
import com.example.mapper.CourseMapper;
import com.example.mapper.CourseScheduleMapper;
import com.example.mapper.CourseSelectionMapper;
import com.example.utils.TokenUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class CourseSelectionService {
    @Resource
    private CourseSelectionMapper mapper;
    @Resource
    private CourseScheduleMapper scheduleMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private javax.sql.DataSource dataSource;

    @javax.annotation.PostConstruct
    public void init() {
        ensureTable();
    }

    private void ensureTable() {
        try (java.sql.Connection conn = dataSource.getConnection(); java.sql.Statement st = conn.createStatement()) {
            st.execute("create table if not exists course_selection(\n" +
                    "id int primary key auto_increment,\n" +
                    "student_id int,\n" +
                    "course_id int,\n" +
                    "term varchar(64),\n" +
                    "status varchar(32) default 'SELECTED',\n" +
                    "created_time datetime\n" +
                    ")");

            try (java.sql.PreparedStatement ps = conn.prepareStatement("select count(*) from information_schema.columns where table_schema = database() and table_name = ? and column_name = ?")) {
                ps.setString(1, "course_selection");
                ps.setString(2, "term");
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    boolean exists = false;
                    if (rs.next()) { exists = rs.getInt(1) > 0; }
                    if (!exists) {
                        try (java.sql.Statement st2 = conn.createStatement()) { st2.execute("alter table course_selection add column term varchar(64)"); }
                    }
                }
            }

            try (java.sql.PreparedStatement ps = conn.prepareStatement("select count(*) from information_schema.columns where table_schema = database() and table_name = ? and column_name = ?")) {
                ps.setString(1, "course_selection");
                ps.setString(2, "status");
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    boolean exists = false;
                    if (rs.next()) { exists = rs.getInt(1) > 0; }
                    if (!exists) {
                        try (java.sql.Statement st2 = conn.createStatement()) { st2.execute("alter table course_selection add column status varchar(32) default 'SELECTED'"); }
                    }
                }
            }

            try (java.sql.Statement st3 = conn.createStatement()) { st3.execute("update course_selection set status='SELECTED' where status is null"); }
        } catch (Exception ignored) {}
    }

    public void enroll(Integer courseId) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!RoleEnum.STUDENT.name().equals(user.getRole())) {
            throw new CustomException("403", "仅学生可以选课");
        }
        if (ObjectUtil.isEmpty(courseId)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        CourseSelection exists = mapper.selectByStudentAndCourse(user.getId(), courseId);
        if (ObjectUtil.isNotEmpty(exists)) {
            if (!"DROPPED".equals(exists.getStatus())) {
                throw new CustomException("400", "已选择该课程，无需重复选择");
            }
        }
        List<CourseSchedule> target = scheduleMapper.selectByCourseId(courseId);
        List<CourseSelection> my = mapper.selectByStudentId(user.getId());
        if (ObjectUtil.isNotEmpty(target)) {
            Set<Integer> myCourseIds = new HashSet<>();
            for (CourseSelection s : my) {
                if (!"DROPPED".equals(s.getStatus())) {
                    myCourseIds.add(s.getCourseId());
                }
            }
            for (Integer cid : myCourseIds) {
                List<CourseSchedule> mine = scheduleMapper.selectByCourseId(cid);
                for (CourseSchedule a : target) {
                    for (CourseSchedule b : mine) {
                        if (overlap(a, b)) {
                            throw new CustomException("400", "与已选课程时间冲突");
                        }
                    }
                }
            }
        }
        Course course = courseMapper.selectById(courseId);
        if (ObjectUtil.isNull(course)) { throw new CustomException(ResultCodeEnum.PARAM_ERROR); }
        int updated = courseMapper.incrementSelectedCountIfNotFull(courseId);
        if (updated <= 0) { throw new CustomException("400", "名额不足，选课失败"); }
        
        if (exists != null && "DROPPED".equals(exists.getStatus())) {
            mapper.updateStatusByStudentAndCourse(user.getId(), courseId, "SELECTED");
        } else {
            CourseSelection s = new CourseSelection();
            s.setStudentId(user.getId());
            s.setCourseId(courseId);
            s.setCreatedTime(new Date());
            s.setStatus("SELECTED");
            mapper.insert(s);
        }
    }

    public void cancel(Integer courseId) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!RoleEnum.STUDENT.name().equals(user.getRole())) {
            throw new CustomException("403", "仅学生可以退课");
        }
        if (ObjectUtil.isEmpty(courseId)) { throw new CustomException(ResultCodeEnum.PARAM_ERROR); }
        CourseSelection exists = mapper.selectByStudentAndCourse(user.getId(), courseId);
        if (ObjectUtil.isEmpty(exists) || "DROPPED".equals(exists.getStatus())) { throw new CustomException("400", "未选择该课程"); }
        mapper.updateStatusByStudentAndCourse(user.getId(), courseId, "DROPPED");
        courseMapper.decrementSelectedCountIfPositive(courseId);
    }

    public List<Map<String, Object>> mine() {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        if (!RoleEnum.STUDENT.name().equals(user.getRole())) {
            throw new CustomException("403", "仅学生可以查看选课记录");
        }
        List<CourseSelection> list = mapper.selectByStudentId(user.getId());
        List<Map<String, Object>> result = new ArrayList<>();
        for (CourseSelection s : list) {
            if ("DROPPED".equals(s.getStatus())) continue;
            Course c = courseMapper.selectById(s.getCourseId());
            Map<String, Object> m = new HashMap<>();
            m.put("id", s.getId());
            m.put("courseId", s.getCourseId());
            m.put("createdTime", s.getCreatedTime());
            if (c != null) {
                m.put("courseName", c.getName());
                m.put("teacherId", c.getTeacherId());
                m.put("teacherName", c.getTeacherName());
                m.put("credit", c.getCredit());
            }
            result.add(m);
        }
        return result;
    }

    public void delete(Integer id) {
        Account user = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNull(user) || ObjectUtil.isEmpty(user.getRole())) {
            throw new CustomException(ResultCodeEnum.USER_NOT_LOGIN);
        }
        // 学生可删除自己的记录；管理员也可删除
        CourseSelection s = mapper.selectById(id);
        if (ObjectUtil.isNull(s)) { throw new CustomException(ResultCodeEnum.PARAM_ERROR); }
        if (RoleEnum.STUDENT.name().equals(user.getRole()) && !user.getId().equals(s.getStudentId())) {
            throw new CustomException("403", "仅可删除自己的记录");
        }
        mapper.deleteById(id);
        courseMapper.decrementSelectedCountIfPositive(s.getCourseId());
    }

    public List<Student> getStudentsByCourseId(Integer courseId) {
        return mapper.selectStudentsByCourseId(courseId);
    }

    private boolean overlap(CourseSchedule a, CourseSchedule b) {
        if (a == null || b == null) return false;
        if (a.getTerm() != null && b.getTerm() != null && !Objects.equals(a.getTerm(), b.getTerm())) return false;
        if (!Objects.equals(a.getDayOfWeek(), b.getDayOfWeek())) return false;
        int aStart = a.getPeriodFrom() == null ? 0 : a.getPeriodFrom();
        int aEnd = a.getPeriodTo() == null ? aStart : a.getPeriodTo();
        int bStart = b.getPeriodFrom() == null ? 0 : b.getPeriodFrom();
        int bEnd = b.getPeriodTo() == null ? bStart : b.getPeriodTo();
        boolean periodOverlap = aStart <= bEnd && bStart <= aEnd;
        int awf = a.getWeekFrom() == null ? 0 : a.getWeekFrom();
        int awt = a.getWeekTo() == null ? awf : a.getWeekTo();
        int bwf = b.getWeekFrom() == null ? 0 : b.getWeekFrom();
        int bwt = b.getWeekTo() == null ? bwf : b.getWeekTo();
        boolean weekOverlap = awf <= bwt && bwf <= awt;
        return periodOverlap && weekOverlap;
    }
}
