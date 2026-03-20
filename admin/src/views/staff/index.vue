<template>
  <div class="staff-container">
    <el-card>
      <div slot="header" class="header">
        <el-button type="primary" @click="openDialog()">新增员工</el-button>
      </div>
      <el-table :data="list" border v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="姓名" min-width="120"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="160"></el-table-column>
        <el-table-column prop="role" label="角色" width="140"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <div class="operation-buttons">
              <el-button size="mini" type="primary" @click="openDialog(scope.row)">编辑</el-button>
              <el-button size="mini" type="danger" @click="remove(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="520px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="form" label-width="90px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" maxlength="20" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择" style="width: 100%;">
            <el-option label="店长" value="店长"></el-option>
            <el-option label="收银" value="收银"></el-option>
            <el-option label="后厨" value="后厨"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listStaff, saveStaff, deleteStaff } from '../../api/staff'

export default {
  name: 'Staff',
  data() {
    return {
      loading: false,
      saving: false,
      list: [],
      dialogVisible: false,
      dialogTitle: '新增员工',
      form: {
        id: null,
        shopId: null,
        name: '',
        phone: '',
        role: '',
        status: 1
      },
      rules: {
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
        role: [{ required: true, message: '请选择角色', trigger: 'change' }]
      }
    }
  },
  created() {
    this.load()
  },
  methods: {
    load() {
      this.loading = true
      listStaff({ shopId: this.$store.state.shopId }).then(res => {
        this.list = res || []
      }).catch(() => {
        this.list = []
      }).finally(() => {
        this.loading = false
      })
    },
    openDialog(row) {
      this.dialogTitle = row && row.id ? '编辑员工' : '新增员工'
      this.form = row && row.id
        ? { ...row }
        : { id: null, shopId: this.$store.state.shopId, name: '', phone: '', role: '', status: 1 }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form && this.$refs.form.clearValidate()
      })
    },
    save() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.saving = true
        const data = { ...this.form, shopId: this.$store.state.shopId }
        saveStaff(data).then(() => {
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.load()
        }).finally(() => {
          this.saving = false
        })
      })
    },
    remove(row) {
      this.$confirm('确定要删除该员工吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteStaff(row.id).then(() => {
          this.$message.success('删除成功')
          this.load()
        }).catch(() => {})
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.staff-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: flex-start;
}

.operation-buttons {
  display: flex;
  justify-content: flex-start;
  gap: 8px;
}
</style>
