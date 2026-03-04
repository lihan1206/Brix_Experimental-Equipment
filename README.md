# 实验设备管理系统 (Experimental Equipment Management System)

一个现代化的、完全容器化的实验室设备及低值易耗品全生命周期管理系统。本项目旨在通过信息化手段，实现对实验设备资产、耗材使用状况、维护预警及实验室治理的全面闭环管理。

## 🛠 技术栈
- **Frontend**: Vue 3 + Element Plus + Tailwind CSS + Vite
- **Backend**: Java 17 + Spring Boot 3.2.2 + Spring Data JPA
- **DB**: MySQL 8.0
- **Container**: Docker + Docker Compose

## 🚀 快速启动 (Docker)
1. **环境准备**: 确保您的机器上已安装并启动 **Docker Desktop**。
2. **一键启动**: 在项目根目录下打开终端，执行以下命令：
   ```bash
   docker compose up --build -d
   ```
3. **数据初始化**: 系统内置了 `DataInitializer`，启动时会自动完成数据库建表并写入包含设备信息、耗材计划、维修任务在内的全量中文测试数据，无需手动导入 SQL。
4. **访问链接**:
   - **前端界面**: [http://localhost:3493](http://localhost:3493)
   - **后端 API 文档**: [http://localhost:8493/api](http://localhost:8493/api) (RESTful 接口)
   - **数据库管理**: `localhost:3307` (用户名: `root`, 密码: `root`)

## 🧪 测试账号
- **用户名**: `admin`
- **密码**: `admin`

## 📸 功能介绍
### 1. 基础设备与固定资产管理
对实验室设备进行数字化建账，记录规格型号、单价、购置日期及保固状态。支持设备状态（闲置、在用、维修、报废）的实时流转控制。

### 2. 设备借还运转模块
追踪设备借用人及归还状态。系统会自动根据借还动作同步修改设备的主账状态，确保资产状态的准确性。

### 3. 维修与报废追踪
记录设备的维修花费及责任人。对无法修复的资产实行严格的报废登记流程，防止资产流失。

### 4. 低值易耗品申报与审批
引入“学期计划”审批机制。规范耗材的领用流程，支持计划内/计划外领用登记，并由管理员进行在线审核。

### 5. 多维统计分析仪表盘
通过 ECharts 动态展示设备库存占比、耗材消耗进度条以及各实验室的计划执行对比，为管理决策提供数据支持。

### 6. 实验室治理与安全提醒
内置主动式预警模块，自动提示“即将过期设备（质保预警）”以及“实验室定期巡检任务”，保障实验室运行安全。

---

## 📂 项目结构
```text
label-3493/
├── backend/                # Spring Boot 后端工程
│   ├── src/main/java/com/example/lab/
│   │   ├── config/         # 分层配置 (含 DataInitializer)
│   │   ├── controller/     # 业务层控制器 (REST APIs)
│   │   ├── dto/            # 数据传输对象 (聚合统计)
│   │   ├── entity/         # 数据库映射实体 (JPA)
│   │   └── repository/     # 数据库访问接口
│   ├── Dockerfile          # 后端 Docker 构建定义
│   └── pom.xml             # Maven 依赖管理
├── frontend/               # Vue 3 前端工程
│   ├── src/
│   │   ├── api.js          # API 服务请求封装
│   │   ├── layout/         # 页面框架与导航布局
│   │   ├── views/          # 业务视图页面 (借还、统计等)
│   │   ├── router.js       # 全局路由与登录守卫
│   │   └── App.vue         # Vue 根入口
│   ├── Dockerfile          # 前端 Nginx 部署容器定义
│   └── package.json        # 前端依赖配置
├── docker-compose.yml      # 全栈容器运行调度
├── SystemSummaryReport.md  # 系统整体设计细节总结
└── README.md               # 本说明文档
```
