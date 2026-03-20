<template>
  <div class="shop-container">
    <el-card>
      <div slot="header">
        <span>店铺设置</span>
      </div>
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
        <el-form-item label="店铺名称" prop="name">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone"></el-input>
        </el-form-item>
        <el-form-item label="营业时间" prop="businessHours">
          <el-input v-model="form.businessHours"></el-input>
        </el-form-item>
        <el-form-item label="营业状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">营业中</el-radio>
            <el-radio :label="0">已打烊</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getShopInfo, saveShop } from '../../api/shop'

export default {
  name: 'Shop',
  data() {
    return {
      form: {
        id: null,
        name: '',
        address: '',
        phone: '',
        businessHours: '',
        status: 1
      },
      rules: {
        name: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入电话', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadInfo()
  },
  methods: {
    loadInfo() {
      getShopInfo(this.$store.state.shopId).then(res => {
        this.form = res
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          saveShop(this.form).then(() => {
            this.$message.success('保存成功')
          }).catch(() => {})
        }
      })
    }
  }
}
</script>

<style scoped>
.shop-container {
  padding: 20px;
}
</style>
