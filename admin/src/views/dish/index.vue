<template>
  <div class="dish-container">
    <el-card>
      <div slot="header" class="header-wrapper">
        <el-form :inline="true" class="header-form">
          <el-form-item>
            <el-select v-model="categoryId" placeholder="选择分类" clearable @change="loadList" style="width: 150px;">
              <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-input v-model="searchName" placeholder="搜索菜品名称" clearable @clear="loadList" @keyup.enter.native="loadList" style="width: 180px;"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadList" icon="el-icon-search">搜索</el-button>
          </el-form-item>
        </el-form>
        <el-button type="primary" @click="handleAdd" icon="el-icon-plus">新增菜品</el-button>
      </div>
      <el-table :data="dishList" border v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column label="图片" width="100">
          <template slot-scope="scope">
            <el-image :src="scope.row.image || defaultDishImage" :preview-src-list="[scope.row.image || defaultDishImage]" style="width: 60px; height: 60px;"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜品名称" min-width="120"></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100"></el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template slot-scope="scope">
            <span style="color: #FF6B6B; font-weight: bold;">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="salesCount" label="销量" width="80"></el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160"></el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <div class="operation-buttons">
              <el-button size="mini" type="primary" @click="handleEdit(scope.row)" icon="el-icon-edit">编辑</el-button>
              <el-button size="mini" :type="scope.row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(scope.row)">
                {{ scope.row.status === 1 ? '下架' : '上架' }}
              </el-button>
              <el-button size="mini" type="danger" @click="handleDelete(scope.row.id)" icon="el-icon-delete">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="page.current"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="page.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="page.total"
        style="margin-top: 20px; text-align: right">
      </el-pagination>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="菜品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜品名称" maxlength="50" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" :max="9999" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="菜品图片" prop="image">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload">
            <img :src="form.image || defaultDishImage" :class="['avatar', { 'is-default': !form.image }]" />
          </el-upload>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="form.description" :rows="3" placeholder="请输入菜品描述" maxlength="200" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-divider content-position="left">规格</el-divider>
        <el-form-item label="定价模式">
          <el-radio-group v-model="specConfig.mode">
            <el-radio label="base_plus">基础价 + 加价</el-radio>
            <el-radio label="independent">规格单独定价</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="规格(必选)">
          <div class="spec-toolbar">
            <el-button size="mini" type="primary" @click="addRequiredOption">新增规格</el-button>
          </div>
          <el-table :data="specConfig.requiredOptions" border size="mini">
            <el-table-column label="名称" min-width="140">
              <template slot-scope="scope">
                <el-input v-model="scope.row.name" size="mini" maxlength="20"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="加价" width="140" v-if="specConfig.mode === 'base_plus'">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.delta" size="mini" :min="0" :precision="2" :max="9999"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="价格" width="140" v-else>
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.price" size="mini" :min="0" :precision="2" :max="9999"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90">
              <template slot-scope="scope">
                <el-button size="mini" type="danger" @click="removeRequiredOption(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
        <el-form-item label="属性(可选)">
          <div class="spec-toolbar">
            <el-button size="mini" type="primary" @click="addOptionalOption">新增属性</el-button>
          </div>
          <el-table :data="specConfig.optionalOptions" border size="mini">
            <el-table-column label="名称" min-width="140">
              <template slot-scope="scope">
                <el-input v-model="scope.row.name" size="mini" maxlength="20"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="加价" width="140">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.delta" size="mini" :min="0" :precision="2" :max="9999"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90">
              <template slot-scope="scope">
                <el-button size="mini" type="danger" @click="removeOptionalOption(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getDishList, saveDish, deleteDish } from '../../api/dish'
import { getCategoryList } from '../../api/category'

export default {
  name: 'Dish',
  data() {
    return {
      dishList: [],
      categoryList: [],
      categoryId: null,
      searchName: '',
      loading: false,
      page: {
        current: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增菜品',
      submitLoading: false,
      uploadUrl: (process.env.VUE_APP_API_BASE_URL || '/api') + '/upload/image?dir=dish',
      uploadHeaders: {},
      defaultDishImage: '',
      specConfig: {
        mode: 'base_plus',
        requiredOptions: [],
        optionalOptions: []
      },
      form: {
        id: null,
        name: '',
        categoryId: null,
        price: 0,
        image: '',
        description: '',
        sortOrder: 0,
        status: 1,
        specs: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入菜品名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
        price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
        sortOrder: [{ required: true, message: '请输入排序', trigger: 'blur' }]
      }
    }
  },
  created() {
    const svg = '<svg xmlns="http://www.w3.org/2000/svg" width="178" height="178" viewBox="0 0 178 178"><rect width="178" height="178" rx="8" fill="#f2f3f5"/><path d="M54 63c0-9 7-16 16-16h38c9 0 16 7 16 16v44c0 9-7 16-16 16H70c-9 0-16-7-16-16V63Z" fill="#d7dbe0"/><path d="M66 84h46v8H66z" fill="#b0b7c3"/><path d="M66 99h30v8H66z" fill="#b0b7c3"/><circle cx="72" cy="63" r="8" fill="#c6ccd6"/><circle cx="106" cy="63" r="8" fill="#c6ccd6"/></svg>'
    this.defaultDishImage = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(svg)
    const token = localStorage.getItem('token')
    if (token) {
      this.uploadHeaders = { Authorization: `Bearer ${token}` }
    }
    this.loadCategories()
    this.loadList()
  },
  methods: {
    loadCategories() {
      getCategoryList({ shopId: this.$store.state.shopId }).then(res => {
        this.categoryList = res
      }).catch(() => {})
    },
    loadList() {
      this.loading = true
      getDishList({
        current: this.page.current,
        size: this.page.size,
        shopId: this.$store.state.shopId,
        categoryId: this.categoryId,
        name: this.searchName
      }).then(res => {
        this.dishList = res.records
        this.page.total = res.total
      }).catch(() => {
        this.dishList = []
        this.page.total = 0
      }).finally(() => {
        this.loading = false
      })
    },
    handleAdd() {
      this.dialogTitle = '新增菜品'
      this.form = {
        id: null,
        name: '',
        categoryId: null,
        price: 0,
        image: '',
        description: '',
        sortOrder: 0,
        status: 1,
        specs: ''
      }
      this.specConfig = { mode: 'base_plus', requiredOptions: [], optionalOptions: [] }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form.clearValidate()
      })
    },
    handleEdit(row) {
      this.dialogTitle = '编辑菜品'
      this.form = { ...row, specs: row.specs || '' }
      this.specConfig = this.parseSpecs(row.specs)
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form.clearValidate()
      })
    },
    handleToggleStatus(row) {
      const action = row.status === 1 ? '下架' : '上架'
      this.$confirm(`确定要${action}该菜品吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const data = { ...row, status: row.status === 1 ? 0 : 1 }
        saveDish(data).then(() => {
          this.$message.success(`${action}成功`)
          this.loadList()
        })
      })
    },
    handleDelete(id) {
      this.$confirm('确定要删除该菜品吗？删除后不可恢复！', '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        deleteDish(id).then(() => {
          this.$message.success('删除成功')
          this.loadList()
        })
      })
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.submitLoading = true
          const specsObj = this.buildSpecs()
          const data = {
            ...this.form,
            specs: specsObj ? JSON.stringify(specsObj) : '',
            shopId: this.$store.state.shopId
          }
          saveDish(data).then(() => {
            this.$message.success('保存成功')
            this.dialogVisible = false
            this.loadList()
          }).finally(() => {
            this.submitLoading = false
          })
        }
      })
    },
    handleUploadSuccess(res) {
      if (res.code === 1) {
        this.form.image = res.data
        this.$message.success('图片上传成功')
      } else {
        this.$message.error(res.msg || '图片上传失败')
      }
    },
    beforeUpload(file) {
      const isImage = file.type.indexOf('image/') === 0
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        this.$message.error('只能上传图片文件！')
        return false
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB！')
        return false
      }
      return true
    },
    handleSizeChange(val) {
      this.page.size = val
      this.page.current = 1
      this.loadList()
    },
    handleCurrentChange(val) {
      this.page.current = val
      this.loadList()
    },
    parseSpecs(specs) {
      if (!specs) {
        return { mode: 'base_plus', requiredOptions: [], optionalOptions: [] }
      }
      try {
        const obj = typeof specs === 'string' ? JSON.parse(specs) : specs
        const mode = obj && obj.mode ? obj.mode : 'base_plus'
        const requiredOptions = obj && obj.requiredOptions ? obj.requiredOptions : []
        const optionalOptions = obj && obj.optionalOptions ? obj.optionalOptions : []
        return {
          mode,
          requiredOptions: Array.isArray(requiredOptions) ? requiredOptions : [],
          optionalOptions: Array.isArray(optionalOptions) ? optionalOptions : []
        }
      } catch (e) {
        return { mode: 'base_plus', requiredOptions: [], optionalOptions: [] }
      }
    },
    buildSpecs() {
      const requiredOptions = (this.specConfig.requiredOptions || []).filter(i => i && i.name)
      const optionalOptions = (this.specConfig.optionalOptions || []).filter(i => i && i.name)
      if (requiredOptions.length === 0 && optionalOptions.length === 0) return null
      return {
        mode: this.specConfig.mode,
        requiredOptions: requiredOptions.map(i => ({
          name: i.name,
          delta: this.specConfig.mode === 'base_plus' ? Number(i.delta || 0) : 0,
          price: this.specConfig.mode === 'independent' ? Number(i.price || 0) : 0
        })),
        optionalOptions: optionalOptions.map(i => ({
          name: i.name,
          delta: Number(i.delta || 0)
        }))
      }
    },
    addRequiredOption() {
      const list = this.specConfig.requiredOptions || []
      this.specConfig = { ...this.specConfig, requiredOptions: [...list, { name: '', delta: 0, price: 0 }] }
    },
    removeRequiredOption(index) {
      const list = [...(this.specConfig.requiredOptions || [])]
      list.splice(index, 1)
      this.specConfig = { ...this.specConfig, requiredOptions: list }
    },
    addOptionalOption() {
      const list = this.specConfig.optionalOptions || []
      this.specConfig = { ...this.specConfig, optionalOptions: [...list, { name: '', delta: 0 }] }
    },
    removeOptionalOption(index) {
      const list = [...(this.specConfig.optionalOptions || [])]
      list.splice(index, 1)
      this.specConfig = { ...this.specConfig, optionalOptions: list }
    }
  }
}
</script>

<style scoped>
.dish-container {
  padding: 20px;
}

.header-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-form {
  margin-bottom: -18px;
}

.operation-buttons {
  display: flex;
  justify-content: flex-start;
  gap: 8px;
}

.avatar-uploader .el-upload {
  text-align: center;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.avatar.is-default {
  opacity: 0.7;
}

.spec-toolbar {
  margin-bottom: 8px;
}
</style>
