# 产品项目档案管理系统

基于 Vue 3 + Spring Boot 3 + MyBatis-Plus 构建的企业级档案管理系统。

## 技术栈

### 后端
- Spring Boot 3.2.0
- MyBatis-Plus 3.5.5
- Spring Security + JWT
- MySQL 8.0+
- EasyExcel 3.3.2（Excel导入导出）
- Knife4j 4.4.0（API文档）
- Hutool 5.8.25（工具包）

### 前端
- Vue 3.4 + Vite 5
- Element Plus 2.5
- Pinia 2.1（状态管理）
- Vue Router 4.2
- Axios 1.6
- ECharts 5.5

## 项目结构

```
archive-system/
├── backend/                    # 后端项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/archive/
│       │   ├── ArchiveApplication.java    # 启动类
│       │   ├── aspect/                     # AOP切面（操作日志）
│       │   ├── common/                     # 通用组件（Result、异常处理等）
│       │   ├── config/                     # 配置类（Security、MyBatis、CORS等）
│       │   ├── controller/                 # 控制器层（9个Controller）
│       │   ├── dto/                        # 数据传输对象
│       │   ├── entity/                     # 实体类（9张表）
│       │   ├── mapper/                     # MyBatis Mapper接口
│       │   ├── security/                   # 安全模块（JWT、UserDetails）
│       │   ├── service/                    # 服务层（接口+实现）
│       │   └── utils/                      # 工具类
│       └── resources/
│           ├── mapper/                     # MyBatis XML映射
│           └── application.yml             # 配置文件
├── frontend/                   # 前端项目
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/                             # API请求层
│       ├── components/                      # 公共组件
│       ├── layout/                          # 布局组件
│       ├── router/                          # 路由配置
│       ├── store/                           # Pinia状态管理
│       ├── styles/                          # 全局样式
│       ├── utils/                           # 工具函数
│       └── views/                           # 页面视图
│           ├── archive/                     # 档案管理
│           ├── home/                        # 首页查询
│           ├── log/                         # 日志中心
│           ├── login/                       # 登录页
│           ├── product/                     # 产品管理
│           ├── project/                     # 项目管理
│           └── system/                      # 系统管理（用户、备份）
└── README.md
```

## 快速开始

### 1. 环境准备

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.0+

### 2. 数据库初始化

```bash
# 登录MySQL，执行建表脚本
mysql -u root -p < db-design-archive-system/schema.sql
```

脚本会自动创建 `archive_db` 数据库及9张数据表，并预置3个角色记录。

### 3. 后端启动

```bash
cd archive-system/backend

# 修改数据库连接（如需）
# 编辑 src/main/resources/application.yml 中的 datasource 配置

# 编译打包
mvn clean compile

# 启动应用
mvn spring-boot:run
```

后端启动后会自动初始化：
- 3个角色（管理员、市场维护人员、普通查询人员）
- 1个管理员账号（用户名: `admin`，密码: `123456`）

启动成功后访问 API 文档：http://localhost:8080/doc.html

### 4. 前端启动

```bash
cd archive-system/frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端启动后访问：http://localhost:5173

### 5. 默认账号

| 角色 | 用户名 | 密码 | 权限 |
|------|--------|------|------|
| 管理员 | admin | 123456 | 全部功能 |
| 市场人员 | （管理员创建） | - | 档案增删改查、导入导出 |
| 查看人员 | （管理员创建） | - | 仅查询、查看、导出 |

## 核心功能

### 档案管理
- 支持产品名称/型号/项目名称/编号多条件搜索
- 产品分类筛选、价格区间筛选、时间范围筛选
- 新增档案时自动查找或创建产品/项目（通过型号+项目名称关联）
- 同产品+同项目联合唯一约束，自动重复校验
- Excel批量导入（支持模板下载）、批量导出
- 附件上传与下载
- 软删除策略，保证数据可追溯

### 产品与项目双向关联
- 通过 `archive` 核心表实现产品与项目的多对多关系
- 可根据产品ID查询关联的所有项目档案
- 可根据项目ID查询关联的所有产品档案

### 权限控制
- 基于Spring Security + JWT的无状态认证
- 三种角色：ADMIN（管理员）、MARKET（市场维护）、VIEWER（普通查看）
- VIEWER角色隐藏价格信息（显示为 `***`）
- 方法级权限注解 `@PreAuthorize` 控制接口访问

### 操作日志
- AOP切面自动记录所有增删改操作
- 支持操作类型、操作人、时间范围查询
- 记录修改前/修改后数据（JSON格式）
- 日志导出Excel

### 数据备份
- 手动触发数据库备份（mysqldump）
- 备份文件下载
- 备份记录查询

## API 接口概览

| 模块 | 基础路径 | 说明 |
|------|---------|------|
| 认证 | /api/auth | 登录、获取用户信息、退出 |
| 档案 | /api/archive | 分页查询、增删改、导入导出、重复校验 |
| 产品 | /api/product | 产品列表、增删改 |
| 项目 | /api/project | 项目列表、增删改 |
| 分类 | /api/category | 分类列表、增删改 |
| 用户 | /api/user | 用户分页、增删改、密码管理 |
| 日志 | /api/log | 日志分页查询、导出 |
| 备份 | /api/backup | 手动备份、记录列表、下载 |
| 文件 | /api/file | 上传、下载、列表、删除 |

## 配置说明

### 后端配置 (application.yml)

```yaml
server:
  port: 8080                    # 后端端口

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/archive_db  # 数据库地址
    username: root              # 数据库用户名
    password: root              # 数据库密码

jwt:
  secret: <your-secret-key>     # JWT密钥
  expiration: 86400000          # Token有效期（24小时）

file:
  upload-dir: ./uploads         # 文件上传目录

backup:
  dir: ./backups                # 备份文件目录
```

### 前端配置 (vite.config.js)

```javascript
server: {
  port: 5173,                   // 前端端口
  proxy: {
    '/api': {
      target: 'http://localhost:8080',  // 后端地址
      changeOrigin: true
    }
  }
}
```

## 数据库表结构

共9张表，详见 `db-design-archive-system/schema.sql`：

| 表名 | 说明 |
|------|------|
| sys_role | 角色表（管理员/市场/查看） |
| sys_user | 系统用户表 |
| product_category | 产品分类表 |
| product | 产品主表（型号唯一约束） |
| project | 项目主表 |
| archive | 产品项目档案表（核心表，联合唯一约束） |
| attachment | 附件表 |
| operation_log | 操作日志表 |
| backup_record | 备份记录表 |
