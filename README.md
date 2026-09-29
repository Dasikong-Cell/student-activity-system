# 学生会官方活动报名系统

> Student Activity Registration System —— 面向高校学生会场景的活动发布、报名、审核、签到一站式管理平台

[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5-orange.svg)](https://vuejs.org/)
[![Element Plus](https://img.shields.io/badge/Element%20Plus-2.14-teal.svg)](https://element-plus.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://dev.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)

---

## 项目简介

本系统为高校学生会提供活动全生命周期管理能力，覆盖从活动发布、学生报名、人工审核、位置签到到名单导出的完整闭环。

### 核心功能

| 模块 | 功能 |
|------|------|
| 👤 用户模块 | 学生学号注册/登录、管理员角色区分、JWT 认证 |
| 📢 活动管理 | 管理员发布/编辑/下架活动、设置报名时间/人数上限/审核开关 |
| ✍️ 报名功能 | 学生提交报名、重复报名拦截、乐观锁防超报、名额满自动关闭 |
| ✅ 审核模块 | 管理员审核通过/驳回、填写驳回原因、状态实时通知 |
| 📍 位置签到 | 浏览器 GPS 定位 + Haversine 距离计算，判断有效签到范围 |
| 📊 数据导出 | EasyExcel 导出报名名单（学号、姓名、联系方式） |
| 🔔 消息通知 | 报名成功、审核结果站内消息推送 |

### 角色权限

```
学生（student）                管理员（admin / 学生会干事）
├── 查看活动列表                ├── 仪表盘统计
├── 查看活动详情                ├── 发布 / 编辑 / 下架活动
├── 提交 / 取消报名              ├── 审核报名（通过 / 驳回）
├── 查看审核状态                ├── 导出报名名单 Excel
├── 位置签到                    ├── 管理用户 / 通知公告
└── 查看消息通知                └── 查看全部报名记录
```

---

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.5 | 应用框架 |
| MyBatis-Plus | 3.5.5 | ORM / 乐观锁 / 分页 |
| MySQL | 8.0.44 | 数据库 |
| Hutool | 5.8.26 | 工具库 |
| EasyExcel | 3.3.3 | 名单导出 |
| JWT | — | 身份认证 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5 | 视图框架 |
| Element Plus | 2.14 | UI 组件库 |
| Vite | 8.2 | 构建工具 |
| Pinia | 4.x | 状态管理 |
| Vue Router | 4.x | 路由 |
| Axios | 1.x | HTTP 客户端 |
| ECharts | 6.x | 管理员仪表盘图表 |
| Day.js | 1.x | 日期处理 |

---

## 项目结构

```
student-activity-system/
├── backend/                      # Spring Boot 后端
│   ├── src/main/java/com/example/activity/
│   │   ├── ActivityApplication.java          # 启动类
│   │   ├── common/                           # 通用类（R 响应、异常处理）
│   │   ├── config/                           # 配置（MyBatis-Plus、跨域、拦截器）
│   │   ├── controller/                       # REST 控制器
│   │   ├── dto/                              # 数据传输对象
│   │   ├── entity/                           # 数据库实体
│   │   ├── mapper/                           # MyBatis-Plus Mapper
│   │   ├── service/impl/                     # 业务逻辑实现
│   │   └── util/                             # 工具类（JWT、密码、拦截器）
│   ├── src/main/resources/
│   │   └── application.yml                   # 应用配置
│   ├── sql/                                  # 数据库脚本
│   │   ├── init.sql                          # 建表脚本
│   │   └── migration-enhance.sql             # 增强字段迁移
│   └── pom.xml
├── frontend/                     # Vue3 前端
│   ├── src/
│   │   ├── api/                              # Axios 接口封装
│   │   ├── components/Layout.vue             # 学生端顶部导航布局
│   │   ├── stores/user.js                    # Pinia 用户状态
│   │   ├── router/index.js                   # 路由配置
│   │   ├── views/
│   │   │   ├── Login.vue                     # 登录
│   │   │   ├── Register.vue                  # 注册
│   │   │   ├── Home.vue                      # 学生首页
│   │   │   ├── ActivityList.vue              # 活动列表
│   │   │   ├── ActivityDetail.vue            # 活动详情
│   │   │   ├── MyRegistrations.vue           # 我的报名
│   │   │   ├── AdminLayout.vue               # 管理员侧边栏布局
│   │   │   ├── AdminDashboard.vue            # 仪表盘
│   │   │   ├── AdminActivities.vue           # 活动管理
│   │   │   ├── AdminRegistrations.vue        # 报名管理
│   │   │   ├── AdminUsers.vue                # 用户管理
│   │   │   └── AdminNotifications.vue         # 通知公告
│   │   ├── App.vue
│   │   └── main.js
│   ├── vite.config.js
│   └── package.json
├── LICENSE
├── .gitignore
└── README.md
```

---

## 数据库设计

### 核心表

```sql
-- 用户表
user (id, username, password, nickname, role, student_no, faculty, major, status, created_at)

-- 活动表
activity (id, title, description, category, location, start_time, end_time,
          registration_start_time, registration_end_time,
          max_participants, current_participants, need_review,
          checkin_lat, checkin_lng, checkin_radius,    -- 位置签到
          version, status, organizer_id, created_at)   -- version 乐观锁

-- 报名表
registration (id, user_id, activity_id, status, reason, created_at)
-- status: pending → approved / rejected → checked_in / cancelled

-- 通知表
notification (id, user_id, title, content, is_read, created_at)
```

### 关键约束

- 报名表 `(user_id, activity_id)` 联合唯一索引 → 防止重复报名
- 活动表 `current_participants` 通过 `version` 字段做乐观锁 → 防止并发超报
- 报名状态机严格单向流转，后端二次校验

---

## 环境要求

| 依赖 | 最低版本 |
|------|----------|
| JDK | 21 |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Node.js | 20+ |
| pnpm | 9+ |

---

## 快速开始

### 1. 克隆仓库

```bash
git clone git@gitee.com:grand-minister-of-works/student-activity-system.git
cd student-activity-system
```

### 2. 初始化数据库

```bash
mysql -u root -p123456 < backend/sql/init.sql
mysql -u root -p123456 < backend/sql/migration-enhance.sql
```

或进入 MySQL 手动执行两个 SQL 文件。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
# 后端启动在 http://localhost:8088
```

配置文件默认：
- 数据库：`student_activity`，用户 `root`，密码 `123456`
- JWT 有效期：24 小时
- 跨域：已允许 `localhost:5173`

如需修改，编辑 `backend/src/main/resources/application.yml`。

### 4. 启动前端

```bash
cd frontend
pnpm install
pnpm dev
# 前端启动在 http://localhost:5173
# 已配置 /api → http://localhost:8088 代理
```

### 5. 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | `admin` | `123456` |
| 学生 | `student`（或任意学号注册） | `123456` |

---

## 核心亮点实现

### 乐观锁防超报

```java
// ActivityServiceImpl —— 原子更新，并发自动重试
LambdaUpdateWrapper<Activity> uw = new LambdaUpdateWrapper<>();
uw.eq(Activity::getId, activityId);
uw.setSql("current_participants = current_participants + 1");
uw.lt(Activity::getCurrentParticipants, activity.getMaxParticipants());
int rows = baseMapper.update(null, uw);
if (rows == 0) throw new IllegalStateException("名额已满");
```

### 位置签到

```javascript
// 前端：浏览器定位
navigator.geolocation.getCurrentPosition(pos => {
  const { latitude, longitude } = pos.coords;
  api.checkin(registrationId, latitude, longitude);
});
```

```java
// 后端：Haversine 公式计算球面距离
double distance = haversine(activity.getCheckinLat(), activity.getCheckinLng(), lat, lng);
if (distance > activity.getCheckinRadius()) {
  return R.fail("签到位置超出有效范围（约" + Math.round(distance) + "米）");
}
```

### 两端界面分离

```
学生端（白色顶部导航）            管理员端（深色侧边栏）
┌──────────────────────┐        ┌──────┬─────────────┐
│ 📢 学生会 | 首页 活动 │        │ 🎛️   │ 仪表盘       │
├──────────────────────┤        │      │ 活动管理     │
│ 统计卡片 + 活动列表   │        │      │ 报名管理     │
│ + 通知 + 我的待办     │        │      │ 用户管理     │
└──────────────────────┘        └──────┴─────────────┘
```

路由守卫根据 `role` 字段自动跳转对应界面，后端 `AdminCheckInterceptor` 二次拦截管理员接口。

---

## 使用说明

### 学生端

1. 打开 `http://localhost:5173`，点击注册 → 填写学号 + 密码
2. 登录后默认进入学生首页 `/home`
3. 浏览活动 → 点击卡片进入详情 → 提交报名
4. 在「我的报名」查看审核状态
5. 活动现场打开详情页 → 点击「位置签到」

### 管理员端

1. 使用 `admin / 123456` 登录 → 自动进入 `/admin/dashboard`
2. 仪表盘：活动总数、报名总数、分类分布、状态统计、近 7 天报名趋势
3. 活动管理：发布 / 编辑 / 下架，填写位置签到坐标和范围
4. 报名管理：审核报名（通过 / 驳回）、导出 Excel
5. 用户管理：查看 / 禁用学生账号
6. 通知公告：发布系统通知

---

## 生产部署建议

- **打包后端**：`cd backend && mvn clean package -DskipTests` → 生成 `target/activity-1.0.0.jar`
- **打包前端**：`cd frontend && pnpm build` → 生成 `dist/`，用 Nginx 托管
- **反向代理**：Nginx 把 `/api` 转发到后端 8088 端口
- **数据库安全**：修改 `application.yml` 中默认密码，MySQL 只监听内网
- **JWT 密钥**：替换为随机生成的长字符串
- **HTTPS**：生产环境必须启用 HTTPS，JWT Cookie 设置 Secure 标记

---

## 参与贡献

1. Fork 本仓库
2. 创建特性分支 `git checkout -b feature/你的功能`
3. 提交改动 `git commit -m "feat: xxx"`
4. 推送分支 `git push origin feature/你的功能`
5. 发起 Pull Request

---

## 许可证

[MIT License](./LICENSE) © 2025 杨欣宇

## 安全与部署

本仓库已落实以下生产就绪与安全加固（secret 已外置到环境变量，见 `.env.example`）：

- **密钥外置**：`DB_PASSWORD`、`JWT_SECRET` 等均通过环境变量注入，禁止在代码中硬编码。生产环境务必覆盖 `JWT_SECRET`。
- **Actuator 健康端点**：已引入 `spring-boot-starter-actuator`，仅暴露 `health`、`info`；`health` 的详细信息 `show-details: when_authorized`（携带有效凭证才展示）。
- **认证加固**：`JwtInterceptor` 默认要求登录，仅白名单内的公开 GET 端点（活动列表 `/api/activities`、活动详情 `/api/activities/{id}`）允许匿名访问；其余 `/api/**` 缺少有效 token 时返回 `401`。需要公开更多只读端点时，请显式扩展白名单并评估风险。
- **CORS 必须配置**：生产环境请设置环境变量 `CORS_ALLOWED_ORIGINS`（逗号分隔的允许来源），不要使用通配符配合凭证。`backend/src/main/resources/application.yml` 中默认仅放开本地前端来源。
- **不回显内部异常**：全局异常处理器对未捕获异常统一返回 `服务器内部错误`，完整堆栈仅记录在服务端日志，不向客户端泄露。
- **结构化日志**：`backend/src/main/resources/logback-spring.xml` 输出控制台 + 滚动文件，应用包 `INFO`、MyBatis/SQL 日志降为 `WARN`（已关闭 `StdOutImpl`，避免完整 SQL 与参数打印到 stdout）。
- **CI**：`.github/workflows/ci.yml` 使用 JDK 21 + `mvn -B test` 进行构建与测试。
- **输入校验**：如后续为登录/注册等接口补上带 `jakarta.validation` 约束的 DTO，请在 `@RequestBody` 上加 `@Valid`。

