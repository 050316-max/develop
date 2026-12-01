# 校园实验设备借用平台

> 企业知识库 + 智能问答后台，落地场景为 **高校实验设备借用管理**：设备台账、借用申请、审批发料、归还入库、逾期提醒与罚金、知识库检索、智能问答、数据看板。

一个可直接运行的 Java EE（Jakarta EE）课程/课程设计级系统：**Servlet 6.1 + JSP + JDBC + H2**，零第三方框架、零联网依赖，`javac` 直接编译成 WAR 部署到 Tomcat 11。

---

## 1. 功能一览

| 模块 | 能力 |
|---|---|
| 账号与权限 | 学生 / 教师 / 管理员三角色；注册、登录、改密、启用停用；PBKDF2 口令散列 |
| 设备台账 | 分类管理、设备 CRUD、库存总量与可借数量、维修/报废状态、关键词与分类检索 |
| 借用流程 | 申请 → 审批 → 领取 → 归还；取消、驳回（含原因）；数量与期限校验 |
| 库存一致性 | 审批扣库存与状态变更同事务，带 `available_qty >= ?` 条件防超借；归还回补 |
| 逾期管理 | 定时巡检标记逾期、计算天数与罚金、24 小时到期提醒、12 小时去重防刷屏 |
| 消息通知 | 站内通知、未读角标、按类型筛选、全部已读 |
| 知识库 | 文章 CRUD、分类、标签、草稿/发布、阅读量、相关推荐、关键词检索 |
| 智能问答 | 中文二元分词 + TF-IDF 检索 + 句子抽取，答必带出处；可选接入大模型做 RAG |
| 数据看板 | 设备/借用/逾期/知识库指标、6 个月趋势、分类分布、状态分布、热门设备 |
| 个人中心 | 资料维护、修改密码 |

## 2. 技术栈

| 层 | 选型 | 说明 |
|---|---|---|
| 运行时 | JDK 17+（实测 JDK 25） | 编译目标 `--release 17` |
| 容器 | Apache Tomcat 11.0.x | Servlet 6.1 / JSP 3.1 / `jakarta.*` 命名空间 |
| 视图 | JSP + EL + 自定义标签 | 不依赖 JSTL，循环/条件/分页由自研标签实现 |
| 持久层 | JDBC + 手写连接池 | 全部 `PreparedStatement`，无 ORM |
| 数据库 | H2 2.2.224（内嵌文件库） | 开箱即用；可切换 MySQL 8 |
| 构建 | `build.ps1`（javac + jar） | 不依赖 Maven / 联网 |
| 前端 | 手写 CSS + 原生 JS | 无 CDN、无框架，离线可用 |

## 3. 快速开始

### 最省事：双击

| 文件 | 作用 |
|---|---|
| **`启动系统.cmd`** | 用项目自带的独立实例启动（窗口里能看到日志，**关窗口即停止**） |
| **`后台启动.cmd`** | 独立实例，启动后脱离窗口，可关闭该窗口，服务继续跑 |
| **`停止系统.cmd`** | 优雅停止独立实例（先让 Tomcat 正常关闭，避免数据库只读） |
| **`启动主Tomcat.cmd`** | 方式四：部署到本机 Tomcat（`E:\apache-tomcat-11.0.22-...`）并**在当前窗口前台运行** |
| **`停止主Tomcat.cmd`** | 停止本机 Tomcat（后台启动的那份用这个关） |

打不开就右键「以管理员身份运行」，或见下面的命令行方式。

### 命令行

```powershell
# 1) 编译打包（产出 dist\labkb.war）
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Clean

# 2) 启动（独立 Tomcat 实例，数据落在 .\runtime\tomcat-base）
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1        # 前台，Ctrl+C 停止
powershell -NoProfile -ExecutionPolicy Bypass -File .\start-bg.ps1   # 后台，关窗口不影响
```

浏览器打开 <http://localhost:8080/labkb/>，用演示账号登录：

| 角色 | 账号 | 密码 | 能做什么 |
|---|---|---|---|
| 管理员 | `admin` | `123456` | 全部功能 |
| 教师 | `teacher1` | `123456` | 审批、设备与知识库维护、统计 |
| 学生 | `student1` | `123456` | 借设备、归还、知识库、问答 |

> 首次启动会自动建表并写入演示数据（6 类 20 台设备、8 篇知识库文章、9 条借用单含逾期样例）。
> 想部署到你现有的 Tomcat：`.\build.ps1 -Deploy`，或 `.\run.ps1 -UseMainTomcat`。

停止：用 `停止系统.cmd` 或 `Ctrl + C`（**不要直接结束 java 进程**）。即使被强杀也不用担心：下次启动会自动检测到数据库只读，把旧文件备份成 `labkb.mv.db.bad-时间戳` 并重建演示库，无需手工删目录。

## 4. 目录结构

```
.
├─ build.ps1                  # 编译 + 打包 WAR（无需 Maven）
├─ run.ps1                    # 启动 Tomcat（默认独立实例）
├─ pom.xml                    # 可选：IDEA/Maven 用户
├─ lib/h2-2.2.224.jar         # 内嵌数据库驱动（随仓库携带，clone 后可离线编译）
├─ dist/labkb.war             # 构建产物
├─ sql/
│  ├─ schema-mysql.sql        # MySQL 建表脚本
│  └─ README.md               # 说明：H2 脚本已移到 resources
├─ tools/
│  ├─ smoke-test.ps1          # 34 项 HTTP 冒烟测试
│  ├─ env.ps1                 # 自动探测 JDK / Tomcat 位置
│  └─ run-main-tomcat.ps1     # 部署到本机 Tomcat 并前台运行
├─ docs/                      # 需求、数据库、接口、部署、GitHub 上传文档
├─ runtime/tomcat-base/       # 独立实例：conf / logs / webapps / labkb-data
└─ src/main/
   ├─ java/com/campus/lab/
   │  ├─ common/              # Json、Row、Page、Hash、Dates、Web、EL 函数
   │  ├─ config/              # Db 连接池、Cfg 参数、SeedData 演示数据
   │  ├─ dao/                 # 7 张表的 SQL
   │  ├─ service/             # 业务规则（借用、逾期、知识库、问答、统计）
   │  ├─ qa/                  # 分词、倒排索引、答案抽取、大模型客户端
   │  ├─ web/                 # 13 个 Servlet + 过滤器 + 启动监听 + 自定义标签
   │  ├─ job/                 # 定时逾期巡检
   │  └─ filter/              # 编码、鉴权
   ├─ resources/db/           # schema-h2.sql（运行时从 classpath 读取）
   └─ webapp/
      ├─ WEB-INF/views/       # 21 个 JSP 页面
      ├─ WEB-INF/tlds/lab.tld # EL 函数 + 自定义标签声明
      ├─ META-INF/context.xml # SameSite Cookie / 可选 JNDI 数据源
      └─ static/              # app.css / app.js
```

## 5. 核心业务规则

- **借期**：单次最长 14 天；可续借 1 次（+7 天，总额 21 天）。
- **并发上限**：每名学生同时进行中的借用 ≤ 3 笔。
- **罚金**：`逾期天数 × 数量 × 1.00 元`，按自然日向上取整。
- **提醒**：到期前 24 小时发「即将到期」；逾期后每 12 小时提醒一次（去重）。
- **逾期升级**：逾期 > 7 天暂停借用权限；> 30 天移交学院（规则写在知识库，作为演示文本）。
- **库存**：可借数量 = 库存总量 − 已审批未归还数量；审批在事务内扣减，归还时回补。

以上参数可在 `web.xml` 的 `context-param` 或启动参数里覆盖：
`lab.fine.perDay`、`lab.borrow.maxActive`、`lab.borrow.maxDays`、`lab.scan.minutes`。

## 6. 智能问答怎么做的

1. **分词**：汉字二元切分 + 英文/数字整词，去停用词（无第三方分词库）。
2. **索引**：文章标题 ×3、标签 ×2.5、摘要 ×1.6、正文 ×1 加权，建内存倒排表；文章改动后懒重建。
3. **检索**：TF-IDF 打分 + 标题命中加权 + 查询覆盖率修正，取 Top5。
4. **作答**：从最佳文章里挑 2~3 句最相关的原文，带出处返回；句子打分对"带数字/时间/金额"的规则句加权，对"一、xxx"式小标题降权。
5. **可选大模型**：配置 `lab.llm.url` + `lab.llm.key` 后，先检索再把资料交给模型归纳（简化 RAG）；调用失败自动回落本地抽取，保证可用性。

## 7. 验证情况

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\smoke-test.ps1
```

覆盖：登录/鉴权/越权拦截、页面渲染、借用申请→审批→领取→归还、库存回补、知识库与问答、设备与文章新增、统计接口、通知、404、注销，共 **33 项**，当前全部通过。

## 8. 文档

- [需求说明](docs/01-需求说明.md)
- [数据库设计](docs/02-数据库设计.md)
- [接口与类设计](docs/03-接口与类设计.md)
- [部署与演示（含答辩要点）](docs/04-部署与演示.md)
- [GitHub 上传与部署](docs/05-GitHub上传与部署.md)

## 9. 常见问题

| 现象 | 处理 |
|---|---|
| 启动报 `Port 8080 already in use` | 已有 Tomcat 在跑。改 `runtime/tomcat-base/conf/server.xml` 的 Connector 端口，或先停掉旧实例 |
| 数据库报 `The database is read only` | 上次进程被强杀导致 H2 未正常关闭 | 启动时会自动备份旧库并重建；也可手工删掉 `runtime/tomcat-base/labkb-data` 后重启 |
| 移动/改名了 Tomcat 或 JDK，启动脚本报"找不到" | 脚本会按 `环境变量 → 常见路径 → 各盘扫描` 自动探测（见 `tools/env.ps1`） | 通常重新双击即可；特殊情况用 `-Tomcat D:\xxx\apache-tomcat-11.0.22` 显式指定 |
| 页面中文乱码 | 确认用 `run.ps1` 启动（已设 `-Dfile.encoding=UTF-8`）；不要用系统默认的旧 JRE 跑 Tomcat |
| `无法加载主类` / 启动脚本报 JDK 版本 | PATH 上的 `java` 可能是 JRE 8，`run.ps1` 已强制使用 `JAVA_HOME`，请确认其指向 JDK 17+ |
