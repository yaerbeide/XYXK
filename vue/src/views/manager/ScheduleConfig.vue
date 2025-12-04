<template>
  <div>
    <div class="search">
      <!-- <el-select v-model="query.term" placeholder="学期" style="width: 200px" clearable>
        <el-option v-for="t in terms" :key="t" :label="t" :value="t" />
      </el-select> -->
      <!-- <el-select v-model="query.status" placeholder="课程状态" style="width: 120px;margin-left:10px" clearable>
        <el-option label="进行中" value="PUBLISHED"/>
        <el-option label="已结束" value="ENDED"/>
        <el-option label="待审核" value="PENDING"/>
        <el-option label="草稿" value="DRAFT"/>
      </el-select> -->
      <el-input v-model="query.name" placeholder="课程名称" style="width: 200px;margin-left:10px" />
      <el-button type="info" plain style="margin-left:10px" @click="loadCourses(1)">查询</el-button>
    </div>
    <el-row :gutter="16" style="margin-top:10px">
      <el-col :span="12">
        <el-table :data="courses" height="360" @row-click="selectCourse">
          <el-table-column prop="code" label="代码" width="120"/>
          <el-table-column prop="name" label="课程"/>
          <el-table-column prop="teacherName" label="教师" width="140"/>
          <el-table-column prop="status" label="状态" width="100">
             <template v-slot="scope">
               <el-tag :type="statusTagType(effectiveStatus(scope.row))" size="mini">{{ statusLabel(effectiveStatus(scope.row)) }}</el-tag>
             </template>
          </el-table-column>
          <el-table-column prop="maxEnroll" label="容量" width="100"/>
          <el-table-column label="排课状态" width="120">
            <template v-slot="scope">
              <el-tag :type="scheduleTagType(scope.row.id)" size="mini">{{ scheduleLabel(scope.row.id) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination"><el-pagination background @current-change="handleCoursePage" :current-page="pageNum" :page-sizes="[5,10,20]" :page-size="pageSize" layout="total, prev, pager, next" :total="total"></el-pagination></div>
      </el-col>
      <el-col :span="12">
        <div class="title">排课配置</div>
        <el-form :model="form" ref="formRef" label-width="100px">
          <el-form-item label="课程"><el-input v-model="courseLabel" disabled/></el-form-item>
          <!-- <el-form-item label="学期"><el-select v-model="form.term" style="width:100%"><el-option v-for="t in terms" :key="t" :label="t" :value="t"/></el-select></el-form-item> -->
          <el-form-item label="周次范围"><div style="display:flex;align-items:center"><el-input-number v-model="form.weekFrom" :min="1" :max="30" :disabled="weeksLocked && !weeksEditing"/> <span style="margin:0 8px">至</span> <el-input-number v-model="form.weekTo" :min="form.weekFrom||1" :max="30" :disabled="weeksLocked && !weeksEditing"/>
            <el-button v-if="weeksLocked && !weeksEditing" type="text" @click="weeksEditing=true" style="margin-left:8px">修改周次范围</el-button>
            <el-button v-if="weeksEditing" type="primary" plain @click="updateWeeks" style="margin-left:8px">保存</el-button>
            <el-button v-if="weeksEditing" plain @click="weeksEditing=false" style="margin-left:4px">取消</el-button>
          </div></el-form-item>
          <el-form-item label="星期"><el-select v-model="form.dayOfWeek" style="width:100%"><el-option v-for="d in days" :key="d.value" :label="d.label" :value="d.value"/></el-select></el-form-item>
          <el-form-item label="节次"><div style="display:flex"><el-input-number v-model="form.periodFrom" :min="1" :max="12"/> <span style="margin:0 8px">至</span> <el-input-number v-model="form.periodTo" :min="form.periodFrom||1" :max="12"/></div></el-form-item>
          <el-form-item label="楼层"><el-select v-model="form.floorId" style="width:100%" @change="onFloorChange"><el-option v-for="f in floors" :key="f.id" :label="(f.building||'') + ' ' + f.name" :value="f.id"/></el-select></el-form-item>
          <el-form-item label="教室"><el-select v-model="form.classroomId" style="width:100%" :disabled="!form.floorId"><el-option v-for="r in classrooms" :key="r.id" :label="r.name" :value="r.id"/></el-select></el-form-item>
          <div style="display:flex;justify-content:flex-end">
            <el-button type="primary" plain style="margin-left:8px" @click="submitSchedule">提交排课</el-button>
          </div>
        </el-form>
        <div class="title" style="margin-top:10px">冲突列表</div>
        <el-table :data="conflicts" height="200">
          <el-table-column prop="type" label="类型" width="120"/>
          <el-table-column prop="reason" label="原因"/>
        </el-table>
        <div class="title" style="margin-top:10px">已排课</div>
        <el-table :data="schedules" height="200">
          <!-- <el-table-column prop="term" label="学期" width="120"/> -->
          <el-table-column label="星期" width="100"><template v-slot="scope">{{ dayLabel(scope.row.dayOfWeek) }}</template></el-table-column>
          <el-table-column label="周次" width="140"><template v-slot="scope">{{ scope.row.weekFrom }}-{{ scope.row.weekTo }}</template></el-table-column>
          <el-table-column label="节次" width="140"><template v-slot="scope">{{ periodLabel(scope.row.periodFrom, scope.row.periodTo) }}</template></el-table-column>
          <el-table-column label="教室"><template v-slot="scope">{{ classroomName(scope.row.classroomId) }}</template></el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template v-slot="scope">
              <el-button type="danger" size="mini" plain @click="delSchedule(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'ScheduleConfig',
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user')||'{}'),
      query: { name: null, term: null, status: null },
      terms: ['2024-2025-1','2024-2025-2','2025-2026-1','2025-2026-2'],
      days: [
        {label:'周一', value:1},{label:'周二', value:2},{label:'周三', value:3},{label:'周四', value:4},{label:'周五', value:5},{label:'周六', value:6},{label:'周日', value:7}
      ],
      courses: [], pageNum: 1, pageSize: 10, total: 0,
      floors: [],
      classrooms: [],
      form: { courseId: null, term: null, weekFrom: 1, weekTo: 16, dayOfWeek: 1, periodFrom: 1, periodTo: 2, floorId: null, classroomId: null },
      conflicts: [],
      schedules: [],
      weeksLocked: false,
      weeksEditing: false,
      selectedCourseTeacherName: '',
      selectedCourseTeacherId: null,
      classroomCache: {},
      courseCache: {},
      classroomDisplayMap: {},
      scheduleStatusMap: {},
      courseLabel: ''
    }
  },
  created() {
    if (this.user.role !== 'ADMIN') { this.$router.push('/403'); return }
    this.loadCourses(1)
    this.loadFloors()
    this.loadScheduleStatus()
  },
  methods: {
    loadCourses(page) { if (page) this.pageNum = page; this.$request.get('/course/selectPage', { params: { pageNum: this.pageNum, pageSize: this.pageSize, name: this.query.name, status: this.query.status } }).then(res => { this.courses = res.data?.list || []; this.total = res.data?.total || 0 }) },
    handleCoursePage(p) { this.loadCourses(p) },
    loadScheduleStatus() { this.$request.get('/schedule/statusMap').then(res => { this.scheduleStatusMap = res.data || {} }) },
    loadFloors() { this.$request.get('/floor/selectAll').then(res => { this.floors = res.data || [] }) },
    loadClassrooms() { if (!this.form.floorId) { this.classrooms = []; return } this.$request.get('/classroom/selectAll', { params: { floorId: this.form.floorId } }).then(res => { this.classrooms = res.data || [] }) },
    onFloorChange() { this.form.classroomId = null; this.loadClassrooms() },
    selectCourse(row) { this.form.courseId = row.id; this.form.term = this.query.term || ''; this.courseLabel = row.name + ' ' + (row.code || '') ; this.selectedCourseTeacherName = row.teacherName || ''; this.selectedCourseTeacherId = row.teacherId || null; this.loadSchedules() },
    async submitSchedule() {
      if (this.form.periodFrom >= this.form.periodTo) { this.$message.warning('节次开始时间必须小于结束时间'); return }
      if (!this.form.courseId) { this.$message.warning('请先选择课程'); return }
      const pending = { dayOfWeek: this.form.dayOfWeek, weekFrom: this.form.weekFrom, weekTo: this.form.weekTo, periodFrom: this.form.periodFrom, periodTo: this.form.periodTo, classroomId: this.form.classroomId }
      const list = []
      const overlap = (a,b) => {
        if (a.dayOfWeek!==b.dayOfWeek) return false
        const week = a.weekFrom<=b.weekTo && b.weekFrom<=a.weekTo
        const period = a.periodFrom<=b.periodTo && b.periodFrom<=a.periodTo
        return week && period
      }
      const fetchClassroomInfo = async (id) => {
        if (!id) return null
        if (this.classroomCache[id]) return this.classroomCache[id]
        const r = await this.$request.get('/classroom/selectById/' + id)
        const data = r.data || {}
        this.classroomCache[id] = data
        return data
      }
      const fetchCourseName = async (id) => {
        if (!id) return ''
        if (this.courseCache[id]) return this.courseCache[id]
        const r = await this.$request.get('/course/selectById/' + id)
        const data = r.data || {}
        const name = data.name || ''
        this.courseCache[id] = name
        return name
      }
      for (let i=0;i<this.schedules.length;i++) {
        const a = this.schedules[i]
        if (overlap(pending, a)) {
          if (pending.classroomId && a.classroomId && pending.classroomId===a.classroomId) {
            const info = await fetchClassroomInfo(a.classroomId)
            const loc = info ? `${info.building||''}${info.floorName||''} ${info.name||''}` : this.classroomName(a.classroomId)
            list.push({ type:'CLASSROOM', reason:`教室冲突：${loc}；周次 ${pending.weekFrom}-${pending.weekTo} 与 ${a.weekFrom}-${a.weekTo}；节次 ${pending.periodFrom}-${pending.periodTo} 与 ${a.periodFrom}-${a.periodTo}` })
          }
          if (this.selectedCourseTeacherName) {
            list.push({ type:'TEACHER', reason:`教师冲突：${this.selectedCourseTeacherName}；周次 ${pending.weekFrom}-${pending.weekTo} 与 ${a.weekFrom}-${a.weekTo}；节次 ${pending.periodFrom}-${pending.periodTo} 与 ${a.periodFrom}-${a.periodTo}` })
          }
        }
      }
      if (this.selectedCourseTeacherId) {
        const resp = await this.$request.get('/schedule/selectAll', { params: { teacherId: this.selectedCourseTeacherId } })
        const teacherSchedules = resp.data || []
        for (let k=0;k<teacherSchedules.length;k++) {
          const ts = teacherSchedules[k]
          if (ts.courseId === this.form.courseId) continue
          if (overlap(pending, ts)) {
            const cname = await fetchCourseName(ts.courseId)
            list.push({ type:'TEACHER', reason:`该教师在《${cname}》的该时间段已有课程安排；周次 ${pending.weekFrom}-${pending.weekTo} 与 ${ts.weekFrom}-${ts.weekTo}；节次 ${pending.periodFrom}-${pending.periodTo} 与 ${ts.periodFrom}-${ts.periodTo}` })
          }
        }
      }
      this.conflicts = list
      if (list.length) { this.$message.error('存在排课冲突，请修改后再提交'); return }
      this.$request.post('/schedule/add', this.form).then(res => { if (res.code==='200') { this.$message.success('已提交排课'); this.loadSchedules(); this.loadScheduleStatus() } else { this.$message.error(res.msg) } })
    },
    loadSchedules() { if (!this.form.courseId) { this.schedules=[]; return } this.$request.get('/schedule/byCourse/' + this.form.courseId).then(async res => { this.schedules = res.data || []; if (this.schedules.length) { this.weeksLocked = true; this.form.weekFrom = this.schedules[0].weekFrom; this.form.weekTo = this.schedules[0].weekTo } else { this.weeksLocked = false }
      const ids = Array.from(new Set((this.schedules || []).map(x=>x.classroomId).filter(Boolean)))
      const displays = {}
      await Promise.all(ids.map(async id => { const r = await this.$request.get('/classroom/selectAll', { params: { id } }); const list = r.data || []; const info = list && list.length ? list[0] : null; const text = info ? `${info.building||''}${info.floorName||''} ${info.name||''}`.trim() : (id || '-') ; displays[id] = text }))
      this.classroomDisplayMap = displays
    }) },
    dayLabel(d) { const map = {1:'星期一',2:'星期二',3:'星期三',4:'星期四',5:'星期五',6:'星期六',7:'星期日'}; return map[d] || '-' },
    periodLabel(from, to) { if (!from) return '-'; const suff = (to && to!==from) ? ('-'+to) : ''; return '第'+from+suff+'大节' },
    classroomName(id) { return (this.classroomDisplayMap && this.classroomDisplayMap[id]) || (id ? String(id) : '-') }
    ,scheduleLabel(id) { return this.scheduleStatusMap && this.scheduleStatusMap[id] ? '已排课' : '未排课' }
    ,scheduleTagType(id) { return this.scheduleStatusMap && this.scheduleStatusMap[id] ? 'success' : 'info' }
    ,async delSchedule(id) { try { await this.$confirm('确认删除该排课记录吗？','提示',{type:'warning'}); const res = await this.$request.delete('/schedule/delete/' + id); if(res.code==='200'){ this.$message.success('已删除'); this.loadSchedules(); this.loadScheduleStatus() } else { this.$message.error(res.msg) } } catch(e) {} }
    ,updateWeeks() { if (!this.form.courseId) { this.$message.warning('请先选择课程'); return } if (!this.form.weekFrom || !this.form.weekTo) { this.$message.warning('请填写周次范围'); return } this.$request.put('/schedule/updateCourseWeeks', null, { params: { courseId: this.form.courseId, weekFrom: this.form.weekFrom, weekTo: this.form.weekTo } }).then(res => { if (res.code==='200') { this.$message.success('已更新周次范围'); this.weeksLocked = true; this.weeksEditing = false; this.loadSchedules() } else { this.$message.error(res.msg) } }) }
    ,effectiveStatus(row) {
      const now = new Date().getTime()
      const end = row && row.endTime ? new Date(row.endTime).getTime() : null
      const start = row && row.startTime ? new Date(row.startTime).getTime() : null
      if (end && now > end) return 'ENDED'
      if (start && now >= start) return 'PUBLISHED'
      return row && row.status ? row.status : 'DRAFT'
    }
    ,statusTagType(s) { if (s === 'PUBLISHED') return 'success'; if (s === 'PENDING') return 'warning'; if (s === 'ENDED') return 'info'; return 'danger' }
    ,statusLabel(s) { if (s === 'PUBLISHED') return '进行中'; if (s === 'ENDED') return '已结束'; if (s === 'PENDING') return '待审核'; return '草稿' }
    ,fmtDate(v) { if (!v) return ''; if (typeof v === 'string') { if (v.length >= 10) return v.slice(0, 10) } const d = new Date(v); if (isNaN(d)) return String(v); const y = d.getFullYear(); const m = String(d.getMonth() + 1).padStart(2, '0'); const da = String(d.getDate()).padStart(2, '0'); return y + '-' + m + '-' + da }

  }
}
</script>

<style scoped>
.title { font-weight: 600; margin: 8px 0 }
.pagination { margin-top: 8px }
</style>
