<<<<<<< HEAD
# AI Mall

基于 Spring Boot、MyBatis-Plus、Redis、RocketMQ、Vue 3、LangChain4j 和 DeepSeek 的电商交易平台。

## 当前进度

- 已完成项目约束、后端 Maven 配置、前端 Vite 配置、数据库表结构和种子数据。
- 后端业务接口按用户、商品、购物车、订单、支付、售后、AI 分阶段实现。
- RocketMQ 和 DeepSeek 默认关闭，便于先启动基础服务；生产环境通过环境变量开启。

## 启动依赖

1. 创建 MySQL 数据库并执行 `sql/schema.sql`、`sql/seed.sql`。
2. 启动 Redis。
3. 后端执行 `mvn spring-boot:run`。
4. 前端进入 `frontend` 后执行 `npm install` 和 `npm run dev`。

默认后端地址为 `http://localhost:8084`，Swagger 地址为 `http://localhost:8084/swagger-ui.html`。

演示账号密码均为 `123456`，正式环境必须替换种子密码和 JWT Secret。

=======
# demo
>>>>>>> 4f4380465a6fff9c3c6e21b6878959c78125363d
