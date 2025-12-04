package com.example.service;

import com.example.entity.Course;
import com.example.entity.CourseSchedule;
import com.example.mapper.CourseMapper;
import com.example.mapper.CourseScheduleMapper;
import com.example.mapper.CourseSelectionMapper;
import org.springframework.stereotype.Service;
import javax.sql.DataSource;
import javax.annotation.PostConstruct;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class CourseScheduleService {
    @Resource
    private CourseScheduleMapper mapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private CourseSelectionMapper selectionMapper;
    @Resource
    private NotificationService notificationService;
    @Resource
    private DataSource dataSource;

    @PostConstruct
    public void init() {
        ensureTable();
    }

    public void add(CourseSchedule s) {
        if (s.getTeacherId() == null && s.getCourseId() != null) {
            Course c = courseMapper.selectById(s.getCourseId());
            if (c != null) s.setTeacherId(c.getTeacherId());
        }
        if (s.getCourseId() != null) {
            List<CourseSchedule> exists = mapper.selectByCourseId(s.getCourseId());
            if (exists != null && !exists.isEmpty()) {
                CourseSchedule first = exists.get(0);
                s.setWeekFrom(first.getWeekFrom());
                s.setWeekTo(first.getWeekTo());
            }
        }
        mapper.insert(s);
        notifyUpdate(s.getCourseId(), "课程排课信息已更新");
    }

    public void updateById(CourseSchedule s) {
        mapper.updateById(s);
        notifyUpdate(s.getCourseId(), "课程排课信息已更新");
    }

    public void deleteById(Integer id) {
        CourseSchedule s = mapper.selectById(id);
        mapper.deleteById(id);
        if (s != null) notifyUpdate(s.getCourseId(), "课程排课信息已更新");
    }
    public CourseSchedule selectById(Integer id) { return mapper.selectById(id); }
    public List<CourseSchedule> selectAll(CourseSchedule s) { return mapper.selectAll(s); }
    public List<CourseSchedule> selectByCourseId(Integer courseId) { return mapper.selectByCourseId(courseId); }

    public List<java.util.Map<String, Object>> checkConflicts(CourseSchedule s) {
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        if (s.getTeacherId() != null) {
            List<CourseSchedule> ts = mapper.selectAll(new CourseSchedule() {{ setTeacherId(s.getTeacherId()); setTerm(s.getTerm()); setDayOfWeek(s.getDayOfWeek()); }});
            for (CourseSchedule i : ts) { if (overlap(s, i)) { java.util.Map<String, Object> m = new java.util.HashMap<>(); m.put("type", "TEACHER"); m.put("reason", "教师时间冲突"); m.put("targetId", i.getId()); list.add(m); } }
        }
        if (s.getClassroomId() != null) {
            List<CourseSchedule> cs = mapper.selectAll(new CourseSchedule() {{ setClassroomId(s.getClassroomId()); setTerm(s.getTerm()); setDayOfWeek(s.getDayOfWeek()); }});
            for (CourseSchedule i : cs) { if (overlap(s, i)) { java.util.Map<String, Object> m = new java.util.HashMap<>(); m.put("type", "CLASSROOM"); m.put("reason", "教室占用冲突"); m.put("targetId", i.getId()); list.add(m); } }
        }
        
        return list;
    }

    private boolean overlap(CourseSchedule a, CourseSchedule b) {
        if (a.getTerm()!=null && b.getTerm()!=null && !a.getTerm().equals(b.getTerm())) return false;
        if (a.getDayOfWeek()!=null && b.getDayOfWeek()!=null && !a.getDayOfWeek().equals(b.getDayOfWeek())) return false;
        if (a.getWeekFrom()==null || a.getWeekTo()==null || b.getWeekFrom()==null || b.getWeekTo()==null) return false;
        if (a.getPeriodFrom()==null || a.getPeriodTo()==null || b.getPeriodFrom()==null || b.getPeriodTo()==null) return false;
        boolean week = a.getWeekFrom()<=b.getWeekTo() && b.getWeekFrom()<=a.getWeekTo();
        boolean period = a.getPeriodFrom()<=b.getPeriodTo() && b.getPeriodFrom()<=a.getPeriodTo();
        return week && period;
    }

    private List<java.util.Map<String, Object>> checkStudentConflicts(CourseSchedule s) {
        return new ArrayList<>();
    }

    private void ensureTable() {
        try (java.sql.Connection conn = dataSource.getConnection(); java.sql.Statement st = conn.createStatement()) {
            st.execute("create table if not exists course_schedule(\n" +
                    "id int primary key auto_increment,\n" +
                    "course_id int,\n" +
                    "teacher_id int,\n" +
                    "classroom_id int,\n" +
                    "term varchar(64),\n" +
                    "day_of_week int,\n" +
                    "week_from int,\n" +
                    "week_to int,\n" +
                    "period_from int,\n" +
                    "period_to int,\n" +
                    "created_time datetime,\n" +
                    "updated_time datetime\n" +
                    ")");
        } catch (Exception ignored) {}
    }

    public java.util.Map<Integer, Boolean> statusMap() {
        java.util.Map<Integer, Boolean> map = new java.util.HashMap<>();
        java.util.List<java.util.Map<String, Object>> list = mapper.selectCourseScheduleCounts();
        for (java.util.Map<String, Object> m : list) {
            Object cid = m.get("courseId"); Object cnt = m.get("cnt");
            if (cid != null) map.put(Integer.valueOf(String.valueOf(cid)), cnt != null && Integer.valueOf(String.valueOf(cnt)) > 0);
        }
        return map;
    }

    public void updateCourseWeeks(Integer courseId, Integer weekFrom, Integer weekTo) {
        if (courseId == null || weekFrom == null || weekTo == null) return;
        mapper.updateWeeksByCourseId(courseId, weekFrom, weekTo);
        notifyUpdate(courseId, "课程排课周次已更新");
    }

    public List<java.util.Map<String, Object>> getStudentSchedule(Integer studentId) {
        return mapper.selectStudentSchedule(studentId);
    }

    public List<java.util.Map<String, Object>> getTeacherSchedule(Integer teacherId) {
        return mapper.selectTeacherSchedule(teacherId);
    }

    private void notifyUpdate(Integer courseId, String content) {
        if (courseId == null) return;
        Course c = courseMapper.selectById(courseId);
        if (c == null) return;
        String title = "课表变动通知: " + c.getName();
        
        // Notify Teacher
        if (c.getTeacherId() != null) {
            notificationService.send(c.getTeacherId(), "TEACHER", title, content);
        }

        // Notify Students
        com.example.entity.CourseSelection query = new com.example.entity.CourseSelection();
        query.setCourseId(courseId);
        query.setStatus("SELECTED");
        List<com.example.entity.CourseSelection> list = selectionMapper.selectAll(query);
        for (com.example.entity.CourseSelection sel : list) {
            if (sel.getStudentId() != null) {
                notificationService.send(sel.getStudentId(), "STUDENT", title, content);
            }
        }
    }
}
