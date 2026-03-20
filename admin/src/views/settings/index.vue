<template>
  <div class="settings-container">
    <el-card>
      <div slot="header">
        <span>设置</span>
      </div>
      <el-alert title="当前版本为演示版，更多设置项可按需扩展。" type="info" show-icon :closable="false"></el-alert>
      <div class="kv">
        <div class="kv-row">
          <div class="k">ShopId</div>
          <div class="v">{{ shopId }}</div>
        </div>
        <div class="kv-row">
          <div class="k">API Base</div>
          <div class="v">{{ apiBase }}</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Settings',
  computed: {
    shopId() {
      return this.$store.state.shopId
    },
    apiBase() {
      return process.env.VUE_APP_API_BASE_URL || '/api'
    }
  }
}
</script>

<style scoped>
.settings-container {
  padding: 20px;
}

.kv {
  margin-top: 16px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

.kv-row {
  display: flex;
  border-bottom: 1px solid #ebeef5;
}

.kv-row:last-child {
  border-bottom: none;
}

.k {
  width: 140px;
  padding: 12px 14px;
  background: #fafafa;
  color: #666;
}

.v {
  flex: 1;
  padding: 12px 14px;
  color: #333;
}
</style>
