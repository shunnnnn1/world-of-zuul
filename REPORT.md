# 软件工程实践一 · 个人开发报告

> 本文件为开发过程与设计说明的主体，随仓库一同提交。

| 项目 | 内容 |
|---|---|
| 姓名 / 学号 | 程子顺 / 1024004996 |
| 个人仓库 | <https://github.com/shunnnnn1/world-of-zuul> |
| 模板仓库 | <https://github.com/wutaise/world-of-zuul-1-template> |
| 开发语言 / 运行环境 | Java，JDK 21（Temurin） |
| 开发周期 | 2026-12-07 至 2026-12-27 |

## 一、项目概述

World of Zuul 是一款靠文本交互推进的探险类游戏，玩家会在若干个房间拼起来的迷宫里来回走动，通过命令行敲入指令来完成和程序的交互。模板工程只把最基础的要素留了下来，包括五个房间、`go`、`help`、`quit` 三个命令和一个控制台主循环，图形界面没有，存档没有，物件系统同样不存在。

这次实践要在这副骨架上做完三件事，一是把已有的代码读懂并且标注清楚，二是把其中不太合理的设计重构掉，三是扩充出新的功能、再为这些功能补上单元测试。所有工作都在自己 fork 出来的仓库里推进，开发过程靠分支和提交记录留下痕迹。

## 二、样例工程代码结构分析

### 2.1 目录与文件组织

```text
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

工程本身没有带构建脚本，`pom.xml` 和 `build.gradle` 都找不到，源码统一放在 `cn.edu.whut.sept.zuul` 这个包下面，编译命令写在附录 A 里；单元测试要用到的构建配置是这次实践补进去的，相关说明放在第四章。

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
        +CommandWords()
        +isCommand(String) boolean
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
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
    Game ..> Room : 创建房间
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Room --> Room : 出口指向邻接房间
```

绘图工具是 mermaid，类框属于简化样式，属性与方法之间的分隔线没有画出来，跟标准 UML 类框在排版上有差别，语义是一致的。

### 2.3 类的职责与协作

| 类 | 职责 | 持有的状态 | 协作对象 |
|---|---|---|---|
| `Main` | 程序入口，创建 `Game` 并启动 | 无 | `Game` |
| `Game` | 构建地图、运行主循环、分派并执行命令 | `parser`、`currentRoom` | `Parser`、`Room` |
| `Parser` | 读取一行输入，切分词语，校验命令词，构造 `Command` | `commands`、`reader` | `CommandWords`、`Command` |
| `CommandWords` | 提供合法命令词表，检验用户输入是否为命令 | `validCommands`（静态常量） | 无 |
| `Command` | 承载一条命令的两个词，提供判定方法 | `commandWord`、`secondWord` | 无 |
| `Room` | 保存房间描述与出口表，输出房间的长/短描述 | `description`、`exits` | `Room` |

从这张表能看出来，整个工程走的是单向的调用链，`Main` 把 `Game` 创建出来，`Game` 持有 `Parser` 和当前的 `Room`，`Parser` 再到 `CommandWords` 那里核对命令词合不合法，`Command` 只是作为数据在 `Parser` 和 `Game` 之间传递一下，`Room` 则由 `Game` 独占管理。依赖方向清楚，也没有出现循环依赖，这一点在模板工程里算是比较值得肯定的。

### 2.4 命令执行链路

拿玩家敲入 `go east` 来说，整个调用过程是这样的。

| 步 | 位置 | 发生了什么 | 状态变化 |
|---|---|---|---|
| 1 | `Parser.getCommand()` | 输出提示符 `>` 和一个空格，用 `reader.nextLine()` 读取一行；另建 `Scanner` 切分该行，得到 `word1="go"`、`word2="east"` | 无 |
| 2 | `CommandWords.isCommand("go")` | 遍历白名单 `{go, quit, help}`，命中返回 `true` | 无 |
| 3 | `Parser.getCommand()` | `new Command("go", "east")` 并返回 | 新建 `Command` 实例 |
| 4 | `Game.processCommand()` | `isUnknown()` 返回 `false`；`commandWord.equals("go")` 命中，转入 `goRoom()` | 无 |
| 5 | `Game.goRoom()` | `hasSecondWord()` 为 `true`，取 `direction="east"`；`currentRoom.getExit("east")` 返回剧场 | 局部变量 `nextRoom` 指向剧场 |
| 6 | `Game.goRoom()` | `currentRoom` 改为剧场，打印 `getLongDescription()` | `Game.currentRoom` 变更 |

### 2.5 房间地图

![房间方位图](docs/room-map.svg)

图中的方位和 `go` 命令的方向是一一对应的，`outside` 往东是 `theater`，往西是 `pub`，往南是 `lab`，从 `lab` 再往东才到 `office`，每个房间当前可用的出口都标在框里。

整张地图一共五个房间、九条有向出口，`outside` 处在枢纽的位置上，`lab` 和 `office` 连成了一条支线，这些数据全都硬编码在 `Game.createRooms()` 里面。

### 2.6 设计缺陷分析

读代码的过程中记下了下面几个问题：

**D1 用 null 编码非法命令。** 校验没通过的时候，`Parser` 会返回 `new Command(null, word2)`，`Command.isUnknown()` 再拿 `commandWord == null` 去判断，等于用一个特殊值来表示命令不存在，调用方就得时刻记着判空，一旦漏掉，`equals` 那一行就会抛异常；命令越加越多，这个问题也会被放得越大。

**D2 输出职责散落在业务类中。** `Game.printHelp()`、`Room.getLongDescription()`、`CommandWords.showAll()` 这三处都在直接调 `System.out.print`，显示格式跟业务逻辑绑死在一起，如果要换一种输出方式，无论是做成图形界面还是走网络传输，都得同时动好几个类。

**D3 `processCommand()` 的 if 链。** 每多一个命令，就得往这个方法里再插一个 `else if` 分支，眼下只有三条命令还看不出问题，如果有其他命令，都加进来，方法体会迅速膨胀，而且每条命令的执行逻辑还得另写一个方法，可扩展性差，违反开闭原则。

**D4 地图数据硬编码。** 房间怎么建、出口怎么连，二十来行全堆在 `Game.createRooms()` 里，想调整地图就得改代码再重新编译，没法用配置的方式描述出来。

**D5 出口显示顺序不可控。** `Room.getExitString()` 遍历的是 `HashMap.keySet()`，打印出来的顺序由哈希桶的分布决定，跟方向本身没有关系，现在显示成 `east south west` 只能算碰巧，出口一增一减，已有方向的先后就可能被重排。

**D6 `help` 文本与命令词表分离。** 命令词放在 `CommandWords` 里维护，`help` 的引导语却写在 `Game.printHelp()` 里，两边得同步着改；新增命令时要是忘了动 `Game`，帮助信息就跟实际能用的命令对不上了。

## 三、设计改进与功能扩充

每一项改进都按问题、方案、实现、验证这四段来记，并且各自对应一个独立的分支和合并请求。

### 3.1 重构：命令分派改为可扩展结构

- 问题：见 D1、D3，命令靠字符串比较来分派，每加一个新命令都得去动 `processCommand()`。
- 方案：待补充，目前想到的方向有命令对象多态、拿 `Map<String, Command>` 把命令词映射到对应的处理者，或者把 `Command` 做成抽象类、由子类去实现 `execute()`。
- 实现：待补充
- 验证：待补充，新增命令时 `processCommand()` 不需要改动，就算达到目的。

### 3.2 扩充：引入 Player 类

- 问题：`currentRoom` 一直由 `Game` 拿着，玩家的位置、随身带着的东西这些状态没有明确的归属。
- 方案：待补充
- 实现：待补充
- 验证：待补充

### 3.3 扩充：房间物件与拾取丢弃

- 问题：房间目前只能被走过去，没法承载任何可以交互的内容。
- 方案：待补充，大致要牵涉物品类、房间里的容器、`take` 和 `drop`、`items` 这几个命令，还有负重的上限。
- 实现：待补充
- 验证：待补充

### 3.4 扩充：back 命令

- 问题：玩家只能往前走，走错了退不回来。
- 方案：待补充，单步回退和逐层回退这两种做法得先权衡一下。
- 实现：待补充
- 验证：待补充

### 3.5 其他可选改进

待补充。

## 四、单元测试

### 4.1 框架与目录

- 构建工具：待补充。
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

待补充。

## 五、编码规范与注释

### 5.1 注释规范

全部源码都按 Javadoc 的规范来标注，包、类、方法、参数和返回值都要覆盖到，模板里 `Game` 类的标注样例可以当作风格上的参照，`@author`、`@version`、`@param`、`@return` 这几类标签统一用上。

### 5.2 采用的规范与取舍

代码规范参照的是 Google Java 编码规范，这也是模板自带工作流在 Java 上真正调用的检查依据：super-linter 对 Java 语言启用的是 checkstyle（默认规则文件为 sun_checks.xml）和 google-java-format 两个工具。README 里提到的 ESLint 属于 JavaScript 生态，对本工程的 Java 源码不起作用，只能当作了解规范思路的参考。

Google 规范里有若干条款与模板既有的排版直接冲突，逐条比较之后按“不改变模板结构与既有排版”的原则做了取舍。

| 条款 | 规范的要求 | 本工程的处理 | 原因 |
|---|---|---|---|
| 块缩进 | 每层增加 2 个空格 | 沿用模板的 4 个空格 | 改缩进会把六个源码文件整体重排，真正的标注工作反而被淹没 |
| 左花括号 | K&R 风格，与语句同行 | 沿用模板的另起一行 | 与上一条同因 |
| 常量字段名 | 全大写加下划线 | 保留 validCommands | 改名要同步修改三处引用，属于功能性改动，超出标注范围 |
| 变量声明 | 一次只声明一个变量 | 保留 createRooms 里的并列声明 | 与上一条同因 |
| import 排序 | 组内按字典序，禁止通配符 | 采用，已把 Room 里的 HashMap 调到 Set 之前 | 不影响逻辑，改起来没有代价 |
| 列限制 | 每行不超过 100 字符 | 采用，全部源码没有超宽行 | 写注释时就按这个宽度折行 |
| 行尾空白 | 不允许 | 采用，清掉了 Parser 里的尾随空格 | 同上 |
| Javadoc 摘要句 | 以句号结尾 | 采用 | 同上 |
| 空行分隔成员 | 相邻成员之间留一个空行 | 采用 | 同上 |

取舍的原则是不动模板提供的代码结构与既有排版，只采纳那些不改变语义、也不会引起大规模重排的条款；凡是必须改写样例代码才能满足的，一律保留原样并在上表中记录差异。

### 5.3 静态检查

模板自带的工作流 `.github/workflows/linter.yml` 会在向非 `master` 分支推送、以及向 `master` 发起合并请求时触发 super-linter，其中 Java 部分跑的是 checkstyle 与 google-java-format。工作流把 `VALIDATE_ALL_CODEBASE` 设成了 false，只检查本次改动涉及的文件，推送范围就直接决定了检查范围。

重构分支第一次推送（`8ca7701`）时检查就报了 35 条 checkstyle 错误，全部来自工作流默认使用的 Sun 规则集。这 35 条里只有 2 条是真实缺口，`goRoom()` 和 `quit()` 有参数却没写 `@param`，属于标注本身漏掉的，补上之后覆盖才完整。其余 33 条与样例工程既有的排版冲突，具体分布如下。

| 规则 | 条数 | 规则要求 | 样例工程的写法 |
|---|---|---|---|
| `LeftCurly` | 15 | 左花括号写在语句末尾 | 另起一行 |
| `RightCurly` | 2 | `else` 与右花括号同行 | 另起一行 |
| `FinalParameters` | 6 | 所有方法参数声明成 `final` | 未加 `final` |
| `WhitespaceAfter` | 4 | `if` 与括号之间留空格 | 写作 `if(` |
| `NoWhitespaceAfter` | 1 | `!` 后不留空格 | 写作 `! finished` |
| `LineLength` | 1 | 每行不超过 80 字符 | 一条 88 字符的语句 |
| `MultipleVariableDeclarations` | 1 | 一次只声明一个变量 | `createRooms()` 里并列声明五个 Room |
| `JavadocStyle` | 3 | 注释首句以半角句点结尾 | 以中文句号收尾 |

其中行宽与变量声明两条指向的是模板原始代码本身，`LineLength` 报在 `printWelcome()` 那条 88 字符的语句上，`MultipleVariableDeclarations` 报在 `createRooms()` 并列声明五个 Room 的那一行。也就是说，老师提供的样例代码拿同一套规则检查同样会报错。

按 Sun 规范改到全绿，意味着把六个源文件的括号、参数、空格全部重排，与标注任务的目标相反。最终没有动样例代码，而是给项目配置了一套自定义规则，做法见 5.4。补上两处 `@param` 并调整规则后重新推送（`97dc6f1`），检查通过。

### 5.4 自定义检查规则

super-linter 在 Java 上按 `JAVA_FILE_NAME` 指定的文件名到 `.github/linters/` 目录查找配置，该变量默认值为 `sun_checks.xml`，新增一个同名文件即可整套替换默认规则，不必改动模板提供的工作流。这份配置的取舍分两类。

保留的十一项检查针对代码实质，分三组。导入一组三条：`AvoidStarImport`、`UnusedImports`、`RedundantImport`。空白与行宽一组四条：`FileTabCharacter`、`NewlineAtEndOfFile`、`LineLength`、`RegexpSingleline`，其中列宽上限从 80 放宽到 120，样例里那条 88 字符的语句就不必折行。注释一组四条：`MissingJavadocType`、`JavadocType`、`MissingJavadocMethod`、`JavadocMethod`，负责公共类型与方法必须有注释，且 `@param`、`@return` 不得缺失。

去掉的五条只涉及排版，且与样例工程冲突：`LeftCurly`、`RightCurly`、`FinalParameters`、`WhitespaceAfter`、`NoWhitespaceAfter`。`JavadocStyle` 也没有保留，它要求注释首句以半角句点结尾，而中文注释用句号收尾更自然。

规则改动之后不能只看是否通过，还要确认它真能报错。为此单独写了一份故意违规的源文件做反例，星号导入、类缺注释、方法缺注释、行尾空白四处全部被抓出，说明保留的规则不是空配置。本地用与 super-linter v4.10.0 一致的 checkstyle 10.3.4 对全部源文件跑了一遍，零违规。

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

提交信息按类型加简述的格式来写，类型从 `feat`、`fix`、`refactor`、`docs`、`test`、`chore` 里挑一个；一次提交只装一件事，别把重构和功能扩充混进同一笔里。

### 6.3 过程记录

待补充。

## 七、问题与反思

待补充。

## 附录 A 编译与运行

```bash
git clone https://github.com/shunnnnn1/world-of-zuul.git
cd world-of-zuul
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out cn.edu.whut.sept.zuul.Main
```

`-encoding UTF-8` 这个参数不能省，源码里带着中文注释和房间描述；编译产物会输出到 `out/` 目录，该目录已经写进 `.gitignore` 排除掉了。

## 附录 B 参考资料

- 《c7-样例工程结构基本说明》（第 7 章 类的设计）
- 模板仓库 README：任务要求与功能扩充候选清单
- Javadoc 官方规范、JUnit 5 用户指南
