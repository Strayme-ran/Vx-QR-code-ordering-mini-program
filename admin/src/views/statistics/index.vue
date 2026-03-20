<template>
  <div class="statistics-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">今日订单数</div>
              <div class="stat-value">{{ todayData.orderCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-s-finance"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">今日营业额</div>
              <div class="stat-value">¥{{ todayData.totalAmount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-s-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">已支付</div>
              <div class="stat-value">{{ todayData.paidCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C;">
              <i class="el-icon-s-unfold"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">未支付</div>
              <div class="stat-value">{{ todayData.unpaidCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>最近订单</span>
            <el-button style="float: right; padding: 3px 0" type="text" @click="handleRefresh">刷新</el-button>
          </div>
          <el-table :data="recentOrders" border style="margin-top: 10px;">
            <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
            <el-table-column prop="totalAmount" label="金额" width="100">
              <template slot-scope="scope">
                ¥{{ scope.row.totalAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>快捷操作</span>
          </div>
          <div class="quick-actions">
            <el-button type="primary" icon="el-icon-refresh" @click="handleRefresh">刷新数据</el-button>
            <el-button type="success" icon="el-icon-download" @click="handleExport">导出报表</el-button>
            <el-button type="warning" icon="el-icon-printer" @click="handlePrint">打印报表</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getTodayStatistics, getRecentOrders } from '../../api/statistics'

export default {
  name: 'Statistics',
  data() {
    return {
      todayData: {
        totalAmount: 0,
        orderCount: 0,
        paidCount: 0,
        unpaidCount: 0
      },
      recentOrders: [],
      refreshTimer: null
    }
  },
  created() {
    this.loadData()
    this.autoRefresh()
  },
  beforeDestroy() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
  },
  methods: {
    loadData() {
      getTodayStatistics(this.$store.state.shopId).then(res => {
        this.todayData = res
      }).catch(() => {})
      getRecentOrders(this.$store.state.shopId, 10).then(res => {
        this.recentOrders = res
      }).catch(() => {})
    },
    autoRefresh() {
      this.refreshTimer = setInterval(() => {
        this.loadData()
      }, 60000)
    },
    handleRefresh() {
      this.loadData()
      this.$message.success('刷新成功')
    },
    handleExport() {
      if (!this.recentOrders || this.recentOrders.length === 0) {
        this.$message.warning('暂无订单数据可导出')
        return
      }
      
      const header = ['订单号', '金额', '状态', '时间']
      const rows = this.recentOrders.map(order => [
        `"${order.orderNo}"`,
        order.totalAmount,
        this.getStatusText(order.status),
        order.createdAt
      ])
      
      let csvContent = "data:text/csv;charset=utf-8,\uFEFF"
      csvContent += header.join(',') + "\n"
      rows.forEach(row => {
        csvContent += row.join(',') + "\n"
      })
      
      const encodedUri = encodeURI(csvContent)
      const link = document.createElement("a")
      link.setAttribute("href", encodedUri)
      link.setAttribute("download", `今日订单报表_${new Date().toLocaleDateString()}.csv`)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      this.$message.success('导出成功')
    },
    handlePrint() {
      window.print()
    },
    getStatusText(status) {
      const map = {
        0: '待确认',
        1: '制作中',
        2: '已出餐',
        3: '已完成'
      }
      return map[status] || '未知'
    },
    getStatusType(status) {
      const map = {
        0: 'warning',
        1: 'primary',
        2: 'success',
        3: 'info'
      }
      return map[status] || 'info'
    }
  }
}
</script>

<style scoped>
.statistics-container {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon i {
  font-size: 30px;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.quick-actions {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 30px 0;
}

.quick-actions .el-button {
  width: 120px;
  height: 80px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.quick-actions .el-button i {
  font-size: 24px;
}

@media print {
  .sidebar-container, .navbar, .quick-actions, .el-button {
    display: none !important;
  }
  .app-main {
    margin-left: 0 !important;
  }
  .statistics-container {
    padding: 0;
  }
}
</style>
