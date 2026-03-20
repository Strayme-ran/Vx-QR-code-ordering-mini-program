<template>
  <div class="order-container">
    <el-card>
      <div slot="header" class="header-wrapper">
        <el-form :inline="true" class="header-form">
          <el-form-item>
            <el-select v-model="status" placeholder="订单状态" clearable @change="loadList" style="width: 130px;">
              <el-option label="待确认" :value="0"></el-option>
              <el-option label="制作中" :value="1"></el-option>
              <el-option label="已出餐" :value="2"></el-option>
              <el-option label="已完成" :value="3"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="yyyy-MM-dd"
              @change="loadList"
              style="width: 250px;">
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-input v-model="orderNo" placeholder="订单号" clearable @clear="loadList" @keyup.enter.native="loadList" style="width: 180px;"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadList" icon="el-icon-search">搜索</el-button>
            <el-button type="success" @click="handleRefresh" icon="el-icon-refresh">刷新</el-button>
          </el-form-item>
        </el-form>
      </div>
      <el-table :data="orderList" border v-loading="loading" @row-click="handleRowClick" style="cursor: pointer;">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
        <el-table-column prop="tableNo" label="桌号" width="80"></el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="100">
          <template slot-scope="scope">
            <span style="color: #FF6B6B; font-weight: bold; font-size: 16px;">¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="peopleCount" label="用餐人数" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="medium">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentStatus" label="支付状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.paymentStatus === 1 ? 'success' : 'warning'" size="small">
              {{ scope.row.paymentStatus === 1 ? '已支付' : '未支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160"></el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template slot-scope="scope">
            <div class="operation-buttons">
              <el-button size="mini" type="primary" @click.stop="handleDetail(scope.row.id)" icon="el-icon-view">详情</el-button>
              <el-button 
                size="mini" 
                :type="getButtonType(scope.row.status)" 
                @click.stop="handleUpdateStatus(scope.row)"
                v-if="scope.row.status < 3"
                :loading="scope.row.loading">
                {{ getNextStatusText(scope.row.status) }}
              </el-button>
              <el-button size="mini" type="info" @click.stop="handlePrint(scope.row)" icon="el-icon-printer">打印</el-button>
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

    <el-dialog title="订单详情" :visible.sync="detailVisible" width="700px" :close-on-click-modal="false">
      <div v-if="orderDetail" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ orderDetail.order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="桌号">{{ orderDetail.order.tableNo }}</el-descriptions-item>
          <el-descriptions-item label="总金额">
            <span style="color: #FF6B6B; font-weight: bold; font-size: 18px;">¥{{ orderDetail.order.totalAmount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="用餐人数">{{ orderDetail.order.peopleCount }}人</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(orderDetail.order.status)">{{ getStatusText(orderDetail.order.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付状态">
            <el-tag :type="orderDetail.order.paymentStatus === 1 ? 'success' : 'warning'">
              {{ orderDetail.order.paymentStatus === 1 ? '已支付' : '未支付' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ orderDetail.order.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2" v-if="orderDetail.order.remark">
            {{ orderDetail.order.remark }}
          </el-descriptions-item>
        </el-descriptions>
        <el-divider>订单明细</el-divider>
        <el-table :data="orderDetail.items" border>
          <el-table-column prop="dishName" label="菜品名称"></el-table-column>
          <el-table-column prop="dishPrice" label="单价" width="100">
            <template slot-scope="scope">
              ¥{{ scope.row.dishPrice }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80"></el-table-column>
          <el-table-column label="小计" width="100">
            <template slot-scope="scope">
              ¥{{ (scope.row.dishPrice * scope.row.quantity).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="specs" label="规格" width="120">
            <template slot-scope="scope">
              {{ scope.row.specs || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120">
            <template slot-scope="scope">
              {{ scope.row.remark || '-' }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog title="完成确认" :visible.sync="completeVisible" width="700px" :close-on-click-modal="false">
      <div v-if="completeDetail" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ completeDetail.order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="桌号">{{ completeDetail.order.tableNo }}</el-descriptions-item>
          <el-descriptions-item label="总金额">
            <span style="color: #FF6B6B; font-weight: bold; font-size: 18px;">¥{{ completeDetail.order.totalAmount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="用餐人数">{{ completeDetail.order.peopleCount }}人</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(completeDetail.order.status)">{{ getStatusText(completeDetail.order.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付状态">
            <el-tag :type="completeDetail.order.paymentStatus === 1 ? 'success' : 'warning'">
              {{ completeDetail.order.paymentStatus === 1 ? '已支付' : '未支付' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ completeDetail.order.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2" v-if="completeDetail.order.remark">
            {{ completeDetail.order.remark }}
          </el-descriptions-item>
        </el-descriptions>
        <el-divider>订单明细（完成前二次校验）</el-divider>
        <el-table :data="completeDetail.items" border>
          <el-table-column prop="dishName" label="菜品名称"></el-table-column>
          <el-table-column prop="dishPrice" label="单价" width="100">
            <template slot-scope="scope">
              ¥{{ scope.row.dishPrice }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80"></el-table-column>
          <el-table-column label="小计" width="100">
            <template slot-scope="scope">
              ¥{{ (scope.row.dishPrice * scope.row.quantity).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="specs" label="规格" width="120">
            <template slot-scope="scope">
              {{ scope.row.specs || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120">
            <template slot-scope="scope">
              {{ scope.row.remark || '-' }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button type="primary" :loading="completeLoading" @click="confirmComplete" :disabled="!canCompleteCurrent">
          确认完成
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getOrderList, getOrderDetail, updateOrderStatus, completeOrder } from '../../api/order'

export default {
  name: 'Order',
  computed: {
    canCompleteCurrent() {
      if (!this.completeDetail || !this.completeDetail.order) {
        return false
      }
      const o = this.completeDetail.order
      return o.paymentStatus === 1 && (o.status === 1 || o.status === 2)
    }
  },
  data() {
    return {
      orderList: [],
      status: null,
      dateRange: null,
      orderNo: '',
      loading: false,
      page: {
        current: 1,
        size: 10,
        total: 0
      },
      detailVisible: false,
      orderDetail: null,
      completeVisible: false,
      completeDetail: null,
      completeLoading: false
    }
  },
  created() {
    this.loadList()
    this.autoRefresh()
  },
  beforeDestroy() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
  },
  methods: {
    autoRefresh() {
      this.refreshTimer = setInterval(() => {
        this.loadList()
      }, 30000)
    },
    loadList() {
      this.loading = true
      const params = {
        current: this.page.current,
        size: this.page.size,
        shopId: this.$store.state.shopId
      }
      if (this.status !== null && this.status !== '') {
        params.status = this.status
      }
      if (this.dateRange && this.dateRange.length === 2) {
        params.startDate = this.dateRange[0]
        params.endDate = this.dateRange[1]
      }
      if (this.orderNo) {
        params.orderNo = this.orderNo
      }
      getOrderList(params).then(res => {
        this.orderList = res.records
        this.page.total = res.total
      }).catch(() => {
        this.orderList = []
        this.page.total = 0
      }).finally(() => {
        this.loading = false
      })
    },
    handleRefresh() {
      this.loadList()
      this.$message.success('刷新成功')
    },
    handleRowClick(row) {
      this.handleDetail(row.id)
    },
    handleDetail(id) {
      getOrderDetail(id).then(res => {
        this.orderDetail = res
        this.detailVisible = true
      }).catch(() => {})
    },
    handleUpdateStatus(row) {
      const nextStatus = row.status + 1
      const action = this.getNextStatusText(row.status)
      if (row.status === 2) {
        this.openComplete(row.id)
        return
      }
      this.$confirm(`确定要${action}该订单吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$set(row, 'loading', true)
        updateOrderStatus(row.id, nextStatus).then(() => {
          this.$message.success(`${action}成功`)
          this.loadList()
        }).finally(() => {
          this.$set(row, 'loading', false)
        })
      })
    },
    openComplete(orderId) {
      getOrderDetail(orderId).then(res => {
        this.completeDetail = res
        this.completeVisible = true
      }).catch(() => {})
    },
    confirmComplete() {
      if (!this.completeDetail) {
        return
      }
      const order = this.completeDetail.order
      const items = (this.completeDetail.items || []).map(i => ({
        dishId: i.dishId,
        dishName: i.dishName,
        dishPrice: i.dishPrice,
        quantity: i.quantity,
        specs: i.specs,
        remark: i.remark
      }))
      const payload = {
        orderId: order.id,
        shopId: this.$store.state.shopId,
        tableNo: order.tableNo,
        totalAmount: order.totalAmount,
        items
      }
      this.completeLoading = true
      completeOrder(payload).then(() => {
        this.$message.success('订单已完成')
        this.completeVisible = false
        this.completeDetail = null
        this.loadList()
      }).finally(() => {
        this.completeLoading = false
      })
    },
    handlePrint() {
      this.$message.info('打印功能开发中...')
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
    },
    getNextStatusText(status) {
      const map = {
        0: '确认订单',
        1: '开始制作',
        2: '完成'
      }
      return map[status] || '完成'
    },
    getButtonType(status) {
      const map = {
        0: 'success',
        1: 'primary',
        2: 'warning'
      }
      return map[status] || 'info'
    },
    handleSizeChange(val) {
      this.page.size = val
      this.page.current = 1
      this.loadList()
    },
    handleCurrentChange(val) {
      this.page.current = val
      this.loadList()
    }
  }
}
</script>

<style scoped>
.order-container {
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

.order-detail {
  padding: 10px 0;
}

.el-descriptions {
  margin-bottom: 20px;
}
</style>
