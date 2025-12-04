<template>
  <div>
    <div class="search">
      <el-input placeholder="教室名称" style="width: 200px" v-model="name"></el-input>
      <el-input placeholder="容量" style="width: 200px;margin-left:10px" v-model.number="capacity"></el-input>
      <el-select placeholder="楼层" style="width: 260px;margin-left:10px" v-model="floorId" clearable @change="load(1)">
        <el-option v-for="f in floors" :key="f.id" :label="f.building + ' ' + f.name" :value="f.id" />
      </el-select>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="reset">重置</el-button>
    </div>
    <div class="operation" v-if="user.role === 'ADMIN'">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>
    <div class="table">
      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="序号" width="80" align="center" sortable></el-table-column>
        <el-table-column prop="name" label="教室名称"></el-table-column>
        <el-table-column prop="capacity" label="容量"></el-table-column>
        <el-table-column prop="building" label="楼栋"></el-table-column>
        <el-table-column prop="floorName" label="楼层"></el-table-column>
        <el-table-column label="操作" width="200" align="center" v-if="user.role === 'ADMIN'">
          <template v-slot="scope">
            <el-button size="mini" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum" :page-sizes="[5,10,20]" :page-size="pageSize" layout="total, prev, pager, next" :total="total"></el-pagination>
      </div>
    </div>
    <el-dialog title="教室" :visible.sync="fromVisible" width="40%" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="form" label-width="120px" style="padding-right: 50px" ref="formRef">
        <el-form-item label="教室名称"><el-input v-model="form.name"></el-input></el-form-item>
        <el-form-item label="容量"><el-input v-model.number="form.capacity"></el-input></el-form-item>
        <el-form-item label="楼层"><el-select v-model="form.floorId" style="width:100%"><el-option v-for="f in floors" :key="f.id" :label="f.building + ' ' + f.name" :value="f.id"/></el-select></el-form-item>
        <el-form-item label="描述"><el-input type="textarea" v-model="form.content" :rows="3"></el-input></el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible=false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "Classroom",
  data() {
    return { tableData: [], pageNum: 1, pageSize: 10, total: 0, name: null, capacity: null, floorId: null, fromVisible: false, form: {}, ids: [], floors: [], user: JSON.parse(localStorage.getItem('user') || '{}') }
  },
  created() { this.loadFloors(); this.load(1) },
  methods: {
    load(pageNum) { if (pageNum) this.pageNum = pageNum; this.$request.get('/classroom/selectPage', { params: { pageNum: this.pageNum, pageSize: this.pageSize, name: this.name, capacity: this.capacity, floorId: this.floorId } }).then(res => { this.tableData = res.data?.list; this.total = res.data?.total }) },
    loadFloors() { this.$request.get('/floor/selectAll').then(res => { this.floors = res.data || [] }) },
    reset() { this.name = null; this.capacity = null; this.floorId = null; this.load(1) },
    handleAdd() { this.form = {}; this.fromVisible = true },
    handleEdit(row) { this.form = JSON.parse(JSON.stringify(row)); this.fromVisible = true },
    save() { this.$request({ url: this.form.id ? '/classroom/update' : '/classroom/add', method: this.form.id ? 'PUT' : 'POST', data: this.form }).then(res => { if (res.code === '200') { this.$message.success('保存成功'); this.load(1); this.fromVisible = false } else { this.$message.error(res.msg) } }) },
    del(id) { this.$confirm('您确定删除吗？', '确认删除', {type: 'warning'}).then(() => { this.$request.delete('/classroom/delete/' + id).then(res => { if (res.code === '200') { this.$message.success('操作成功'); this.load(1) } else { this.$message.error(res.msg) } }) }) },
    handleSelectionChange(rows) { this.ids = rows.map(v => v.id) },
    delBatch() { if (!this.ids.length) { this.$message.warning('请选择数据'); return } this.$confirm('您确定批量删除这些数据吗？', '确认删除', {type: 'warning'}).then(() => { this.$request.delete('/classroom/delete/batch', { data: this.ids }).then(res => { if (res.code === '200') { this.$message.success('操作成功'); this.load(1) } else { this.$message.error(res.msg) } }) }) },
    handleCurrentChange(pageNum) { this.load(pageNum) }
  }
}
</script>

<style scoped>
.table { overscroll-behavior: contain; }
</style>

