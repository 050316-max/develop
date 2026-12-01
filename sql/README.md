# sql 目录说明

| 文件 | 用途 |
|---|---|
| `schema-mysql.sql` | 想改用 MySQL 时手工执行（应用不会自动跑它） |
| ~~`schema-h2.sql`~~ | **已移到** `src/main/resources/db/schema-h2.sql` |

## 为什么 H2 脚本要放在 `src/main/resources` 下

内置 H2 模式启动时，`AppListener` 会从 **classpath** 读 `db/schema-h2.sql` 自动建表。

如果它放在项目根的 `sql/` 目录里，只有 `build.ps1` 知道把它复制进 `WEB-INF/classes`；
而 **IDEA / Maven 打包只会把 `src/main/resources` 的内容放进 classpath**，
于是用 IDEA 的 `labkb:war exploded` 部署时，artifact 里没有这个文件，启动就会报：

```
com.campus.lab.common.DbException: 找不到资源文件：db/schema-h2.sql
→ 工件 labkb:war exploded: 部署工作时出错
```

放到 `src/main/resources/db/` 后，`build.ps1`、Maven、IDEA 三种方式都会自动带上它。

> 另有一层兜底：如果 artifact 里确实漏了该文件，`Db.readResource` 会依次尝试
> `工作目录/db/schema-h2.sql`、`工作目录/sql/schema-h2.sql`、`-Dlab.sql.dir=...` 指定的目录，
> 避免因为一个 DDL 文件导致整个应用起不来。
