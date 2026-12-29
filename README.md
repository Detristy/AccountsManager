# AccountsManager

一个基于 Java + Maven 的轻量级个人记账应用（**v3.0.0-sqlite 里程碑版本**），同时提供 **CLI 命令行版** 与 **JavaFX 现代卡片风桌面端**，支持账目增删改查、实时搜索、组合筛选、多级排序、收支余额统计与多选批量删除，默认使用 **SQLite + 原生 JDBC** 本地持久化存储数据（兼容旧版 JSON 平滑迁移）。

---

## 功能特性

- **桌面端界面（JavaFX GUI）**
  - 圆角阴影卡片流布局（`style.css`），顶部实时展示总余额、收入与支出小计
  - 统一新增 / 编辑模态弹窗（含非空名称与非负金额校验、`ComboBox` 分类、`DatePicker` 日历）
  - 单卡删除确认弹窗与 **多选模式**（支持 `Select All` / `Clear All` 与批量删除）
  - **实时关键词搜索**（忽略大小写匹配名称与备注）+ **按月 / 按分类动态组合筛选**（支持一键 `Reset`）
  - 模块化拆分：`AccountApp`、`RecordCard`、`RecordDialog`、`DialogHelper`、`Launcher`
- **命令行版本（CLI）**
  - 新增、删除、修改（名称 / 金额 / 分类 / 日期 / 备注）和表格展示全部记录
  - 金额全程使用 `BigDecimal` 避免浮点精度误差；日期使用 `LocalDate`（直接回车默认当天）
  - 内置分类枚举：`INCOME`（收入）、`FOOD`（餐饮）、`TRANSPORT`（交通）、`SHOPPING`（购物）、`OTHER`（其他）
  - **Filter** 按 `RecordType` 筛选；**Sort** 多字段自由组合先后顺序及升降序（基于 `Comparator.thenComparing`）
  - **Get Balance** 总余额与 **Monthly** 按月（`YearMonth`）明细与余额查询
  - 采用 `MenuCommand` 接口 + `SubMenuCommand` 二级子菜单（命令模式 / 组合模式）
- **数据与架构**
  - 抽象 `RecordRepository` 存储接口，默认使用 **SQLite** 本地数据库（`data/accounts.db`，原生 JDBC + `PreparedStatement` 防 SQL 注入）
  - 支持真正的 **单行 CRUD**（`INSERT` 回填自增 `id`、按 `id` 单行 `UPDATE` / `DELETE`）与 **事务批量删除**（`setAutoCommit(false)` / `commit` / `rollback`）
  - `BigDecimal` 金额以 `TEXT` 精确存储，`LocalDate` 以 ISO-8601 `TEXT` 存储，枚举以 `.name()` 存储
  - 保留 `RecordStorage`（Gson + `.nullSafe()` `LocalDate` `TypeAdapter`），首次建库时自动从旧版 `data/records.json` 迁移数据，也可作为测试存储实现
  - 核心模型（`model`）、业务逻辑（`service`）和存储层（`storage`）同时被 CLI 与 GUI 复用

---

## 技术栈

- **Java**: OpenJDK 27
- **构建工具**: Maven
- **桌面界面**: JavaFX `27.0.1.1`
- **数据库**: SQLite + `sqlite-jdbc 3.55.0.0`（原生 JDBC）
- **JSON 序列化**: Gson `2.12.1`（注册 `.nullSafe()` 的 `LocalDate` `TypeAdapter`）
- **单元测试**: JUnit 5（`junit-jupiter` `5.11.4`）

---

## 项目结构

```text
account-manager/
├── pom.xml
├── LICENSE
├── README.md
└── src/
    ├── main/java/accounts/
    │   ├── Main.java                       # 程序启动入口
    │   ├── model/                          # 数据模型与枚举
    │   │   ├── Record.java
    │   │   ├── RecordType.java
    │   │   ├── ModifyType.java
    │   │   └── SortField.java
    │   ├── service/                        # 核心业务逻辑
    │   │   └── RecordManager.java
    │   ├── storage/                        # 持久化层（SQLite + JSON）
    │   │   ├── RecordRepository.java
    │   │   ├── SqliteRecordStorage.java
    │   │   └── RecordStorage.java
    │   ├── gui/                            # JavaFX 桌面界面层
    │   │   ├── Launcher.java
    │   │   ├── AccountApp.java
    │   │   ├── RecordCard.java
    │   │   ├── RecordDialog.java
    │   │   └── DialogHelper.java
    │   └── ui/                             # 控制台交互层
    │       ├── ConsoleHelper.java
    │       ├── ConsoleInput.java
    │       ├── ConsoleMenu.java
    │       ├── MenuCommand.java
    │       ├── SubMenuCommand.java
    │       └── command/                    # 具体菜单命令
    │           ├── RecordAddCommand.java
    │           ├── RecordRemoveCommand.java
    │           ├── RecordModifyCommand.java
    │           ├── RecordsDisplayCommand.java
    │           ├── RecordFilterCommand.java
    │           ├── RecordSortCommand.java
    │           ├── RecordsBalanceCommand.java
    │           └── RecordGetMonthlyCommand.java
    ├── main/resources/
    │   └── style.css                       # JavaFX 样式表
    └── test/java/Main/                     # JUnit 5 单元测试
        ├── RecordSortCommandTest.java
        ├── RecordGetMonthlyCommandTest.java
        └── SqliteRecordStorageTest.java
```

---

## 快速开始

### 环境要求

- JDK 27（`java -version` 应显示 27.x）
- Apache Maven 3.9+（`mvn -version` 应指向上述 JDK 27）

### 在命令行中运行

在项目根目录（包含 `pom.xml`）执行：

```bash
mvn compile exec:java     # 启动命令行菜单版（入口：accounts.Main）
mvn javafx:run            # 启动 JavaFX 桌面版（入口：accounts.gui.Launcher）
mvn test                  # 运行 JUnit 单元测试
mvn clean package         # 编译、测试并打包到 target/
```

### 在 IntelliJ IDEA 中运行

1. 打开本项目根目录（包含 `pom.xml` 的目录），等待 Maven 自动加载依赖（`gson`、`sqlite-jdbc`、`junit-jupiter` 与 JavaFX）。
2. 确认 **Project SDK** 为 JDK 27，然后重新加载 Maven 项目。
3. 运行 [Launcher.java](src/main/java/accounts/gui/Launcher.java) 启动桌面版；运行 [Main.java](src/main/java/accounts/Main.java) 启动命令行版，即可进入主菜单：

```text
==== MAIN MENU ====
1.Record
2.Query
3.Statistics
4.Exit
===================
```

### 运行单元测试

- **IntelliJ IDEA**：右键 `src/test/java` → `Run 'All Tests'`。
- **命令行**：
  ```bash
  mvn test
  ```

### 数据文件说明

- 账目数据默认保存于项目根目录下的 `data/accounts.db`（SQLite 数据库）。
- 首次启动且 `data/accounts.db` 不存在时，会自动创建 `data/` 目录与 `records` 表；若同时存在旧版 `data/records.json`（UTF-8），会自动将历史数据迁移至 SQLite。
- `data/` 目录已加入 `.gitignore`，数据库与 JSON 文件均不会提交至 Git 仓库。

---

## 里程碑与路线图

- [x] **v1.0.0-cli**：完成命令行记账核心功能（CRUD、日期、`BigDecimal`、JSON 持久化、命令模式 + 二级子菜单、分类筛选、多级排序、余额与按月查询、JUnit 5 测试起步、按职责分包）
- [x] **v2.0.0-gui**：完成 JavaFX 桌面 GUI（卡片流 + CSS 样式、增/删/改弹窗、顶部收支小计、实时搜索、按月/按类型组合筛选、多选全选与批量删除、模块化拆分为 `RecordCard` / `RecordDialog` / `DialogHelper`）
- [x] **v3.0.0-sqlite**：接入 SQLite + 原生 JDBC 数据库持久化（`RecordRepository` 接口抽象、旧版 JSON 一次性自动迁移、`Record.id` 主键映射、单行 `INSERT` / `UPDATE` / `DELETE` 与事务批量删除、SQLite 读写与 CRUD 单元测试）
- [ ] **v3.1（计划）**：分类支出占比饼图（`PieChart`）与月度收支统计图表弹窗
- [ ] 持续完善单元测试、统一测试包路径（`accounts.*`）并增加 CSV 导出

---

## License

MIT License — 详见 [LICENSE](LICENSE)。
