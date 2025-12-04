<template>
  <div>
    <div class="search">
      <el-radio-group v-model="viewMode" size="small" @change="handleViewChange">
        <el-radio-button label="week">周视图</el-radio-button>
        <el-radio-button label="day">日视图</el-radio-button>
      </el-radio-group>
      
      <el-select v-if="viewMode==='week'" v-model="currentWeek" placeholder="选择周次" style="width: 120px; margin-left: 10px" @change="filterWeek">
        <el-option label="全部周次" :value="0" />
        <el-option v-for="i in 20" :key="i" :label="'第' + i + '周'" :value="i" />
      </el-select>
      
      <el-date-picker v-if="viewMode==='day'" v-model="currentDate" type="date" placeholder="选择日期" value-format="yyyy-MM-dd" style="width: 160px; margin-left: 10px" @change="filterDay" />
      
      <el-button type="primary" plain style="margin-left: 10px" @click="exportSchedule">导出课表</el-button>
      <el-button type="info" plain style="margin-left: 10px" @click="printSchedule">打印/PDF</el-button>
    </div>

    <div class="schedule-container" id="print-area">
      <div v-if="viewMode==='week'" class="week-view">
        <div class="week-header">
          <div class="th-period">节次 / 星期</div>
          <div class="th-day" v-for="d in days" :key="d.value">{{ d.label }}</div>
        </div>
        <div class="week-body">
          <div class="tr-period" v-for="p in periods" :key="p">
            <div class="td-period">第{{ p }}大节<br><span class="time-label">{{ periodTime(p) }}</span></div>
            <div class="td-day" v-for="d in days" :key="d.value">
              <div v-for="(course, index) in getWeekCourses(d.value, p)" :key="index" class="course-item" :class="courseColor(course.courseId)">
                <div class="course-name">{{ course.courseName }}</div>
                <div class="course-info">{{ course.weekFrom }}-{{ course.weekTo }}周</div>
                <div class="course-info">{{ course.building }}{{ course.classroomName }}</div>
                <div class="course-info">{{ course.teacherName }}</div>
                <div class="course-info" v-if="isTeacher">已选: {{ course.selectedCount || 0 }}人</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="day-view">
        <div v-if="dayCourses.length === 0" class="empty-tip">当天没有课程安排</div>
        <el-timeline>
          <el-timeline-item v-for="(course, index) in dayCourses" :key="index" :timestamp="periodTime(course.periodFrom)" placement="top">
            <el-card>
              <h4>{{ course.courseName }}</h4>
              <p>时间：第{{ course.periodFrom }}-{{ course.periodTo }}节 ({{ course.weekFrom }}-{{ course.weekTo }}周)</p>
              <p>地点：{{ course.building }} {{ course.classroomName }}</p>
              <!-- <p>教师：{{ course.teacherName }}</p> -->
              <!-- <p>学分：{{ course.credit }}</p> -->
              <p v-if="isTeacher">选课人数：{{ course.selectedCount || 0 }}人</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Schedule",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      viewMode: 'week',
      currentWeek: 0, // 0 means all
      currentDate: new Date().toISOString().slice(0, 10),
      days: [
        {label:'周一', value:1}, {label:'周二', value:2}, {label:'周三', value:3},
        {label:'周四', value:4}, {label:'周五', value:5}, {label:'周六', value:6}, {label:'周日', value:7}
      ],
      periods: [1, 2, 3, 4, 5], // 5 big periods (1-2, 3-4, 5-6, 7-8, 9-10/11)
      allCourses: [],
      filteredCourses: [], // For week view filtering
      dayCourses: []
    }
  },
  computed: {
    isStudent() { return this.user.role === 'STUDENT' },
    isTeacher() { return this.user.role === 'TEACHER' }
  },
  created() {
    this.load()
  },
  methods: {
    load() {
      let url = ''
      if (this.isStudent) url = '/schedule/student/' + this.user.id
      else if (this.isTeacher) url = '/schedule/teacher/' + this.user.id
      else return

      this.$request.get(url).then(res => {
        this.allCourses = res.data || []
        this.filterWeek()
        this.filterDay()
      })
    },
    handleViewChange() {
      if (this.viewMode === 'week') this.filterWeek()
      else this.filterDay()
    },
    filterWeek() {
      if (!this.currentWeek) {
        this.filteredCourses = this.allCourses
      } else {
        this.filteredCourses = this.allCourses.filter(c => c.weekFrom <= this.currentWeek && c.weekTo >= this.currentWeek)
      }
    },
    filterDay() {
      if (!this.currentDate) return
      const date = new Date(this.currentDate)
      const day = date.getDay() || 7 // 1-7
      // Simple logic: show all courses for that day of week, ignoring exact date match for now (as we don't have term start date)
      // Ideally we should calculate if currentDate falls into weekFrom-weekTo based on term start.
      // For now, just show by Day of Week.
      this.dayCourses = this.allCourses.filter(c => c.dayOfWeek === day)
        .sort((a,b) => a.periodFrom - b.periodFrom)
    },
    getWeekCourses(day, period) {
      // Map big period (1,2,3,4,5) to actual periods (1-2, 3-4, etc.)
      // Assuming periodFrom/periodTo in DB are 1-12.
      // 1: 1-2, 2: 3-4, 3: 5-6, 4: 7-8, 5: 9-12
      const start = (period - 1) * 2 + 1
      // Find overlapping
      return this.filteredCourses.filter(c => c.dayOfWeek === day && c.periodFrom <= (start+1) && c.periodTo >= start)
    },
    periodTime(p) {
      // Mock times
      const map = {1:'08:00-09:35', 2:'09:55-11:30', 3:'13:30-15:05', 4:'15:25-17:00', 5:'18:30-21:00'}
      if (p <= 5) return map[p]
      // If p is raw period (1, 3, 5...)
      const big = Math.ceil(p/2)
      return map[big] || ''
    },
    courseColor(id) {
      const colors = ['c1', 'c2', 'c3', 'c4', 'c5']
      return colors[id % 5]
    },
    exportSchedule() {
      // CSV Export
      const headers = ['课程名称', '教师', '周次', '星期', '节次', '地点', '学分']
      if (this.isTeacher) headers.push('选课人数')
      
      let csvContent = "data:text/csv;charset=utf-8,\uFEFF" + headers.join(",") + "\n"
      
      const list = this.viewMode === 'week' ? this.filteredCourses : this.dayCourses
      
      list.forEach(c => {
        let row = [
          c.courseName, c.teacherName, `第${c.weekFrom}-${c.weekTo}周`, this.days.find(d=>d.value===c.dayOfWeek)?.label,
          `第${c.periodFrom}-${c.periodTo}节`, `${c.building||''} ${c.classroomName||''}`, c.credit
        ]
        if (this.isTeacher) row.push(c.selectedCount || 0)
        csvContent += row.join(",") + "\n"
      })
      
      const encodedUri = encodeURI(csvContent)
      const link = document.createElement("a")
      link.setAttribute("href", encodedUri)
      link.setAttribute("download", "my_schedule.csv")
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
    },
    printSchedule() {
      window.print()
    }
  }
}
</script>

<style>
@media print {
  body * {
    visibility: hidden;
  }
  #print-area, #print-area * {
    visibility: visible;
  }
  #print-area {
    position: absolute;
    left: 0;
    top: 0;
    width: 100%;
  }
  @page {
    margin: 10mm; /* 适当的页边距 */
  }
}
</style>
<style scoped>
.schedule-container {
  margin-top: 20px;
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}
.week-view {
  display: flex;
  flex-direction: column;
}
.week-header {
  display: flex;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}
.th-period {
  width: 100px;
  padding: 12px;
  text-align: center;
  font-weight: bold;
  border-right: 1px solid #ebeef5;
  background: #eef1f6;
}
.th-day {
  flex: 1;
  padding: 12px;
  text-align: center;
  font-weight: bold;
  border-right: 1px solid #ebeef5;
}
.th-day:last-child { border-right: none; }
.week-body {
  display: flex;
  flex-direction: column;
}
.tr-period {
  display: flex;
  min-height: 120px;
  border-bottom: 1px solid #ebeef5;
}
.td-period {
  width: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f9fafc;
  border-right: 1px solid #ebeef5;
  color: #606266;
}
.time-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.td-day {
  flex: 1;
  padding: 4px;
  border-right: 1px solid #ebeef5;
  position: relative;
}
.td-day:last-child { border-right: none; }
.course-item {
  padding: 6px;
  border-radius: 4px;
  margin-bottom: 4px;
  font-size: 12px;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s;
}
.course-item:hover { opacity: 0.9; transform: scale(1.02); }
.course-name { font-weight: bold; margin-bottom: 2px; font-size: 13px; }
.course-info { line-height: 1.4; opacity: 0.9; }
.c1 { background: #409EFF; }
.c2 { background: #67C23A; }
.c3 { background: #E6A23C; }
.c4 { background: #F56C6C; }
.c5 { background: #909399; }
.day-view { padding: 20px; }
.empty-tip { text-align: center; color: #909399; padding: 40px; }

@media print {
  .search { display: none; }
  .schedule-container { box-shadow: none; padding: 0; }
}
</style>
