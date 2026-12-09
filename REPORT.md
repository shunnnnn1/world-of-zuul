# 软件工程实践一 · 个人开发报告

> 本文件为开发过程与设计说明的主体，随仓库一同提交。文中标注「待补充」的段落需在对应工作完成后补齐，交付前删除全部标注。

| 项目 | 内容 |
|---|---|
| 姓名 / 学号 | 程子顺 / 1024004996 |
| 个人仓库 | https://github.com/shunnnnn1/world-of-zuul |
| 模板仓库 | https://github.com/wutaise/world-of-zuul-1-template |
| 开发语言 / 运行环境 | Java，JDK 21（Temurin） |
| 开发周期 | 2026-12-07 至 2026-12-27 |

## 一、项目概述

World of Zuul 是一个基于文本交互的探险类游戏。玩家在若干房间组成的迷宫中移动，通过命令行输入指令与游戏交互。模板工程只保留最基本的要素：五个房间、三个命令（`go`、`help`、`quit`）、一个控制台主循环，不含图形界面、不含存档、不含物件系统。

本次实践在此基础上完成三件事：读懂并标注既有代码、重构其中的设计缺陷、扩充功能并为其编写单元测试。全部工作在个人 fork 仓库中完成，通过分支与提交记录体现开发过程。

## 二、样例工程代码结构分析

### 2.1 目录与文件组织

```
world-of-zuul/
├── .github/workflows/linter.yml      GitHub Actions 代码检查工作流
├── .gitignore                        忽略 out/ 与 .idea/
├── README.md                         课程任务说明
├── REPORT.md                         本报告
└── src/cn/edu/whut/sept/zuul/
    ├── Main.java                     程序入口
    ├── Game.java                     游戏主控、地图构建、命令分派
    ├── Parser.java                   读取输入并构造命令对象
    ├── Command.java                  命令数据载体
    ├── CommandWords.java             合法命令词白名单
    └── Room.java                     房间与出口
```

工程未提供构建脚本（无 `pom.xml` 或 `build.gradle`），源码以包 `cn.edu.whut.sept.zuul` 组织，编译命令见附录 A。单元测试所需的构建配置由本次实践补充，见第四章。

### 2.2 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        -createRooms()
        +play()
        -printWelcome()
        -processCommand(Command) boolean
        -printHelp()
        -goRoom(Command)
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        +Room(String)
        +setExit(String, Room)
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String) Room
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : 记录当前房间
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Room --> Room : 出口指向邻接房间
```

### 2.3 类的职责与协作

| 类 | 职责 | 持有的状态 | 协作对象 |
|---|---|---|---|
| `Main` | 程序入口，创建 `Game` 并启动 | 无 | `Game` |
| `Game` | 构建地图、运行主循环、分派并执行命令 | `parser`、`currentRoom` | `Parser`、`Room` |
| `Parser` | 读取一行输入，切分词语，校验命令词，构造 `Command` | `commands`、`reader` | `CommandWords`、`Command` |
| `CommandWords` | 维护合法命令词白名单，提供校验与列出能力 | `validCommands`（静态常量） | 无 |
| `Command` | 承载一条命令的两个词，提供判定方法 | `commandWord`、`secondWord` | 无 |
| `Room` | 保存房间描述与出口表，输出房间的长/短描述 | `description`、`exits` | `Room`（自关联） |

整体是一个单向的调用链：`Main → Game → Parser → CommandWords`，`Command` 作为数据在 `Parser` 与 `Game` 之间传递，`Room` 由 `Game` 独占管理。依赖方向清晰，没有循环依赖，这是模板工程最值得肯定的地方。

### 2.4 命令执行链路

以玩家输入 `go east` 为例，完整调用过程如下。

| 步 | 位置 | 发生了什么 | 状态变化 |
|---|---|---|---|
| 1 | `Parser.getCommand()` | 输出提示符 `> `，用 `reader.nextLine()` 读取一行；另建 `Scanner` 切分该行，得到 `word1="go"`、`word2="east"` | 无 |
| 2 | `CommandWords.isCommand("go")` | 遍历白名单 `{go, quit, help}`，命中返回 `true` | 无 |
| 3 | `Parser.getCommand()` | `new Command("go", "east")` 并返回 | 新建 `Command` 实例 |
| 4 | `Game.processCommand()` | `isUnknown()` 返回 `false`；`commandWord.equals("go")` 命中，转入 `goRoom()` | 无 |
| 5 | `Game.goRoom()` | `hasSecondWord()` 为 `true`，取 `direction="east"`；`currentRoom.getExit("east")` 返回剧场 | 局部变量 `nextRoom` 指向剧场 |
| 6 | `Game.goRoom()` | `currentRoom` 改为剧场，打印 `getLongDescription()` | `Game.currentRoom` 变更 |

三条命令的处理方式差异明显：`go` 会改变游戏状态，`help` 只打印文本，`quit` 只返回一个布尔值。三者返回值不一致（`void` 与 `boolean` 混用），是后续重构分派逻辑时需要统一的部分。

### 2.5 房间地图

```mermaid
graph LR
    outside["主入口 outside"]
    theater["剧场 theater"]
    pub["酒吧 pub"]
    lab["机房 lab"]
    office["办公室 office"]
    outside -->|east| theater
    theater -->|west| outside
    outside -->|west| pub
    pub -->|east| outside
    outside -->|south| lab
    lab -->|north| outside
    lab -->|east| office
    office -->|west| lab
```

五个房间、九条有向出口，`outside` 是枢纽，`lab` 与 `office` 构成一条支线。地图数据全部硬编码在 `Game.createRooms()` 中。

### 2.6 设计缺陷分析

阅读过程中记录以下问题，作为第三章改进工作的依据。

**D1 用 null 编码非法命令。** `Parser` 在校验失败时返回 `new Command(null, word2)`，`Command.isUnknown()` 再通过 `commandWord == null` 判定。用一个特殊值表示“命令不存在”，调用方必须时刻记得判空，一旦遗漏就会在 `equals` 调用处抛异常。新增命令时这个问题会被放大。

**D2 输出职责散落在业务类中。** `Game.printHelp()`、`Room.getLongDescription()`、`CommandWords.showAll()` 三处都在直接 `System.out.print`。显示格式与业务逻辑绑死，换一种输出方式（图形界面、网络传输）就要改动多个类。

**D3 `processCommand()` 的 if 链。** 每增加一个命令就要在方法中插入一个 `else if` 分支。当前只有三条命令，加入 `look`、`take`、`drop`、`back` 后该方法会迅速膨胀，且每条命令的执行逻辑仍需另写方法，分派与实现分离得不彻底。

**D4 地图数据硬编码。** 房间的创建与连接全部写在 `Game.createRooms()` 中，共 20 余行。调整地图必须修改代码并重新编译，无法通过配置描述。

**D5 出口显示顺序不可控。** `Room.getExitString()` 遍历 `HashMap.keySet()`，输出顺序取决于哈希桶分布而非方向约定。当前显示为 `east south west` 属巧合，一旦增删出口，已有方向的顺序可能重排。

**D6 `help` 文本与命令词表分离。** 命令词由 `CommandWords` 维护，而 `help` 的引导语写在 `Game.printHelp()` 里，二者需同步维护。新增命令时若忘记改 `Game`，帮助信息就会与实际可用命令不符。

## 三、设计改进与功能扩充

每一项改进按「问题—方案—实现—验证」四段记录，并对应一个独立分支与合并请求。

### 3.1 重构：命令分派改为可扩展结构

- 问题：见 D1、D3。命令以字符串比较分派，新命令需修改 `processCommand()`。
- 方案：待补充（候选方向：命令对象多态、`Map<String, Command>` 映射到处理者、或统一 `Command` 抽象类 + 子类实现 `execute()`）。
- 实现：待补充
- 验证：待补充（新增命令时 `processCommand()` 无需改动，即为达成目标）

### 3.2 扩充：引入 Player 类

- 问题：`currentRoom` 由 `Game` 持有，玩家的位置、随身物品等状态无归属。
- 方案：待补充
- 实现：待补充
- 验证：待补充

### 3.3 扩充：房间物件与拾取丢弃

- 问题：房间只能被“经过”，不能承载任何可交互内容。
- 方案：待补充（物品类、房间容器、`take` / `drop` / `items` 命令、负重上限）
- 实现：待补充
- 验证：待补充

### 3.4 扩充：back 命令

- 问题：玩家只能前进，无法回退。
- 方案：待补充（单步回退与逐层回退的实现取舍）
- 实现：待补充
- 验证：待补充

### 3.5 其他可选改进

- 出口按固定方向顺序输出（对应 D5）
- `help` 文本由 `CommandWords` 统一提供（对应 D6）
- 图形界面：低优先级，仅在前述工作完成后考虑（对应 D2）

## 四、单元测试

### 4.1 框架与目录

- 构建工具：待补充（Maven 或 Gradle）
- 测试框架：JUnit 5
- 测试源码目录：`src/test/java/cn/edu/whut/sept/zuul/`

### 4.2 用例清单

| 被测类 | 用例 | 预期结果 | 状态 |
|---|---|---|---|
| `Command` | 构造时仅给一个词 | `hasSecondWord()` 为 false | 待补充 |
| `Command` | 命令词为 null | `isUnknown()` 为 true | 待补充 |
| `CommandWords` | 传入白名单内词汇 | `isCommand()` 返回 true | 待补充 |
| `CommandWords` | 传入白名单外词汇或 null | 返回 false，不抛异常 | 待补充 |
| `Room` | 设置出口后按方向取 | 返回对应房间 | 待补充 |
| `Room` | 取不存在的方向 | 返回 null | 待补充 |
| 扩充功能 | 待补充 | 待补充 | 待补充 |

### 4.3 测试执行结果

待补充（附构建输出或覆盖率报告摘要）。

## 五、编码规范与注释

### 5.1 注释规范

全部源码按 Javadoc 规范标注，覆盖包、类、方法、参数与返回值，保留模板中 `Game` 类的标注样例风格，统一使用 `@author`、`@version`、`@param`、`@return`。

### 5.2 命名与格式

- 类名大驼峰，方法与变量小驼峰，常量全大写。
- 左花括号不换行，缩进四个空格，与模板既有风格保持一致。
- 单方法长度控制在 30 行以内，超出则拆分。

### 5.3 静态检查

模板自带 GitHub Actions 工作流 `.github/workflows/linter.yml`，在向非 `master` 分支推送及向 `master` 发起合并请求时触发 super-linter 检查。本次开发全程走分支与合并请求流程，使该检查在每次合并前生效。

## 六、版本管理过程

### 6.1 分支策略

| 分支 | 用途 | 合并方式 |
|---|---|---|
| `master` | 稳定版本，始终可编译可运行 | — |
| `feature/annotate` | Javadoc 标注与结构分析 | 合并请求 |
| `feature/refactor-command` | 命令分派重构 | 合并请求 |
| `feature/player` | Player 类扩充 | 合并请求 |
| `feature/items` | 物件系统扩充 | 合并请求 |
| `feature/back` | back 命令扩充 | 合并请求 |
| `feature/test` | 单元测试与构建配置 | 合并请求 |

### 6.2 提交规范

提交信息采用 `类型: 简述` 格式，类型取 `feat`、`fix`、`refactor`、`docs`、`test`、`chore`。每次提交聚焦单一改动，避免将重构与功能扩充混在同一次提交中。

### 6.3 过程记录

待补充（列出合并请求编号、对应分支、主要改动与合并时间，可直接引用 GitHub 记录）。

## 七、问题与反思

待补充。建议围绕三个方向展开：重构过程中遇到的取舍、单元测试暴露出的设计问题、对个人软件过程的理解。

## 附录 A 编译与运行

```bash
git clone https://github.com/shunnnnn1/world-of-zuul.git
cd world-of-zuul
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out cn.edu.whut.sept.zuul.Main
```

`-encoding UTF-8` 不可省略，源码含中文注释与房间描述。编译产物输出至 `out/`，该目录已在 `.gitignore` 中排除。

## 附录 B 参考资料

- 课程提供：《c7-样例工程结构基本说明》（第 7 章 类的设计）
- 模板仓库 README：任务要求与功能扩充候选清单
- Javadoc 官方规范、JUnit 5 用户指南
