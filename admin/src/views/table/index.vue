<template>
  <div class="table-container">
    <el-card>
      <div slot="header">
        <el-button type="primary" @click="handleAdd">新增桌位</el-button>
      </div>
      <el-table :data="tableList" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="tableNo" label="桌号"></el-table-column>
        <el-table-column prop="seatCount" label="座位数" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.status === 0 ? '空闲' : '占用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="primary" @click="handleQrcode(scope.row)">桌码</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="桌号" prop="tableNo">
          <el-input v-model="form.tableNo"></el-input>
        </el-form-item>
        <el-form-item label="座位数" prop="seatCount">
          <el-input-number v-model="form.seatCount" :min="1"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">空闲</el-radio>
            <el-radio :label="1">占用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="桌码" :visible.sync="qrcodeVisible" width="360px">
      <div style="text-align: center;">
        <el-image v-if="qrcodeSrc" :src="qrcodeSrc" style="width: 260px; height: 260px;"></el-image>
        <div v-else style="color: #999;">暂无</div>
      </div>
      <div slot="footer">
        <el-button @click="qrcodeVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getTableList, saveTable, deleteTable, getTableQrcode } from '../../api/table'

export default {
  name: 'Table',
  data() {
    return {
      tableList: [],
      dialogVisible: false,
      dialogTitle: '新增桌位',
      qrcodeVisible: false,
      qrcodeSrc: '',
      form: {
        id: null,
        tableNo: '',
        seatCount: 4,
        status: 0
      },
      rules: {
        tableNo: [{ required: true, message: '请输入桌号', trigger: 'blur' }],
        seatCount: [{ required: true, message: '请输入座位数', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadList()
  },
  methods: {
    loadList() {
      getTableList({ shopId: this.$store.state.shopId }).then(res => {
        this.tableList = res
      })
    },
    handleAdd() {
      this.dialogTitle = '新增桌位'
      this.form = {
        id: null,
        tableNo: '',
        seatCount: 4,
        status: 0
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑桌位'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(id) {
      this.$confirm('确定要删除吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteTable(id).then(() => {
          this.$message.success('删除成功')
          this.loadList()
        })
      })
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          const data = {
            ...this.form,
            shopId: this.$store.state.shopId
          }
          saveTable(data).then(() => {
            this.$message.success('保存成功')
            this.dialogVisible = false
            this.loadList()
          })
        }
      })
    },
    handleQrcode(row) {
      if (!row || !row.id) return
      getTableQrcode(row.id).then(res => {
        this.qrcodeSrc = 'data:image/png;base64,' + res
        this.qrcodeVisible = true
      }).catch(() => {
        this.qrcodeSrc = ''
        this.qrcodeVisible = true
      })
    }
  }
}
</script>

<style scoped>
.table-container {
  padding: 20px;
}
</style>
