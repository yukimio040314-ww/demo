# AI 电商交易平台项目约束

## 项目定位

前后端分离的电商交易平台，覆盖用户、商品、购物车、订单、支付、售后和 AI 购物助手。

## 技术栈

- 后端：Java 17、Spring Boot 3.3、MyBatis-Plus、MySQL 8、Redis、RocketMQ
- 前端：Vue 3、Vite、TypeScript、Pinia、Vue Router、Element Plus、Axios
- AI：LangChain4j、DeepSeek OpenAI 兼容接口

## 工程规范

- 后端包名使用 `com.example.mall`，采用 Controller、Service、Mapper、DTO、VO、Config 分层。
- 所有 API 使用 `Result<T>` 统一返回，参数使用 Jakarta Validation，异常由全局处理器统一转换。
- JWT 仅用于身份认证；角色为 `BUYER`、`SELLER`、`ADMIN`，资源操作必须校验资源归属。
- 密码使用 BCrypt；密钥、数据库密码和 DeepSeek API Key 只能通过环境变量或外部配置注入。
- 商品检索使用 MyBatis-Plus 分页和动态条件，明确选择字段并维护索引。
- 缓存采用 Cache-Aside；商品详情支持缓存预热、空值缓存和互斥锁重建。
- 库存扣减必须带库存下限和乐观锁版本条件，消息消费必须幂等。
- RocketMQ 不可用时提供本地开发降级开关，但生产配置不得静默丢消息。
- 每完成一个阶段都要更新 README，说明改动、验证命令和已知限制。
- 不修改与当前任务无关的文件，不提交密钥，不执行破坏性 Git 操作。

## 本地默认配置

- MySQL：`localhost:3306/mall`
- Redis：`localhost:6379`
- RocketMQ NameServer：`localhost:9876`
- 后端端口：`8084`
- 前端端口：`5173`

## 实施顺序

基础工程与数据库 → 用户认证与权限 → 商品检索 → 交易闭环 → 缓存与并发 → AI 助手 → 前端联调 → 测试与部署文档。

