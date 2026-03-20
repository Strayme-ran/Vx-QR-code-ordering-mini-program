<template>
  <div class="category-container">
    <el-card>
      <div slot="header">
        <el-button type="primary" @click="handleAdd">新增分类</el-button>
      </div>
      <el-table :data="categoryList" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="分类名称"></el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="100"></el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <div class="operation-buttons">
              <el-button size="mini" @click="handleEdit(scope.row)" icon="el-icon-edit">编辑</el-button>
              <el-button size="mini" type="danger" @click="handleDelete(scope.row.id)" icon="el-icon-delete">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getCategoryList, saveCategory, deleteCategory } from '../../api/category'

export default {
  name: 'Category',
  data() {
    return {
      categoryList: [],
      dialogVisible: false,
      dialogTitle: '新增分类',
      form: {
        id: null,
        name: '',
        sortOrder: 0
      },
      rules: {
        name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadList()
  },
  methods: {
    loadList() {
      getCategoryList({ shopId: this.$store.state.shopId }).then(res => {
        this.categoryList = res
      }).catch(() => {
        this.categoryList = []
      })
    },
    handleAdd() {
      this.dialogTitle = '新增分类'
      this.form = {
        id: null,
        name: '',
        sortOrder: 0
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑分类'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(id) {
      this.$confirm('确定要删除吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteCategory(id).then(() => {
          this.$message.success('删除成功')
          this.loadList()
        }).catch(() => {})
      })
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          const data = {
            ...this.form,
            shopId: this.$store.state.shopId
          }
          saveCategory(data).then(() => {
            this.$message.success('保存成功')
            this.dialogVisible = false
            this.loadList()
          }).catch(() => {})
        }
      })
    }
  }
}
</script>

<style scoped>
.category-container {
  padding: 20px;
}

.operation-buttons {
  display: flex;
  justify-content: flex-start;
  gap: 8px;
}
</style>
