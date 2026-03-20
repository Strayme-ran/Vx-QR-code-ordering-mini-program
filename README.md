<<<<<<< HEAD
# 扫码点餐小程序

一个完整的单店扫码点餐解决方案，包含后端服务、微信小程序和管理后台。

## 🏗️ 系统架构

### 整体架构图
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   微信小程序     │────│   后端服务       │────│   MySQL数据库    │
│   (前端展示)     │    │   (业务逻辑)     │    │   (数据存储)     │
│                 │    │                 │    │                 │
│ - 用户界面       │    │ - RESTful API   │    │ - 业务数据       │
│ - 业务交互       │    │ - 业务处理       │    │ - 用户信息       │
│ - 数据展示       │    │ - 数据验证       │    │ - 订单记录       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │  Vue管理后台    │
                    │  (数据管理)     │
                    │                 │
                    │ - 店铺管理       │
                    │ - 菜品管理       │
                    │ - 订单管理       │
                    │ - 统计分析       │
                    └─────────────────┘
```

### 技术架构分层

#### 前端层 (Frontend)
```
┌─────────────────────────────────────────────────────────────┐
│                    前端展示层                                │
├─────────────────────┬─────────────────────┬─────────────────┤
│   微信小程序         │    Vue管理后台       │   技术特点        │
│                    │                    │                 │
│ - WXML模板         │ - Vue组件          │ - 响应式设计     │
│ - WXSS样式         │ - Element UI       │ - 组件化开发     │
│ - JavaScript逻辑   │ - Vuex状态管理     │ - 模块化架构     │
│ - 微信API          │ - Vue Router路由    │ - 现代化UI       │
└─────────────────────┴─────────────────────┴─────────────────┘
```

#### 后端层 (Backend)
```
┌─────────────────────────────────────────────────────────────┐
│                    后端服务层                                │
├─────────────────────┬─────────────────────┬─────────────────┤
│   控制器层          │    服务层           │   数据访问层      │
│   (Controller)      │   (Service)         │   (Mapper)       │
│                    │                    │                 │
│ - AdminController   │ - ShopService      │ - BaseMapper     │
│ - MiniController    │ - DishService      │ - 自定义Mapper   │
│ - 请求参数验证      │ - 业务逻辑处理      │ - SQL映射        │
│ - 响应结果封装      │ - 事务管理         │ - 数据库操作     │
└─────────────────────┴─────────────────────┴─────────────────┘
```

#### 数据层 (Database)
```
┌─────────────────────────────────────────────────────────────┐
│                    数据存储层                                │
├─────────────────────┬─────────────────────┬─────────────────┤
│   业务数据          │    系统数据         │   数据特点        │
│                    │                    │                 │
│ - 用户信息          │ - 系统配置         │ - 关系型数据库   │
│ - 店铺信息          │ - 日志记录         │ - ACID事务      │
│ - 菜品数据          │ - 缓存数据         │ - 外键约束       │
│ - 订单记录          │ - 临时数据         │ - 索引优化       │
└─────────────────────┴─────────────────────┴─────────────────┘
```

### 数据流架构

#### 用户操作流程
```
用户操作 → 小程序前端 → HTTP请求 → 后端Controller → Service层 → Mapper层 → 数据库
    ↑                                                              ↓
    └─────────── 响应数据 ← JSON响应 ← Service处理 ← Mapper查询 ← 数据查询
```

#### 管理后台流程
```
管理员操作 → Vue前端 → HTTP请求 → 后端Controller → Service层 → Mapper层 → 数据库
      ↑                                                              ↓
      └─────────── 响应数据 ← JSON响应 ← Service处理 ← Mapper查询 ← 数据查询
```

### 安全架构

#### 认证授权
```
┌─────────────────────────────────────────────────────────────┐
│                    安全认证体系                              │
├─────────────────────┬─────────────────────┬─────────────────┤
│   微信小程序         │    管理后台         │   后端安全       │
│                    │                    │                 │
│ - 微信登录授权      │ - 登录验证         │ - JWT Token     │
│ - 用户身份验证      │ - 权限控制         │ - CORS配置      │
│ - 会话管理          │ - 路由守卫         │ - 参数验证      │
│ - 数据加密          │ - 状态管理         │ - 异常处理      │
└─────────────────────┴─────────────────────┴─────────────────┘
```

#### 数据安全
- **传输安全**：HTTPS 加密传输
- **存储安全**：敏感数据加密存储
- **访问控制**：基于角色的权限控制
- **数据验证**：前后端双重验证

### 部署架构

#### 开发环境
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│  开发者工具      │────│  本地后端服务   │────│  本地数据库     │
│  (微信开发者工具) │    │  (localhost:617)│    │  (localhost:3306)│
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │  本地Vue服务    │
                    │ (localhost:8081)│
                    └─────────────────┘
```

#### 生产环境
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   微信服务器    │────│   应用服务器    │────│   数据库服务器   │
│                │    │   (Spring Boot) │    │   (MySQL)       │
│ - 小程序运行    │    │ - 后端API服务   │    │ - 数据存储      │
│ - 用户访问      │    │ - 负载均衡      │    │ - 数据备份      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │   Web服务器     │
                    │  (Nginx)        │
                    │ - 静态资源      │
                    │ - 反向代理      │
                    └─────────────────┘
```

## 📁 项目结构

```
demo/
├── src/                          # Java后端源代码
│   ├── main/
│   │   ├── java/com/yourcompany/restaurant/
│   │   │   ├── config/            # 配置类
│   │   │   │   ├── CorsConfig.java      # 跨域配置
│   │   │   │   └── WebConfig.java       # Web配置
│   │   │   ├── controller/        # 控制器
│   │   │   │   ├── admin/         # 管理后台控制器
│   │   │   │   │   ├── AdminCategoryController.java  # 分类管理
│   │   │   │   │   ├── AdminDishController.java      # 菜品管理
│   │   │   │   │   ├── AdminOrderController.java     # 订单管理
│   │   │   │   │   ├── AdminShopController.java      # 店铺管理
│   │   │   │   │   ├── AdminStatisticsController.java # 统计分析
│   │   │   │   │   ├── AdminTableController.java     # 桌位管理
│   │   │   │   │   └── AdminUploadController.java   # 文件上传
│   │   │   │   └── mini/          # 小程序控制器
│   │   │   │       ├── MiniDishController.java       # 菜品接口
│   │   │   │       ├── MiniFavoriteController.java   # 收藏接口
│   │   │   │       ├── MiniOrderController.java      # 订单接口
│   │   │   │       ├── MiniOrderRemarkController.java # 订单备注
│   │   │   │       ├── MiniPaymentController.java    # 支付接口
│   │   │   │       ├── MiniShopController.java     # 店铺信息
│   │   │   │       ├── MiniTableController.java    # 桌位接口
│   │   │   │       └── MiniUserController.java     # 用户接口
│   │   │   ├── entity/            # 实体类
│   │   │   │   ├── Category.java      # 分类实体
│   │   │   │   ├── Dish.java         # 菜品实体
│   │   │   │   ├── Favorite.java     # 收藏实体
│   │   │   │   ├── Order.java        # 订单实体
│   │   │   │   ├── OrderItem.java    # 订单项实体
│   │   │   │   ├── Shop.java         # 店铺实体
│   │   │   │   ├── Table.java        # 桌位实体
│   │   │   │   └── User.java         # 用户实体
│   │   │   ├── mapper/            # Mybatis-Plus Mapper接口
│   │   │   ├── service/           # 服务接口
│   │   │   │   └── impl/          # 服务实现类
│   │   │   ├── vo/                # 视图对象
│   │   │   └── common/            # 公共组件
│   │   │       ├── result/         # 统一响应格式
│   │   │       └── utils/          # 工具类
│   │   └── resources/
│   │       ├── application.yml     # 应用配置文件
│   │       └── schema.sql          # 数据库初始化脚本
├── miniapp/                       # 微信小程序
│   ├── pages/                     # 页面
│   │   ├── index/                # 首页（餐厅信息）
│   │   ├── menu/                 # 菜单页面
│   │   ├── cart/                 # 购物车
│   │   ├── order/                # 订单页面
│   │   ├── pay/                  # 支付页面
│   │   ├── favorite/             # 收藏页面
│   │   ├── mine/                 # 个人中心
│   │   ├── login/                # 登录页面
│   │   ├── about/                # 关于页面
│   │   └── settings/             # 设置页面
│   ├── components/                # 组件
│   ├── utils/                     # 工具类
│   │   └── request.js           # 网络请求封装
│   ├── images/                    # 图片资源
│   ├── app.js                    # 小程序入口
│   ├── app.json                  # 小程序配置
│   └── app.wxss                 # 全局样式
├── admin/                         # Vue管理后台
│   ├── src/
│   │   ├── views/                 # 页面
│   │   ├── api/                   # API接口
│   │   ├── utils/                 # 工具类
│   │   ├── router/                # 路由
│   │   └── store/                # 状态管理
│   ├── public/                    # 静态资源
│   ├── package.json               # 依赖配置
│   └── vue.config.js             # Vue配置
├── pom.xml                        # Maven配置
├── add_stock_field.sql            # 数据库升级脚本
└── README.md                      # 项目说明
```

## 🛠️ 技术栈与依赖

### 后端 (Spring Boot)
- **核心框架**: Spring Boot 2.6.13
- **ORM 框架**: Mybatis-Plus 3.5.3.1
- **数据库**: MySQL 8.0.31
- **数据库连接池**: Alibaba Druid 1.2.15
- **工具类库**: 
  - Hutool 5.8.11 (全能工具箱)
  - Lombok (简化 POJO 开发)
  - Fastjson 1.2.83 (JSON 解析)
- **微信集成**:
  - BinaryWang `weixin-java-miniapp` 4.5.0 (小程序 SDK)
  - BinaryWang `weixin-java-pay` 4.5.0 (支付 SDK)

### 微信小程序
- **开发框架**: 微信小程序原生开发
- **基础库版本**: 3.14.3 (支持 HarmonyOS)
- **功能特性**:
  - 微信支付集成
  - 微信一键登录
  - 页面路由与 TabBar 管理
  - 原生组件与自定义组件
  - 响应式布局设计

### 管理后台 (Vue.js)
- **核心框架**: Vue 2.6.14
- **UI 组件库**: Element UI 2.15.9
- **状态管理**: Vuex 3.6.2
- **路由管理**: Vue Router 3.5.3
- **网络请求**: Axios 0.27.2
- **构建工具**: Vue CLI 5.0.0

## 🚀 快速开始

### 0. 推荐开发流程（本仓库默认）
1. 初始化 MySQL 数据库并导入脚本（见“2. 数据库初始化”）
2. 启动后端（端口 617，上下文 `/api`）
3. 启动管理后台（端口 8081，`/api` 代理到后端）
4. 微信开发者工具导入 `miniapp/`，确认 `baseUrl` 指向后端
5. 先登录获取 token，再做“新增菜品/下单/支付”等需要鉴权的操作

### 1. 环境准备
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Node.js 14+ (建议 LTS 版本)
- 微信开发者工具

### 2. 数据库初始化
```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE restaurant;

# 执行初始化脚本
mysql -u root -p restaurant < src/main/resources/schema.sql

# 如果需要添加库存字段（升级脚本）
mysql -u root -p restaurant < add_stock_field.sql
```

#### 2.1 管理后台登录所需 staff 表
- 新库：`schema.sql` 已包含 `staff` 表与示例员工数据
- 存量库：如果登录时报“staff 表不存在”，执行补丁脚本 `deploy/db_patch_add_staff.sql`

### 3. 后端启动

#### 3.1 配置数据库连接
修改 `src/main/resources/application.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    druid:
      driver-class-name: com.mysql.cj.jdbc.Driver
      url: jdbc:mysql://localhost:3306/restaurant?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
      username: root
      password: your_password
      initial-size: 5
      min-idle: 5
      max-active: 20
      max-wait: 60000
```

#### 3.2 配置微信参数
配置微信小程序和支付参数：
```yaml
wx:
  miniapp:
    appid: your_appid                    # 小程序 AppID
    secret: your_secret                  # 小程序 AppSecret
  pay:
    appid: your_appid                    # 支付 AppID
    mchId: your_mch_id                   # 商户号
    apiKey: your_api_key                 # API密钥
    certPath: your_cert_path             # 证书路径
```

#### 3.3 启动后端服务
```bash
# 进入项目目录
cd d:\develop\workspace\demo

# 清理并编译启动
mvn clean spring-boot:run -DskipTests

# 或者分步执行
mvn clean compile
mvn spring-boot:run
```

#### 3.4 验证后端启动
启动成功后会看到以下日志：
```
Tomcat started on port(s): 617 (http) with context path '/api'
Started RestaurantApplication in X.XXX seconds
```

#### 3.5 测试API接口
```bash
# 测试店铺信息接口
curl http://localhost:617/api/mini/shop/info?id=1

# 测试菜品列表接口
curl http://localhost:617/api/mini/dish/list?shopId=1
```

#### 3.6 鉴权与 token（重要）
- 统一使用 `Authorization: Bearer <token>` 传递身份
- `/mini/**`：除 `/mini/user/login`、`/mini/shop/**`、`/mini/dish/**`、`/mini/table/**` 外均需要用户 token
- `/admin/**`：除 `/admin/auth/login` 外均需要员工 token
- `/upload/**`：需要员工 token（管理后台上传图片会自动携带）

#### 3.7 本地测试与构建
```bash
# 运行后端测试
mvn test
```
- 如需查看后端端口是否启动：`netstat -ano | findstr :617`
- 图片上传落盘默认使用 `D:/upload/images/`，确保当前机器该目录可写

### 4. 微信小程序

#### 4.1 开发环境准备
1. **下载微信开发者工具**
   - 访问 [微信公众平台](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
   - 下载对应平台的开发者工具

2. **注册小程序账号**
   - 访问 [微信公众平台](https://mp.weixin.qq.com/)
   - 注册小程序账号并获取 AppID

#### 4.2 项目配置
1. **导入项目**
   ```bash
   # 使用微信开发者工具打开 miniapp 目录
   # 选择"导入项目"
   # 项目目录选择：d:\develop\workspace\demo\miniapp
   ```

2. **修改配置文件**
   
   **app.json 配置：**
   ```json
   {
     "pages": [
       "pages/index/index",
       "pages/menu/menu",
       "pages/cart/cart",
       "pages/order/order",
       "pages/pay/pay",
       "pages/favorite/favorite",
       "pages/mine/mine",
       "pages/login/login",
       "pages/about/about",
       "pages/settings/settings"
     ],
     "tabBar": {
       "list": [
         {
           "pagePath": "pages/index/index",
           "text": "首页",
           "iconPath": "images/home.png",
           "selectedIconPath": "images/home-active.png"
         },
         {
           "pagePath": "pages/menu/menu",
           "text": "菜单",
           "iconPath": "images/menu.png",
           "selectedIconPath": "images/menu-active.png"
         },
         {
           "pagePath": "pages/order/order",
           "text": "订单",
           "iconPath": "images/order.png",
           "selectedIconPath": "images/order-active.png"
         },
         {
           "pagePath": "pages/mine/mine",
           "text": "我的",
           "iconPath": "images/mine.png",
           "selectedIconPath": "images/mine-active.png"
         }
       ]
     }
   }
   ```

3. **网络请求配置**
   
   **utils/request.js：**
   - 默认 `baseUrl = http://localhost:617/api`
   - 自动携带 `Authorization: Bearer <token>`（从 `app.globalData.token` 或 storage 读取）
   - 接口返回 `code !== 1` 会 toast 并 reject
   代码位置：[miniapp/utils/request.js](file:///d:/develop/workspace/demo/miniapp/utils/request.js)

4. **全局配置**
   
   **app.js 配置：**
   ```javascript
   App({
     globalData: {
       shopId: 1,           // 默认店铺ID
       tableNo: '',         // 桌号
       userInfo: null,      // 用户信息
       baseUrl: 'http://localhost:617/api'
     }
   })
   ```

#### 4.3 页面功能说明

**首页 (pages/index/index)**
- 餐厅信息展示
- 桌号选择功能
- 今日推荐菜品
- 快捷操作按钮

**菜单页 (pages/menu/menu)**
- 左侧分类导航
- 右侧菜品列表
- 收藏和购物车功能
- 菜品搜索功能

**购物车 (pages/cart/cart)**
- 购物车商品管理
- 数量调整
- 价格计算
- 订单备注

**订单页 (pages/order/order)**
- 订单列表展示
- 订单状态跟踪
- 订单详情查看
- 支付状态显示

**个人中心 (pages/mine/mine)**
- 用户信息展示
- 历史订单
- 收藏菜品
- 设置功能

#### 4.4 编译和运行
1. **编译项目**
   - 在微信开发者工具中点击"编译"
   - 检查控制台是否有错误

2. **调试运行**
   - 使用真机调试或模拟器
   - 检查网络请求是否正常
   - 验证功能是否完整

3. **发布准备**
   - 上传代码到微信后台
   - 提交审核
   - 发布上线

#### 4.5 桌码扫码直达菜单
- 小程序支持从桌码自动写入 `tableNo` 并直达菜单页，无需手动选择桌号
- 桌码参数支持两种来源：
  - 小程序码的 `scene`：`shopId=1&tableNo=A01`
  - 普通 path/query：`pages/menu/menu?shopId=1&tableNo=A01`
- 管理后台“桌位管理”提供“桌码”按钮，可生成对应桌位的小程序码（需要配置 `wx.miniapp.appid/secret`）

### 5. 管理后台

#### 5.1 环境准备
1. **Node.js 环境**
   ```bash
   # 检查 Node.js 版本（建议 14+）
   node --version
   
   # 检查 npm 版本
   npm --version
   ```

2. **进入项目目录**
   ```bash
   cd d:\develop\workspace\demo\admin
   ```

#### 5.2 依赖安装
```bash
# 安装项目依赖
npm install

# 或者使用 yarn
yarn install
```

#### 5.3 项目配置

**vue.config.js 配置：**
```javascript
const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 8081,                    // 开发服务器端口
    proxy: {
      '/api': {
        target: 'http://localhost:617',  // 后端服务地址
        changeOrigin: true
      }
    }
  }
})
```

**package.json 主要依赖：**
```json
{
  "dependencies": {
    "vue": "^2.6.14",
    "vue-router": "^3.5.3",
    "vuex": "^3.6.2",
    "axios": "^0.27.2",
    "element-ui": "^2.15.9"
  },
  "devDependencies": {
    "@vue/cli-service": "~5.0.0",
    "vue-template-compiler": "^2.6.14"
  }
}
```

#### 5.4 启动开发服务器
```bash
# 启动开发服务器
npm run serve

# 或者
yarn serve
```

#### 5.5 访问管理后台
启动成功后访问：`http://localhost:8081/#/login`

#### 5.5.1 默认示例账号（无密码）
- 店铺ID：1
- 手机号：13800000000
- 姓名：管理员

#### 5.6 页面功能说明

**仪表盘 (Dashboard)**
- 今日营业额统计
- 订单数量统计
- 热门菜品排行
- 实时订单监控

**店铺管理 (Shop Management)**
- 店铺基本信息维护
- 营业时间设置
- 联系方式管理
- 营业状态控制

**分类管理 (Category Management)**
- 菜品分类的增删改查
- 分类排序调整
- 分类状态管理

**菜品管理 (Dish Management)**
- 菜品信息维护（名称、价格、描述）
- 菜品图片上传
- 分类归属管理
- 库存状态控制

**订单管理 (Order Management)**
- 订单列表展示
- 订单状态更新（待接单、制作中、已完成）
- 订单详情查看
- 订单统计功能

**桌位管理 (Table Management)**
- 桌号信息维护
- 桌位状态监控
- 二维码生成
- 桌位布局管理

**统计分析 (Statistics)**
- 营业额统计（日、周、月）
- 菜品销量统计
- 用户行为分析
- 收入趋势分析

#### 5.7 构建和部署
```bash
# 构建生产版本
npm run build

# 构建完成后会在 dist 目录生成静态文件
# 可以部署到 Nginx、Apache 等 Web 服务器
```

建议生产环境使用 Nginx 提供管理后台静态资源，并将 `/api/` 反向代理到后端（示例见 `deploy/nginx.restaurant.conf`）。

如果管理后台不是部署在站点根路径（例如部署到 `/admin/` 子目录），需要确保构建产物使用相对路径加载静态资源；本项目已在 `admin/vue.config.js` 设置 `publicPath: './'`，重新构建并发布即可适配。

#### 5.8 API 接口配置

管理后台请求封装会自动附加 token，并在 401 时跳转登录页：  
[request.js](file:///d:/develop/workspace/demo/admin/src/utils/request.js)

#### 5.9 路由配置
```javascript
// router/index.js
import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../views/login/index.vue'
import Dish from '../views/dish/index.vue'
import Category from '../views/category/index.vue'
import Order from '../views/order/index.vue'
import Table from '../views/table/index.vue'
import Shop from '../views/shop/index.vue'
import Statistics from '../views/statistics/index.vue'
import Settings from '../views/settings/index.vue'
import Staff from '../views/staff/index.vue'

Vue.use(VueRouter)

const routes = [
  { path: '/', redirect: '/statistics' },
  { path: '/login', component: Login },
  { path: '/dish', component: Dish },
  { path: '/category', component: Category },
  { path: '/order', component: Order },
  { path: '/table', component: Table },
  { path: '/shop', component: Shop },
  { path: '/settings', component: Settings },
  { path: '/staff', component: Staff },
  { path: '/statistics', component: Statistics }
]

const router = new VueRouter({
  mode: 'hash',
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path === '/login') {
    next()
    return
  }
  const token = localStorage.getItem('token')
  if (!token) {
    next('/login')
    return
  }
  next()
})

export default router
```

## 🖼️ 图片与上传
- 小程序端菜品图：`image` 为空时回退到内置默认图 `miniapp/images/food.png`
- 管理后台菜品图：未上传时显示默认占位图（不写入数据库）
- 上传接口：`POST /api/upload/image?dir=dish`
  - 需要员工 token（`Authorization: Bearer <token>`）
  - 落盘：`D:/upload/images/dish/<shopId>/<yyyyMMdd>/...`
  - 访问：`/api/images/dish/<shopId>/<yyyyMMdd>/...`

## ✨ 功能特性

### 顾客端 (小程序)
- **🏠 首页改造**: 餐厅信息突出展示，完全配置化
  - 餐厅大图横幅
  - 营业状态实时显示
  - 详细信息（地址、电话、营业时间）
  - 快捷功能区（选择桌号、开始点餐、我的订单）
  - 今日推荐菜品横向滚动

- **📋 菜单浏览**: 分类展示、菜品详情、热销推荐
  - 左侧分类导航
  - 右侧菜品列表
  - 收藏和加入购物车按钮
  - 菜品图片、价格、描述

- **🛒 购物车管理**: 实时计算、数量调整、订单备注
  - 购物车底部栏显示
  - 商品数量和总价计算
  - 跳转结算功能

- **💳 支付流程**: 微信支付集成
  - 订单确认页面
  - 微信支付接口
  - 支付状态跟踪

- **📱 订单跟踪**: 实时查看制作与出餐状态
  - 订单列表展示
  - 订单详情查看
  - 订单状态更新

- **👤 个人中心**: 历史订单、收藏菜品
  - 用户信息展示
  - 订单统计
  - 收藏菜品管理

### 商家端 (管理后台)
- **📊 营业概览**: 实时营业额统计、热门菜品排行
  - 今日营业额
  - 订单数量统计
  - 热门菜品分析

- **🏪 店铺设置**: 餐厅信息实时同步、打烊/营业状态切换
  - 店铺基本信息维护
  - 营业时间设置
  - 联系方式管理

- **🍽️ 菜单管理**: 菜品分类、价格/图片维护、库存状态控制
  - 分类增删改查
  - 菜品信息管理
  - 库存状态控制

- **📝 订单处理**: 实时接单、出餐管理
  - 订单列表展示
  - 订单状态更新
  - 订单详情查看

- **🪑 桌位维护**: 桌号管理、状态监控、二维码生成
  - 桌位信息管理
  - 桌位状态监控
  - 二维码生成

## 🔧 开发规范

### 代码规范
- 遵循阿里巴巴Java开发手册
- 使用Lombok简化代码
- 统一响应格式 `Result<T>`
- RESTful API设计规范

### 数据库规范
- 表名使用下划线命名
- 字段名使用下划线命名
- Java实体使用驼峰命名
- MyBatis-Plus自动映射

### 配置与安全注意事项
- 生产环境务必覆盖 `auth.secret`，不要使用默认值（默认是 `demo-secret`）
- 不要把 token、支付密钥、证书路径等敏感信息写入前端代码或提交到仓库
- 下单金额以服务端计算为准，前端传入价格/总价字段不应被信任
- 上传接口已要求员工 token；生产环境建议将上传目录改为可配置路径或对象存储

### 前端规范
- 小程序使用原生开发
- 管理后台使用Vue + Element UI
- 统一错误处理
- 响应式设计

## 🐛 问题解决

### 常见问题

#### 1. 后端连接失败
```bash
# 检查端口占用
netstat -ano | findstr :617

# 重新启动后端
mvn clean spring-boot:run -DskipTests
```

#### 2. 小程序图片加载失败
- 检查图片路径是否正确
- 确保图片文件存在
- 使用占位图片处理缺失资源

#### 3. 管理后台无法访问
- 检查代理配置是否正确
- 确认后端服务正常运行
- 检查CORS配置

#### 3.1 管理后台提示“网络错误”（接口 500）
- 优先直接访问 `http://localhost:617/api/health`，确认后端已启动且可用
- 若通过 `:8081/api/...` 访问，检查管理后台开发服务的代理是否指向正确的后端地址（见 `admin/vue.config.js`）
- 若后端已启动但统计接口仍 500，检查后端日志是否存在空字段导致的空指针（已对统计接口做了空值保护）

#### 3.2 接口返回 401（未登录）
- 小程序端需要先完成登录获取 token，后续请求会自动携带 `Authorization: Bearer <token>`
- 管理后台需要先访问 `/#/login` 登录，登录后会在本地保存 token 并自动附加到请求头
- 若管理后台登录时报“staff 表不存在”，需要先初始化数据库（执行 `src/main/resources/schema.sql` 或执行 `deploy/db_patch_add_staff.sql` 补齐 staff 表）

#### 3.3 管理后台默认登录账号（示例数据）
- 店铺ID：1
- 手机号：13800000000
- 姓名：管理员

#### 4. 菜单按钮显示问题
- 检查CSS样式是否正确
- 确认WXML结构完整
- 验证flex布局设置

## 📝 更新日志

### v1.0.0 (2026-03-10)
- ✅ 完成基础功能开发
- ✅ 首页改造，突出餐厅信息
- ✅ 菜单页面按钮显示优化
- ✅ 后端CORS配置修复
- ✅ 管理后台代理配置修复
- ✅ 数据库库存字段添加
- ✅ 跨域问题解决

## 📞 技术支持

如有问题，请检查：
1. 后端服务是否正常启动
2. 数据库连接是否正确
3. 配置文件是否完整
4. 网络请求地址是否正确

---

🎉 **扫码点餐小程序** - 让点餐更简单，让管理更高效！
=======
# Vx-QR-code-ordering-mini-program
微信扫码点餐小程序毕设
>>>>>>> f51c3b31d625556cf7e1aa3621792d77af77cdb1
