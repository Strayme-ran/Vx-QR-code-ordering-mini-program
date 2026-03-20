<template>
  <div class="login-container">
    <el-card class="login-card">
      <div slot="header">
        <span>管理后台登录</span>
      </div>
      <el-form :model="form" label-width="80px" @submit.native.prevent>
        <el-form-item label="店铺ID">
          <el-input v-model="form.shopId" placeholder="请输入店铺ID"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin" style="width: 100%;">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { login } from '../../api/auth'

export default {
  name: 'Login',
  data() {
    return {
      loading: false,
      form: {
        shopId: '1',
        phone: '',
        name: ''
      }
    }
  },
  methods: {
    handleLogin() {
      if (this.loading) return
      if (!this.form.phone || !this.form.name) {
        this.$message.error('手机号和姓名不能为空')
        return
      }
      this.loading = true
      login({
        shopId: Number(this.form.shopId),
        phone: this.form.phone,
        name: this.form.name
      }).then(res => {
        localStorage.setItem('token', res.token)
        localStorage.setItem('staff', JSON.stringify(res.staff || {}))
        this.$router.replace('/statistics')
      }).finally(() => {
        this.loading = false
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  height: calc(100vh - 40px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  width: 420px;
}
</style>

