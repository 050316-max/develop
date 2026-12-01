# 05 GitHub 上传与部署

本文分两段：**先把项目放进 GitHub 仓库**，再**从仓库部署到能访问的 Tomcat**。

---

## 1. 上传前：哪些文件进仓库

| 进仓库 | 说明 |
|---|---|
| `src/` | Java 源码 + JSP + 静态资源 + `db/schema-h2.sql` |
| `docs/` | 需求、数据库、接口、部署文档 |
| `sql/` | MySQL 建表脚本 + 说明 |
| `tools/` | 冒烟测试、环境探测、启动脚本 |
| `lib/h2-2.2.224.jar` | **内嵌数据库驱动**，随仓库携带，保证 clone 下来离线可编译 |
| `README.md`、`pom.xml`、`.gitignore`、`.gitattributes` | 说明与配置 |
| `build.ps1`、`run.ps1`、`start-bg.ps1`、`stop.ps1` | 构建与运行脚本 |
| `启动系统.cmd`、`后台启动.cmd`、`停止系统.cmd`、`启动主Tomcat.cmd`、`停止主Tomcat.cmd` | 双击入口 |

| **不要**进仓库 | 原因 |
|---|---|
| `build/`、`dist/` | 构建产物，可重新生成 |
| `runtime/` | 本机 Tomcat 实例（含 `conf`、`logs`、数据库文件） |
| `labkb-data/`、`*.mv.db` | 运行时数据库，含本机数据 |
| `*.war` | 发布包，建议挂到 GitHub Release 而不是提交 |
| `*.log` | 日志 |

这些规则已经写进 [`.gitignore`](.gitignore)，不用手动排除。

> 仓库大小估算：源码 + 文档约 0.5 MB，加上 H2 驱动约 **3 MB**，远低于 GitHub 限制。

---

## 2. 仓库结构

```
score/
├─ src/main/java/com/campus/lab/    # 55 个 Java 文件：common / config / dao / service / qa / web / filter / job
├─ src/main/resources/db/schema-h2.sql   # 运行时自动执行的建表脚本
├─ src/main/webapp/                 # JSP、CSS、JS、web.xml、TLD、META-INF/context.xml
├─ docs/                            # 01 需求 · 02 数据库 · 03 接口 · 04 部署演示 · 05 本文
├─ sql/schema-mysql.sql             # 可选：MySQL 建表
├─ lib/h2-2.2.224.jar               # 内嵌数据库驱动
├─ tools/
│  ├─ smoke-test.ps1                # 34 项 HTTP 冒烟测试
│  ├─ env.ps1                       # 自动探测 JDK / Tomcat
│  ├─ run-main-tomcat.ps1           # 部署到本机 Tomcat 并前台运行
│  └─ start-main-tomcat.ps1 / stop-main-tomcat.ps1
├─ build.ps1                        # javac + jar 打包（无需 Maven）
├─ run.ps1 / start-bg.ps1 / stop.ps1
├─ *.cmd                            # 双击入口
├─ pom.xml                          # 可选：Maven / IDEA 用户
└─ README.md
```

---

## 3. 方式 A：网页上传（对应你现在打开仓库页面的场景）

> 适合：不想装 Git、改动不多、一次性上传。

1. 把 `dist/labkb-repo.zip` **解压**到任意目录，得到 `labkb-repo/`。
2. 回到 Edge 里的仓库页面，点右上 **Add file → Upload files**。
3. 打开解压出来的 `labkb-repo` 文件夹，**全选里面的内容**（`src`、`docs`、`lib`、`README.md` …），
   拖到网页的拖拽区域。
   - 一定要拖**文件夹里面的内容**，而不是把 `labkb-repo` 这个外层文件夹拖进去，
     否则仓库里会多一层 `labkb-repo/...`。
   - `src` 这种多级目录拖拽会保留相对路径，浏览器支持。
4. 下方 `Commit changes`：
   - 提交信息填 `feat: 校园实验设备借用平台（知识库 + 智能问答）`
   - 选 **Commit directly to the `main` branch**
5. 点 **Commit changes**，等进度条走完（约 3 MB，一般十几秒）。

**网页上传的限制与对策**

| 限制 | 本项目情况 |
|---|---|
| 单文件 ≤ 25 MB | 最大是 `lib/h2-2.2.224.jar`（2.5 MB），没问题 |
| 一次拖拽文件数过多会卡 | 若卡住，分两次：先传 `src`，再传其余 |
| 不能上传空文件夹 | 本项目没有空目录 |
| 中文文件名 | 正常显示，无需改名 |

---

## 4. 方式 B：Git 命令行（推荐长期维护）

### 4.1 安装并配置

```powershell
# 1) 安装 Git for Windows：https://git-scm.com/download/win
git --version

# 2) 配置身份（提交记录里显示的名字/邮箱）
git config --global user.name  "你的名字"
git config --global user.email "你的邮箱"
```

### 4.2 初始化并推送

```powershell
cd E:\untitled
git init
git add .
git commit -m "feat: 校园实验设备借用平台（知识库 + 智能问答）"
git branch -M main
git remote add origin https://github.com/<你的账号>/score.git
git push -u origin main
```

> 如果仓库里已经有 README（GitHub 创建仓库时勾了），先 `git pull --rebase origin main` 再 push，避免 `non-fast-forward`。

### 4.3 认证：用 Personal Access Token，不用密码

GitHub 早已关闭密码推送：

```
remote: Support for password authentication was removed on August 13, 2021.
```

做法：GitHub → 右上头像 → **Settings → Developer settings → Personal access tokens → Tokens (classic)**
→ Generate new token → 勾选 `repo` → 生成后**复制保存**（只显示一次）。
push 时用户名填账号，**密码处粘贴这个 token**。

用 Windows 凭据管理器保存后，后续就不用再输。

---

## 5. 方式 C：GitHub Desktop

1. 安装 GitHub Desktop → 登录账号；
2. `File → Add local repository`，选 `E:\untitled`（若提示不是仓库，选 `create a repository`）；
3. 左下角填提交信息 → **Commit to main** → **Publish repository**
   （注意取消勾选 "Keep this code private" 才会公开）。

---

## 6. 部署过程：从仓库到能访问

### 6.1 环境要求

| 项 | 要求 | 说明 |
|---|---|---|
| 操作系统 | Windows 10/11 | 脚本是 PowerShell + cmd |
| JDK | **17 及以上** | Tomcat 11 的要求；`JAVA_HOME` 或 `-Jdk` 指定 |
| Tomcat | **10.1 / 11.x** | 必须是 `jakarta.*` 命名空间，Tomcat 9 不能跑 |
| 数据库 | 不需要安装 | 内置 H2，首次启动自动建库 |
| Maven | 不需要 | `build.ps1` 用 JDK 自带的 `javac`/`jar` |
| 网络 | 首次 clone 需要 | 之后完全离线可运行 |

### 6.2 第一步：拿到代码

```powershell
git clone https://github.com/<你的账号>/score.git
cd score
```

（网页上传方式则直接 `Download ZIP` 解压即可。）

### 6.3 第二步：编译打包

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Clean
```

脚本会：校验 JDK/Tomcat（自动探测，可用 `-Jdk` / `-Tomcat` 覆盖）→ 找 `lib/h2-*.jar` →
`javac --release 17` 编译 55 个源文件 → 组装 `build/webapp` → 输出 `dist/labkb.war`（约 2.56 MB）。

### 6.4 第三步：启动（三选一）

| 方式 | 命令 / 操作 | 特点 |
|---|---|---|
| **独立实例**（推荐） | 双击 `启动系统.cmd`，或 `.\run.ps1` | 用项目内 `runtime/tomcat-base`，不动你现有 Tomcat；关窗口即停 |
| 后台运行 | 双击 `后台启动.cmd`，或 `.\start-bg.ps1` | 脱离窗口，日志在 `runtime/tomcat-base/logs/console.log` |
| **部署到本机 Tomcat** | 双击 `启动主Tomcat.cmd`，或 `.\build.ps1 -Deploy` 后启动 Tomcat | WAR 进 `webapps`，数据落在 `<Tomcat>/labkb-data` |

首次启动会自动建表并灌演示数据（6 类 20 台设备、8 篇知识库文章、9 条借用单含逾期样例）。

### 6.5 第四步：验证

| 检查 | 期望 |
|---|---|
| <http://localhost:8080/labkb/api/health> | `{"code":0,...,"db":"up",...}` |
| <http://localhost:8080/labkb/> | 跳到登录页 |
| 登录 `admin` / `123456` | 进入工作台，侧边栏中文正常 |
| 自动化验收 | `powershell -File .\tools\smoke-test.ps1` → **34 项全 PASS** |

### 6.6 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | `admin` | `123456` |
| 教师 | `teacher1` | `123456` |
| 学生 | `student1` / `student2` / `student3` | `123456` |

### 6.7 部署到已有 Tomcat（手动，等价于方式四）

```powershell
$tc = 'D:\apache-tomcat-11.0.22\apache-tomcat-11.0.22'
Remove-Item "$tc\webapps\labkb" -Recurse -Force -ErrorAction SilentlyContinue
Copy-Item .\dist\labkb.war "$tc\webapps\"
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
& "$tc\bin\startup.bat"
```

访问路径 = WAR 文件名：`labkb.war` → `/labkb`。数据目录是 `<Tomcat 根目录>\labkb-data`。

> **注意**：同一个 Tomcat 里**不要**同时部署 `labkb` 和 `labkb_war`（IDEA 的 artifact 常见命名）——
> 两个应用会抢同一个 H2 数据文件，报 `OverlappingFileLockException`，表现为启动失败或反复重置数据。

### 6.8 Linux 服务器（可选）

```bash
# 安装 JDK 17 + Tomcat 10.1/11
sudo apt install openjdk-17-jdk
# 解压 Tomcat 到 /opt/tomcat，复制 WAR
cp dist/labkb.war /opt/tomcat/webapps/
/opt/tomcat/bin/startup.sh
```

此时请把 `-Dfile.encoding=UTF-8` 加到 `CATALINA_OPTS`，并确保 `webapps`、`labkb-data` 目录对运行用户可写。

---

## 7. 排错

| 现象 | 原因 | 处理 |
|---|---|---|
| `找不到 h2-*.jar` | `lib/` 没上传（网页上传漏了） | 补传 `lib/h2-2.2.224.jar`，或设 `LAB_H2_JAR` |
| `找不到 Tomcat / JDK` | 脚本自动探测不到 | `-Tomcat <路径>` / `-Jdk <路径>` 显式指定，或设 `JAVA_HOME`、`CATALINA_HOME` |
| `Port 8080 already in use` | 已有实例在跑 | 先 `停止系统.cmd` / `停止主Tomcat.cmd`，或改端口 |
| 页面 404 但 Tomcat 正常 | 应用没部署成功 | 看 `logs\localhost.*.log` |
| `部署工作时出错`（IDEA） | artifact 缺 `WEB-INF/classes/db/schema-h2.sql` | 见 [docs/04](04-部署与演示.md)，或直接部署 `build/webapp` |
| `The database is read only` | 上次进程被强杀 | 下次启动会自动备份重建（`*.bad-时间戳`） |
| 中文乱码 | 未用 UTF-8 启动 | 用 `run.ps1`（已设 `-Dfile.encoding=UTF-8`） |

---

## 8. 可选：把 WAR 挂到 Release

GitHub 仓库不适合存二进制产物，推荐：

1. 仓库页右侧 **Releases → Create a new release**
2. Tag 填 `v1.0.0`，标题写 `校园实验设备借用平台 v1.0.0`
3. 附件上传 `dist/labkb.war` 和 `dist/labkb-repo.zip`
4. 正文里贴一段「[快速开始](../README.md#3-快速开始)」的说明

这样别人下载 WAR 直接丢进 `webapps` 就能用，不用自己编译。
