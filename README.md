# AccountsManager

一个基于 Java + Maven 的轻量级命令行个人记账工具（**CLI v1.0.0 里程碑版本**），支持账目增删改查、多级自由排序、按类型筛选、总余额与按月统计，并使用 JSON 本地持久化存储数据。

---

## 功能特性

- **记录管理（Record）**
  - 新增、删除、修改（名称 / 金额 / 分类 / 日期 / 备注）和表格展示全部记录
  - 金额全程使用 `BigDecimal` 避免浮点精度误差；日期使用 `LocalDate`（直接回车默认当天）
  - 内置分类枚举：`INCOME`（收入）、`FOOD`（餐饮）、`TRANSPORT`（交通）、`SHOPPING`（购物）、`OTHER`（其他）
  - 增 / 删 / 改操作完成后自动实时保存至本地 JSON 文件
- **查询视图（Query）**
  - **Filter**：按 `RecordType` 筛选（返回副本，不修改原始列表）
  - **Sort**：支持多字段自由组合先后顺序及升降序（基于 `Comparator.thenComparing`），内置防重复选择与 `-1` 取消保护
- **统计汇总（Statistics）**
  - **Get Balance**：自动区分 `INCOME` 与支出计算总余额（保留 2 位小数）
  - **Monthly**：按 `YearMonth`（`yyyy-MM`，直接回车默认本月）查询指定月份明细与当月余额
- **交互与架构**
  - 统一 `ConsoleInput` 整行读取与异常捕获，防止非法输入导致崩溃
  - 采用 `MenuCommand` 接口 + `SubMenuCommand` 二级子菜单（命令模式 / 组合模式），便于扩展
  - 核心模型（`model`）、业务逻辑（`service`）和存储层（`storage`）与控制台界面完全解耦，为后续接入 JavaFX 桌面端做好准备

---

## 技术栈

- **Java**: OpenJDK 27
- **构建工具**: Maven
- **桌面界面**: JavaFX `27.0.1.1`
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
    │   ├── storage/                        # JSON 持久化
    │   │   └── RecordStorage.java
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
    └── test/java/Main/                     # JUnit 5 单元测试
        ├── RecordSortCommandTest.java
        └── RecordGetMonthlyCommandTest.java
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

1. 打开本项目根目录（包含 `pom.xml` 的目录），等待 Maven 自动加载依赖（`gson`、`junit-jupiter` 与 JavaFX）。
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

- 账目数据默认保存于项目根目录下的 `data/records.json`（UTF-8 编码）。
- 首次新增记录时会自动创建 `data/` 目录与文件；该目录已加入 `.gitignore`，不会提交至 Git 仓库。

---

## 里程碑与路线图

- [x] **v1.0.0-cli**：完成命令行记账核心功能（CRUD、日期、`BigDecimal`、JSON 持久化、命令模式 + 二级子菜单、分类筛选、多级排序、余额与按月查询、JUnit 5 测试起步、按职责分包）
- [ ] **v2.0（计划）**：基于 JavaFX 构建桌面 GUI（复用 `model` / `service` / `storage`），添加分类支出占比图表与月度预算
- [ ] 持续完善单元测试、统一测试包路径（`accounts.ui.command`）并增加 CSV 导出 / 原子写入

---

## License

MIT License — 详见 [LICENSE](LICENSE)。
