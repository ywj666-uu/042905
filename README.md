# 社区互助时间银行系统

## 项目简介

"社区互助时间银行"系统是一个创新的社会化服务平台，核心理念是**"存储时间，兑换帮助"**。用户通过为他人提供志愿服务赚取"时间币"，并用这些"时间币"兑换其他用户的帮助。

### 核心价值

- **时间量化**：将非标准化的志愿服务进行时间量化
- **智能流通**：实现服务提供者与需求者的智能匹配
- **信用评估**：基于交易行为建立用户信用体系
- **社会互助**：构建互帮互助的社区生态

### 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.15 | 后端核心框架 |
| Vue.js | 3.2+ | 前端框架 |
| Element Plus | 2.3+ | 前端UI组件库 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 6.0+ | 缓存中间件 |
| JWT | 0.11.5 | 身份认证 |
| Pinia | 2.0+ | 状态管理 |
| Vite | 4.2+ | 前端构建工具 |

## 项目结构

```
042905/
├── time-bank-server/          # 后端Spring Boot项目
│   ├── src/main/java/com/timebank/
│   │   ├── TimeBankApplication.java    # 启动类
│   │   ├── controller/                  # 控制器层
│   │   │   ├── AuthController.java     # 认证控制器
│   │   │   ├── UserController.java     # 用户控制器
│   │   │   ├── ServiceController.java  # 服务控制器
│   │   │   └── OrderController.java    # 订单控制器
│   │   ├── service/                     # 业务逻辑层
│   │   │   ├── UserService.java
│   │   │   ├── ServiceService.java
│   │   │   ├── OrderService.java
│   │   │   └── TransactionService.java
│   │   ├── repository/                  # 数据访问层
│   │   ├── entity/                      # 实体类
│   │   ├── dto/                         # 数据传输对象
│   │   ├── security/                    # 安全认证
│   │   ├── exception/                   # 异常处理
│   │   └── common/                      # 公共组件
│   ├── src/main/resources/
│   │   ├── application.yml              # 配置文件
│   │   └── db/init.sql                  # 数据库初始化脚本
│   └── pom.xml                          # Maven依赖
│
├── time-bank-web/              # 前端Vue.js项目
│   ├── src/
│   │   ├── main.js                       # 入口文件
│   │   ├── App.vue                       # 根组件
│   │   ├── router/index.js               # 路由配置
│   │   ├── api/index.js                  # API接口
│   │   ├── stores/user.js                # 状态管理
│   │   ├── views/                        # 页面组件
│   │   │   ├── Home.vue                  # 首页
│   │   │   ├── Login.vue                 # 登录页
│   │   │   ├── Register.vue              # 注册页
│   │   │   ├── Services.vue              # 服务列表
│   │   │   ├── ServiceDetail.vue         # 服务详情
│   │   │   ├── PublishService.vue        # 发布服务
│   │   │   ├── Profile.vue               # 个人中心
│   │   │   ├── MyOrders.vue              # 我的订单
│   │   │   ├── MyServices.vue            # 我的服务
│   │   │   ├── Transactions.vue          # 交易记录
│   │   │   └── Rankings.vue              # 排行榜
│   │   ├── components/                   # 公共组件
│   │   │   ├── AppHeader.vue             # 头部导航
│   │   │   ├── ServiceCard.vue           # 服务卡片
│   │   │   └── CategoryList.vue          # 分类列表
│   │   └── assets/styles/main.css        # 全局样式
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
└── README.md
```

## 核心功能

### 用户模块
- 用户注册/登录（JWT认证）
- 个人信息管理
- 时间余额查询
- 信用分展示

### 服务模块
- 服务发布/编辑/删除
- 服务分类浏览
- 服务搜索功能
- 热门服务排行

### 订单模块
- 服务预约
- 订单状态管理（待确认/进行中/已完成/已取消）
- 订单评价与评分
- 双向评价系统

### 交易模块
- 时间币转账（完成订单时自动转账）
- 交易记录查询
- 收入/支出分类查看

### 排行榜
- 时间余额排行榜
- 信用分排行榜

## 数据模型

### 核心实体关系

```
用户(User) ──1:N──> 服务(Service)
   │                  │
   │                  │
   └───1:N──> 订单(Order) <──1:N──┘
                  │
                  │
                  └──1:N──> 交易记录(Transaction)
```

### 主要字段说明

**用户表 (users)**
- `time_balance`: 时间余额（核心货币）
- `credit_score`: 信用分（0-100分）
- `total_services`: 完成服务次数
- `total_orders`: 下单次数

**服务表 (services)**
- `time_price`: 时间价格（小时）
- `category`: 服务分类
- `status`: 状态（available/deleted）

**订单表 (orders)**
- `time_amount`: 交易时间数量
- `status`: 状态（pending/accepted/completed/cancelled）
- `provider_rating/consumer_rating`: 双向评分

**交易记录表 (transactions)**
- `transaction_type`: 交易类型（income/payment）
- `balance_before/after`: 交易前后余额

## 快速开始

### 环境要求

- JDK 1.8+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 后端启动

1. **创建数据库**
```sql
CREATE DATABASE time_bank DEFAULT CHARACTER SET utf8mb4;
```

2. **执行初始化脚本**（可选，包含测试数据）
```
执行 time-bank-server/src/main/resources/db/init.sql
```

3. **修改配置**

编辑 `time-bank-server/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/time_bank?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root  # 改为你的MySQL用户名
    password: root  # 改为你的MySQL密码
  redis:
    host: localhost
    port: 6379
    password:      # 有密码则填写
```

4. **启动后端服务**
```bash
cd time-bank-server
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

1. **安装依赖**
```bash
cd time-bank-web
npm install
```

2. **启动开发服务器**
```bash
npm run dev
```

前端服务将在 http://localhost:3000 启动

3. **构建生产版本**
```bash
npm run build
```

### 测试账号

执行初始化脚本后，可使用以下账号测试：

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | 123456 | 管理员（测试用户） |
| user1 | 123456 | 普通用户 |
| user2 | 123456 | 普通用户 |

## API接口

### 认证接口
```
POST /api/auth/login      - 登录
POST /api/auth/register   - 注册
GET  /api/auth/me         - 获取当前用户信息
```

### 用户接口
```
GET    /api/users/:id              - 获取用户信息
PUT    /api/users/me               - 更新当前用户信息
GET    /api/users/me/transactions  - 获取交易记录
GET    /api/users/top/time-balance - 时间余额排行
GET    /api/users/top/credit-score - 信用分排行
```

### 服务接口
```
GET    /api/services               - 获取服务列表
GET    /api/services/:id           - 获取服务详情
POST   /api/services               - 发布服务
PUT    /api/services/:id           - 更新服务
DELETE /api/services/:id           - 删除服务
GET    /api/services/search        - 搜索服务
GET    /api/services/category/:cat - 按分类获取服务
GET    /api/services/hot           - 热门服务
GET    /api/services/my            - 我的服务
```

### 订单接口
```
POST   /api/orders                 - 创建订单
GET    /api/orders/:id             - 获取订单详情
PUT    /api/orders/:id/accept      - 接受订单
PUT    /api/orders/:id/complete    - 完成订单
PUT    /api/orders/:id/cancel      - 取消订单
POST   /api/orders/:id/rate-provider  - 评价服务者
POST   /api/orders/:id/rate-consumer  - 评价购买者
GET    /api/orders/my/consumer     - 我购买的订单
GET    /api/orders/my/provider     - 我出售的订单
```

## 业务流程

### 服务发布流程
```
用户登录 → 发布服务（填写信息）→ 服务上架 → 等待被预约
```

### 订单交易流程
```
1. 用户浏览服务 → 预约服务（下单）
2. 服务提供者 → 接受订单
3. 双方线下完成服务
4. 用户确认完成 → 时间币自动转账
5. 双方互相评价 → 更新信用分
```

### 时间币流转
```
服务完成时：
购买者(time_balance) -= order.time_amount
服务者(time_balance) += order.time_amount

同时生成两条交易记录：
- 购买者：payment 支出
- 服务者：income  收入
```

## 信用评分机制

- **初始信用分**：100分
- **好评（4-5星）**：+2分
- **差评（1-2星）**：-2分
- **评分范围**：0-100分

信用分影响：
- 影响用户在排行榜的排名
- 影响其他用户对其服务的信任感

## 缓存策略

使用Redis缓存热点数据，提升系统性能：

| 缓存Key | 数据 | 说明 |
|---------|------|------|
| topUsers::timeBalance | TOP10时间余额用户 | 1小时过期 |
| topUsers::creditScore | TOP10信用分用户 | 1小时过期 |
| recentServices | 最近发布服务 | 30分钟过期 |
| hotServices | 热门服务 | 30分钟过期 |

## 部署建议

### 开发环境
- 后端：Spring Boot内置Tomcat
- 前端：Vite开发服务器
- 数据库：本地MySQL + Redis

### 生产环境
- 后端：部署为独立JAR包或Docker容器
- 前端：构建静态文件，Nginx部署
- 数据库：MySQL主从复制，Redis集群
- 反向代理：Nginx处理静态资源和API转发

### Nginx配置示例
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 前端静态资源
    location / {
        root /path/to/time-bank-web/dist;
        try_files $uri $uri/ /index.html;
    }
    
    # 后端API代理
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

## 安全特性

1. **JWT认证**：无状态Token认证机制
2. **密码加密**：BCrypt不可逆加密
3. **接口授权**：基于路由的权限控制
4. **CORS配置**：跨域安全控制
5. **输入验证**：后端参数校验
6. **全局异常处理**：统一错误响应

## 扩展方向

### 功能扩展
- [ ] 即时通讯功能（WebSocket）
- [ ] 地理位置服务（LBS）
- [ ] 服务推荐算法
- [ ] 举报/投诉机制
- [ ] 系统消息通知
- [ ] 数据统计仪表盘

### 技术优化
- [ ] 引入消息队列（RabbitMQ）
- [ ] 添加服务监控（Prometheus）
- [ ] 实现接口限流
- [ ] 添加API文档（Swagger）
- [ ] 单元测试覆盖
- [ ] 集成测试

## 许可证

本项目仅供学习交流使用。

## 贡献

欢迎提交 Issue 和 Pull Request 改进此项目。
