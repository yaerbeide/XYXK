<template>
  <div class="course-stats-container">
    <!-- Header Actions -->
    <div class="header-actions">
      <div class="search-box">
        <el-input placeholder="搜索课程名称/代码" v-model="name" prefix-icon="el-icon-search" clearable @clear="load" @keyup.enter.native="load"></el-input>
        <el-button type="primary" icon="el-icon-search" @click="load">查询</el-button>
      </div>
      <!-- <el-button type="success" plain icon="el-icon-download" @click="exportReport">导出报表</el-button> -->
    </div>

    <!-- Stats Cards Grid -->
    <div v-if="tableData.length > 0" class="stats-grid">
      <div v-for="item in tableData" :key="item.id" class="stats-card">
        <div class="card-header">
          <div class="course-info">
            <div class="course-name" :title="item.name">{{ item.name }}</div>
            <div class="course-code">{{ item.code }} <el-tag size="mini" effect="plain">{{ item.type }}</el-tag></div>
          </div>
          <div class="enroll-badge" :class="{ full: item.selectRate >= 100 }">
            {{ item.selectRate >= 100 ? '满额' : '进行中' }}
          </div>
        </div>
        
        <div class="card-body">
          <!-- Gauge Chart Container -->
          <div :id="'gauge-' + item.id" class="gauge-chart"></div>
          
          <!-- Metrics -->
          <div class="metrics-row">
            <div class="metric-item">
              <div class="label">已选人数</div>
              <div class="value primary">{{ item.selected }}</div>
            </div>
             <div class="metric-item">
              <div class="label">课程容量</div>
              <div class="value">{{ item.max }}</div>
            </div>
             <div class="metric-item">
              <div class="label">退课人数</div>
              <div class="value danger">{{ item.drop }}</div>
            </div>
          </div>
          
          <!-- Progress Bars -->
          <div class="progress-section">
            <div class="progress-item">
              <div class="progress-label">
                <span>选课率</span>
                <span>{{ item.selectRate }}%</span>
              </div>
              <el-progress :percentage="Number(item.selectRate)" :show-text="false" :color="selectColor"></el-progress>
            </div>
            <div class="progress-item">
               <div class="progress-label">
                <span>退课率</span>
                <span :class="{ 'text-danger': item.dropRate > 30 }">{{ item.dropRate }}%</span>
              </div>
              <el-progress :percentage="Number(item.dropRate)" :show-text="false" status="exception"></el-progress>
            </div>
          </div>
        </div>
        <div class="card-footer">
          <el-button type="primary" plain size="small" icon="el-icon-user" @click="viewStudents(item.id)" style="width: 100%">查看选课学生信息</el-button>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <el-empty v-else description="暂无课程数据"></el-empty>

    <!-- Student List Dialog -->
    <el-dialog title="学生列表" :visible.sync="dialogVisible" width="60%" :close-on-click-modal="true" :close-on-press-escape="true">
      <el-table :data="studentList" stripe border height="400">
        <template slot="empty">
          <el-empty description="暂无学生选择该课程"></el-empty>
        </template>
        <el-table-column prop="username" label="学号" width="120"></el-table-column>
        <el-table-column prop="name" label="姓名" width="120"></el-table-column>
        <el-table-column prop="collegeName" label="学院"></el-table-column>
        <el-table-column prop="specialityName" label="专业"></el-table-column>
        <el-table-column prop="className" label="班级"></el-table-column>
      </el-table>
    </el-dialog>

  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: "CourseStatistics",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      name: '',
      tableData: [],
      charts: [], // Store chart instances
      dialogVisible: false,
      studentList: []
    }
  },
  created() {
    this.load()
  },
  beforeDestroy() {
    this.charts.forEach(c => c.dispose())
  },
  methods: {
    load() {
      this.$request.get('/statistics/course', { params: { name: this.name } }).then(res => {
        if (res.code === '200') {
          this.tableData = res.data || []
          this.$nextTick(() => {
            this.initCharts()
          })
        }
      })
    },
    viewStudents(courseId) {
      this.studentList = []
      this.$request.get('/selection/course/' + courseId).then(res => {
        if (res.code === '200') {
          this.studentList = res.data || []
          this.dialogVisible = true
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    exportReport() {
      window.open(this.$request.defaults.baseURL + '/statistics/export/COURSE')
    },
    selectColor(percentage) {
      if (percentage < 30) return '#909399';
      if (percentage < 70) return '#409EFF';
      if (percentage < 100) return '#E6A23C';
      return '#67C23A';
    },
    initCharts() {
      // Clear old charts
      this.charts.forEach(c => c.dispose())
      this.charts = []

      this.tableData.forEach(item => {
        const dom = document.getElementById('gauge-' + item.id)
        if (dom) {
          const chart = echarts.init(dom)
          const option = {
            series: [
              {
                type: 'gauge',
                startAngle: 180,
                endAngle: 0,
                min: 0,
                max: 100,
                splitNumber: 5,
                itemStyle: { color: '#58D9F9', shadowColor: 'rgba(0,138,255,0.45)', shadowBlur: 10, shadowOffsetX: 2, shadowOffsetY: 2 },
                progress: { show: true, roundCap: true, width: 8 },
                pointer: { length: '50%', width: 4, offsetCenter: [0, '-10%'] },
                axisLine: { roundCap: true, lineStyle: { width: 8 } },
                axisTick: { splitNumber: 2, lineStyle: { width: 2, color: '#999' } },
                splitLine: { length: 6, lineStyle: { width: 3, color: '#999' } },
                axisLabel: { distance: 10, color: '#999', fontSize: 10 },
                title: { show: false },
                detail: { backgroundColor: '#fff', borderColor: '#999', borderWidth: 1, width: '60%', lineHeight: 20, height: 20, borderRadius: 8, offsetCenter: [0, '35%'], valueAnimation: true, formatter: function (value) { return '{value|' + value.toFixed(0) + '}{unit|%}'; }, rich: { value: { fontSize: 16, fontWeight: 'bolder', color: '#777' }, unit: { fontSize: 10, color: '#999', padding: [0, 0, -4, 2] } } },
                data: [{ value: item.selectRate }]
              }
            ]
          };
          chart.setOption(option)
          this.charts.push(chart)
        }
      })
    }
  }
}
</script>

<style scoped>
.course-stats-container {
  padding: 10px;
}
.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}
.search-box {
  display: flex;
  gap: 10px;
  width: 400px;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}
.stats-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  overflow: hidden;
  border: 1px solid #ebeef5;
}
.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}
.card-header {
  padding: 15px;
  border-bottom: 1px solid #f0f2f5;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  background: #fcfcfc;
}
.course-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 180px;
}
.course-code {
  font-size: 12px;
  color: #909399;
}
.enroll-badge {
  padding: 4px 8px;
  border-radius: 4px;
  background: #e1f3d8;
  color: #67C23A;
  font-size: 12px;
  white-space: nowrap;
}
.enroll-badge.full {
  background: #fde2e2;
  color: #F56C6C;
}
.card-body {
  padding: 15px;
}
.card-footer {
  padding: 10px 15px;
  border-top: 1px solid #f0f2f5;
  text-align: center;
  background-color: #fafafa;
}
.gauge-chart {
  width: 100%;
  height: 150px;
}
.metrics-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  padding: 0 10px;
}
.metric-item {
  text-align: center;
}
.metric-item .label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}
.metric-item .value {
  font-size: 18px;
  font-weight: bold;
  color: #606266;
}
.metric-item .value.primary { color: #409EFF; }
.metric-item .value.danger { color: #F56C6C; }

.progress-section {
  border-top: 1px dashed #eee;
  padding-top: 15px;
}
.progress-item {
  margin-bottom: 10px;
}
.progress-label {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
}
.text-danger { color: #F56C6C; }
</style>
