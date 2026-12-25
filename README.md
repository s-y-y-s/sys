# 校园寻物系统代码说明

本说明对应当前项目源码，介绍真实失物信息的发布、查询、匹配和一对一站内聊天。帖子、账号和消息由 Spring Boot 后端通过 MyBatis 读写 MySQL；前端不内置示例帖子。项目以课程要求的 Spring Boot、Spring MVC、MyBatis 和 MySQL 为主，界面由 Spring Boot 静态资源托管。

## 一、基本信息与开发模式申报

| 项目       | 内容                                 |
| -------- | ---------------------------------- |
| 姓名       | **石玉顺**                            |
| 学号       | **241411040089**                   |
| 作品名称     | 校园寻物系统                             |
| 开发模式申报   | **轨道 B：AI 辅助开发**                   |
| Git 仓库地址 | https://github.com/s-y-y-s/sys.git |

开发模式按实际开发过程申报。此项目在 AI 辅助下编写和整理，提交前请由作者核对实现并熟悉核心代码。

## 二、系统概述与创意亮点

系统面向校园内遗失物品与拾获物品的发布和认领。用户创建账号后可发布遗失/拾获信息，按类型、类别和关键词浏览；选择帖子可查看相似线索、发布者名称和其填写的联系方式，也可发起只属于发起者与发布者的站内会话。发布者在“我的消息”里收到并回复消息。帖子处理状态、会话与消息均保存到数据库。

核心流程如下：

```mermaid
flowchart LR
  A[创建账号或登录] --> B[发布遗失或拾获信息]
  B --> C[数据库持久保存]
  C --> D[浏览与筛选真实帖子]
  D --> E[查看类别 颜色 地点 日期匹配线索]
  E --> F[按需查看联系方式]
  E --> G[建立帖子关联的一对一会话]
  G --> H[双方收发并保存消息]
  H --> I[确认归还并更新状态]
```

匹配采用可解释的规则评分：类别相同 40 分、颜色相同 25 分、地点文字有重合 20 分；日期相同 15 分、相差一天 11 分、相差两至三天 6 分。总分至少 40 分的候选按分数排序，并列出命中理由。该分数只用于缩小查找范围，不判断物品所有权。

联系方式从独立的登录后接口按需读取，不出现在公开帖子列表响应中。会话与帖子、发起账号和发布者绑定，只有会话参与者可读取或发送消息。登录令牌是随机值，数据库保存其 SHA-256 哈希和有效期；密码使用 BCrypt 哈希保存。

## 三、技术架构与目录结构

| 层次     | 技术                               | 职责                             |
| ------ | -------------------------------- | ------------------------------ |
| 前端     | HTML、CSS、原生 JavaScript、Fetch API | 登录/注册、信息广场、发布表单、匹配详情、私聊界面和状态刷新 |
| Web 接口 | Spring Boot 3.3.5、Spring MVC     | JSON REST 接口、请求校验和异常响应         |
| 业务层    | Java 17、Bean Validation、BCrypt   | 用户认证、令牌校验、帖子操作、匹配评分、会话与消息权限    |
| 数据访问   | MyBatis 3.0.3                    | Mapper 接口及 XML SQL 映射          |
| 数据库    | MySQL（本机验证服务版本 9.7.0）            | 持久化账号、帖子、登录会话、聊天会话和消息          |
| 构建     | Maven 3.9.9                      | 依赖解析、编译和运行                     |

本项目的前端直接由 Spring Boot 提供，**不需要 Node.js**。本机 Node.js 24.16.0 仅用于 JavaScript 语法检查；不参与应用启动。

```text
src/main/java/edu/campus/findit/
  FindItApplication.java          Spring Boot 入口与 Mapper 扫描
  controller/
    AuthController.java           注册、登录、注销
    FindPostController.java       帖子、联系方式和匹配接口
    ChatController.java           会话和消息接口
    ApiExceptionHandler.java      统一 API 异常响应
  service/
    AuthService.java              BCrypt 校验、令牌创建和校验
    FindPostService.java          帖子业务与相似度计算
    ChatService.java              会话权限、建会话、读写消息
  mapper/                         MyBatis Mapper 接口
  entity/                         用户、帖子、会话和消息实体
src/main/resources/
  application.yml                 默认 MySQL 连接设置
  application-local-h2.yml        本地文件型 H2 备用配置
  schema.sql                      H2 表结构
  mapper/                         MyBatis XML SQL
  static/                         index.html、app.css、app.js
sql/campus_findit.sql             MySQL 建库和建表脚本
docs/screenshots/                 系统真实运行截图
```

依赖重点包括 `spring-boot-starter-web`、`mybatis-spring-boot-starter`、`mysql-connector-j`、`spring-boot-starter-validation` 和 `spring-security-crypto`（只用于 BCrypt 编码，不启用默认 Web Security 登录页）。

## 四、核心代码与设计说明

### 请求与数据流

```mermaid
sequenceDiagram
  actor U as 用户浏览器
  participant C as Controller
  participant S as Service
  participant M as MyBatis Mapper
  participant DB as MySQL
  U->>C: 携带 Bearer 登录令牌请求
  C->>S: 校验登录用户和请求参数
  S->>M: 调用帖子/会话业务查询
  M->>DB: 执行 XML 映射 SQL
  DB-->>M: 返回真实记录
  M-->>S: 返回 Entity/列表
  S-->>C: 计算匹配或权限结果
  C-->>U: JSON 响应
```

### 关键表

| 表                   | 主要字段                                                                                        | 用途与约束                                      |
| ------------------- | ------------------------------------------------------------------------------------------- | ------------------------------------------ |
| `app_user`          | `id`、`username`、`password`、`display_name`                                                   | 账号唯一；密码保存 BCrypt 哈希                        |
| `find_post`         | `user_id`、`post_type`、`title`、`category`、`color`、`location`、`event_date`、`contact`、`status` | 遗失/拾获信息；外键关联发布者；列表 SQL 不选取联系方式             |
| `app_session`       | `token_hash`、`user_id`、`expires_at`                                                         | 服务端会话；令牌哈希为主键并关联账号                         |
| `chat_conversation` | `post_id`、`visitor_user_id`、`owner_user_id`、`post_title`                                    | 帖子关联的一对一会话；`(post_id, visitor_user_id)` 唯一 |
| `chat_message`      | `conversation_id`、`sender_user_id`、`content`、`is_read`                                      | 持久化消息及已读状态；外键级联删除会话消息                      |

### Controller、Service 与 Mapper 职责

- `AuthController` 接收注册/登录输入并返回账号基本信息和令牌；`AuthService` 对密码做 BCrypt 编码或校验，令牌随机生成，数据库只存令牌摘要。
- `FindPostController` 校验令牌后调用 `FindPostService`。创建、更新状态和删除时使用令牌解析出的用户 ID；浏览列表不接受客户端伪造的用户 ID。联系方式由单独接口返回。
- `FindPostService` 查询反向类型开放帖子，按类别、颜色、地点和日期评分，并返回分数与命中理由。
- `ChatController` 调用 `AuthService` 取得当前账号。`ChatService` 确认当前账号属于目标会话后再查询或写入消息；无关账号不能访问。
- `FindPostMapper`、`UserMapper`、`SessionMapper` 和 `ChatMapper` 负责数据访问；对应 SQL 位于 `src/main/resources/mapper/*.xml`。

### 前端页面和状态

`index.html` 定义登录/注册、信息广场、帖子发布表单、匹配/联系人详情和聊天窗口。`app.js` 维护当前账号令牌、帖子筛选条件、选中帖子、会话 ID 与消息游标；请求统一走 `api()` 并附带 Bearer 令牌。聊天窗口每 2.5 秒查询当前会话的新消息，消息正文使用文本节点写入，避免把消息当 HTML 执行。未读数量每 12 秒刷新。`app.css` 负责桌面与窄屏布局。

## 五、环境配置与运行指南

### 本机版本

- JDK：IntelliJ 当前运行配置使用 OpenJDK 26.0.1；项目编译目标为 Java 17。已用 Java 17.0.21 执行 Maven 构建。
- Maven：Maven 3.9.9（本机验证所用）；建议 Maven 3.9 或更高。
- MySQL：本机服务返回 9.7.0；Connector/J 由 Spring Boot 依赖管理解析。
- Node.js：24.16.0；仅作 JavaScript 检查，运行前端不需要 Node。

### 建库和配置

首次安装时，在 MySQL Workbench 打开并执行 `sql/campus_findit.sql`；也可在命令提示符（`cmd.exe`）中从项目根目录运行：

```powershell
mysql -u root -p < sql\campus_findit.sql
```

脚本创建 `campus_findit_live` 及空表，不删除现有记录，也不插入示例账号或帖子。`sql/optional_test_data.sql` 是独立的本地测试数据脚本，只有明确手动执行后才会写入两名测试账号和四条测试帖子；不要在真实校园数据中执行它。默认连接在 `src/main/resources/application.yml`；请设置 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 环境变量。仓库中的 `.env.example` 仅为占位模板，不含数据库密码。

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/campus_findit_live?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '填写本机MySQL密码'
```

之前创建的账号保存在 `campus_findit_live` 数据库。忘记密码时需重置后再登录；请勿在代码说明、截图或 Git 仓库中记录密码。首次成功登录后，请及时将临时凭据改成各自独立的密码。

### 启动和验证

从 IntelliJ 打开 `E:\结课作业集\智能开发\失物招领` 项目，确认 Maven 项目已刷新，再运行 `edu.campus.findit.FindItApplication`。也可在项目根目录运行：

```powershell
mvn clean test
mvn spring-boot:run
```

应用页面地址为 `http://localhost:8080`。本机 8080 若被 IDE 运行进程占用，请先在 IntelliJ 停止原运行实例再启动。成功启动日志应包含 Tomcat 端口和 Hikari 数据源连接成功信息。检查数据库可执行：

```sql
USE campus_findit_live;
SELECT username, display_name FROM app_user;
SELECT COUNT(*) FROM find_post;
SELECT COUNT(*) FROM chat_conversation;
SELECT COUNT(*) FROM chat_message;
```

如果需要测试数据，可在本地测试库 `campus_findit_live` 上先导入建表脚本，再按需执行 `sql/optional_test_data.sql`。测试账号为 `local_lost_test`、`local_found_test`，密码均为 `CampusFindit-Test-Only-2026!`。该脚本只用于本地课程测试，切勿导入含有真实用户数据的库。

如没有 MySQL，可使用 `mvn spring-boot:run -Dspring-boot.run.profiles=local-h2`。这是文件型 H2 备用模式，数据保存在项目的 `data/campus_findit` 文件中，不预置账号和帖子。

## 六、功能截图

本地提交版包含五张由作者提供的界面截图，依次记录登录、信息广场、发布信息、我发布的和我的消息。截图可能包含账号、帖子地点或聊天内容，因此图片与完整截图说明仅保存在本地 `docs/screenshots/` 和 `docs/local-submission-readme-with-screenshots.md`，不会加入公开仓库。

### 图一 登录页面

用户可登录已有账号，也可创建新账号。注册信息由后端保存到数据库；登录表单中的密码以圆点显示。

### 图二 信息广场

页面支持按关键词、类别、校区、楼宇/区域和日期筛选帖子。选择帖子后，可查看匹配线索、发布者联系入口和单独聊天入口。匹配结果用于辅助查找，不能代替实物核对。

### 图三 发布信息

用户选择遗失或拾获类型并填写物品、地点、日期和细节，可选上传物品照片，并填写联系方法。提交后由后端保存帖子，联系方式受登录权限控制。

### 图四 我发布的

页面按当前账号列出个人帖子和处理状态，发布者可更新处理结果或删除自己的信息。

### 图五 我的消息

页面展示与具体帖子关联的一对一会话。会话双方可以读取和发送消息，消息与已读状态保存在数据库。

完整配图和逐图说明保存在本地 `docs/local-submission-readme-with-screenshots.md`；该文件及截图按当前要求不加入公开仓库。

## 当前验证记录

- `mvn clean test` 编译成功（项目当前无单元测试源文件）。
- 已通过接口验证两个账号用重置后的共同临时密码可以登录。
- 已验证未登录帖子接口返回 401；联系方式不随公开帖子列表返回，登录后通过独立接口读取。
- 已在独立临时数据库验证发布者与访客建会话、发送/读取消息和未读统计；该验证没有向当前 MySQL 正式库插入聊天测试数据。
