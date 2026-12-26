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
├── .github/
│   ├── linters/sun_checks.xml        自定义 Checkstyle 规则
│   └── workflows/linter.yml          GitHub Actions 代码检查工作流
├── docs/
│   ├── assets/                       房间与物品图标及来源说明
│   └── room-map.svg                  房间方位图
├── .gitignore                        忽略 out/ 与 .idea/
├── pom.xml                           Maven 构建与 JUnit 5 配置
├── README.md                         课程任务说明
├── REPORT.md                         本报告
├── src/cn/edu/whut/sept/zuul/
│   ├── Main.java                     控制台程序入口
│   ├── Game.java                     游戏主控、地图构建、命令分派
│   ├── Parser.java                   读取输入并解析命令
│   ├── Command.java                  命令数据载体
│   ├── CommandHandler.java           命令处理接口
│   ├── CommandWords.java             合法命令词白名单
│   ├── GameOutput.java               游戏文本输出接口
│   ├── ConsoleOutput.java            控制台输出实现
│   ├── Player.java                   玩家位置、背包与回退历史
│   ├── Room.java                     房间、出口与物品
│   ├── Item.java                     物品数据
│   ├── package-info.java             包级说明
│   └── ui/
│       ├── GuiMain.java              Swing 图形入口
│       ├── GameFrame.java            图形游戏主窗口
│       └── SwingGameOutput.java      Swing 弹窗输出实现
└── test/cn/edu/whut/sept/zuul/
    ├── CommandTest.java
    ├── CommandWordsTest.java
    ├── ConsoleOutputTest.java
    ├── GameTest.java
    ├── ItemTest.java
    ├── ParserTest.java
    ├── PlayerTest.java
    └── RoomTest.java
```

模板工程最初没有带构建脚本，源码统一放在 `cn.edu.whut.sept.zuul` 这个包下面；本次实践补入了 `pom.xml`、`test/` 以及图形界面的 `ui/` 包，源码目录仍保持课程给出的 `src/` 结构，编译和运行方式写在附录 A，构建、测试与界面说明放在第四章和 3.6 节。

### 2.2 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class GuiMain {
        +main(String[] args)
        -configureLookAndFeel()
        -configureGlobalFont()
        -chooseChineseFontFamily() String
    }
    class Game {
        -GameOutput output
        -Parser parser
        -Player player
        -List~Room~ rooms
        -Random random
        -Map~String,CommandHandler~ handlers
        +Game()
        +Game(GameOutput)
        -createRooms() Room
        -registerCommand(String, CommandHandler)
        +play()
        +printWelcome()
        +handleCommandLine(String) boolean
        +getCurrentRoom() Room
        +getPlayer() Player
        ~processCommand(Command) boolean
        -printHelp()
        -goRoom(Command)
        -teleport()
        -look()
        -takeItem(Command)
        -dropItem(Command)
        -dropAllItems()
        -showItems()
        -eatCookie(Command)
        -goBack()
        -quit(Command) boolean
    }
    class GameOutput {
        <<interface>>
        +println(String)
    }
    class ConsoleOutput {
        +println(String)
    }
    class SwingGameOutput {
        -Component parent
        -StringBuilder messageBuffer
        +SwingGameOutput(Component)
        +println(String)
        +showAndClear(String)
    }
    class GameFrame {
        -Game game
        -SwingGameOutput output
        -JLabel roomHintLabel
        -JTextArea roomDescriptionArea
        -JLabel roomIconLabel
        -Map~String,ImageIcon~ roomIcons
        -Map~String,ImageIcon~ itemIcons
        -JPanel exitsPanel
        -JPanel roomItemsPanel
        -JPanel inventoryPanel
        -JLabel weightLabel
        +GameFrame()
        -submitCommand(String)
        -refreshState()
        -createHeaderPanel() JPanel
        -createBodyPanel() JPanel
        -createRoomCard() JPanel
        -createPlayerCard() JPanel
        -createActionBar() JPanel
        -createRoomIconLabel() JLabel
        -getRoomIcon(Room) ImageIcon
        -loadRoomIcons() Map
        -loadItemIcons() Map
        -loadScaledImage(String, int, int) ImageIcon
        -createDisplayArea(int, int) JTextArea
        -createVerticalPanel() JPanel
        -refreshExitButtons(Room)
        -refreshRoomItems(Room)
        -refreshInventory(Player)
        -getOrderedExitDirections(Room) List
        -getExitButtonText(String) String
        -createRoomItemRow(Item) JPanel
        -createInventoryItemRow(Item) JPanel
        -createItemRow() JPanel
        -createItemLabel(Item) JLabel
        -createEmptyLabel() JLabel
        -createSectionLabel(String) JLabel
        -createQuickButton(String, String) JButton
        -createPrimaryButton(String) JButton
        -createSecondaryButton(String) JButton
        -createSmallButton(String) JButton
        -createDangerButton(String) JButton
        -styleButton(JButton, Color, Color)
        -configureCard(JPanel, String)
        -getBaseFont() Font
    }
    class CommandHandler {
        <<interface>>
        +execute(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +parseLine(String) Command
        +showCommands(GameOutput)
        +addCommandWord(String)
    }
    class CommandWords {
        -Set~String~ validCommands
        +CommandWords()
        +addCommandWord(String)
        +isCommand(String) boolean
        +showAll(GameOutput)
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
    class Player {
        -String name
        -Room currentRoom
        -Map~String,Item~ items
        -int maxWeight
        -Deque~Room~ history
        +Player(String, Room)
        +getName() String
        +getCurrentRoom() Room
        +setCurrentRoom(Room)
        +rememberRoom(Room)
        +stepBack() Room
        +getHistorySize() int
        +getMaxWeight() int
        +increaseMaxWeight(int)
        +canCarry(Item) boolean
        +addItem(Item) boolean
        +removeItem(String) Item
        +hasItem(String) boolean
        +getItems() Map
        +getTotalWeight() int
        +isCarryingNothing() boolean
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        -Map~String,Item~ items
        -boolean transfer
        +Room(String)
        +Room(String, boolean)
        +isTransfer() boolean
        +setExit(String, Room)
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String) Room
        +getExitDirections() Set
        +addItem(Item)
        +removeItem(String) Item
        +getItem(String) Item
        +hasItem(String) boolean
        +getItems() Map
        +getTotalWeight() int
        +getItemString() String
    }
    class Item {
        -String name
        -String description
        -int weight
        +Item(String, String, int)
        +getName() String
        +getDescription() String
        +getWeight() int
        +getLongDescription() String
    }

    Main ..> Game : 创建并启动
    GuiMain ..> GameFrame : 创建并显示
    GameFrame --> Game : 持有
    GameFrame ..> SwingGameOutput : 创建
    GameFrame ..> Room : 读取当前房间
    GameFrame ..> Player : 读取玩家状态
    GameFrame ..> Item : 格式化物品
    Game --> GameOutput : 通过接口输出文本
    Game ..> ConsoleOutput : 无参构造创建
    GameOutput <|.. ConsoleOutput : 实现
    GameOutput <|.. SwingGameOutput : 实现
    Game --> Parser : 持有
    Game --> Player : 持有
    Game --> CommandHandler : 分派表按命令词选择实现
    Game ..> Room : 创建房间
    Game ..> Item : 创建物品
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Parser ..> GameOutput : 帮助输出
    CommandWords ..> GameOutput : 输出命令列表
    Player --> Room : 记录所在房间
    Player --> Item : 随身携带
    Room --> Room : 出口指向邻接房间
    Room --> Item : 房间内存放
```

绘图工具是 mermaid，类框属于简化样式，属性与方法之间的分隔线没有画出来，跟标准 UML 类框在排版上有差别，语义是一致的；图中 `Main` 与 `GuiMain` 分别保留控制台和 Swing 两个入口，`GameFrame` 只通过 `Game` 的公开查询方法读取房间与玩家状态并把出口按钮、物品按钮和快捷按钮产生的命令交给 `handleCommandLine()`，游戏文本统一经 `GameOutput` 输出，`ConsoleOutput` 和 `SwingGameOutput` 分别适配标准输出与 Swing 弹窗。

### 2.3 类的职责与协作

| 类 | 职责 | 持有的状态 | 协作对象 |
|---|---|---|---|
| `Main` | 控制台程序入口，创建 `Game` 并启动控制台循环 | 无 | `Game` |
| `GuiMain` | 图形程序入口，在事件分派线程中创建并显示窗口 | 无 | `GameFrame` |
| `GameFrame` | 展示房间图标与描述、出口、物品、背包与负重，通过按钮提交命令、刷新界面并以弹窗显示结果 | `game`、`output`、房间与玩家状态显示组件、`roomIcons`、`itemIcons` | `Game`、`SwingGameOutput`、`Room`、`Player`、`Item`、`ImageIcon` |
| `Game` | 构建地图与物品、运行主循环、处理命令、向界面提供只读查询入口 | `output`、`parser`、`player`、`rooms`、`random`、`handlers` | `Parser`、`Player`、`CommandHandler`、`GameOutput`、`Room` |
| `GameOutput` | 定义游戏文本输出契约 | 无 | 无 |
| `ConsoleOutput` | 把游戏文本写到当前标准输出 | 无 | `System.out` |
| `SwingGameOutput` | 缓冲游戏文本并在需要时通过 Swing 弹窗显示 | `parent`、`messageBuffer` | `Component`、`StringBuilder`、`JOptionPane` |
| `CommandHandler` | 命令处理的统一契约，每条命令一个实现 | 无 | `Command` |
| `Parser` | 读取控制台输入或解析传入的一行文本，切分词语并构造 `Command` | `commands`、`reader` | `CommandWords`、`Command`、`GameOutput` |
| `CommandWords` | 保存合法命令词，检验用户输入是否为命令 | `validCommands` | 无 |
| `Command` | 承载一条命令的两个词，提供判定方法 | `commandWord`、`secondWord` | 无 |
| `Player` | 保存玩家姓名、所在房间、随身物品、负重上限与走过的房间历史 | `name`、`currentRoom`、`items`、`maxWeight`、`history` | `Room`、`Item` |
| `Room` | 保存房间描述、出口表、房内物品与传输标记 | `description`、`exits`、`items`、`transfer` | `Room`（自关联）、`Item` |
| `Item` | 保存物品名、描述与重量 | `name`、`description`、`weight` | 无 |

### 2.4 命令执行链路

拿玩家敲入 `go east` 来说，整个调用过程是这样的。

| 步 | 位置 | 发生了什么 | 状态变化 |
|---|---|---|---|
| 1 | `Parser.getCommand()` | 输出提示符 `>` 和一个空格，用 `reader.nextLine()` 读取一行并交给 `parseLine()`；`parseLine()` 按空白切分该行，得到 `word1="go"`、`word2="east"` | 无 |
| 2 | `CommandWords.isCommand("go")` | 到词表里查 `go`，命中返回 `true` | 无 |
| 3 | `Parser.parseLine()` | `new Command("go", "east")` 并返回给 `getCommand()` | 新建 `Command` 实例 |
| 4 | `Game.processCommand()` | `isUnknown()` 返回 `false`；拿 `commandWord` 去 `handlers` 取处理者，得到 `go` 那一条匿名实现 | 无 |
| 5 | `Game.goRoom()` | `hasSecondWord()` 为 `true`，取 `direction="east"`；`player.getCurrentRoom().getExit("east")` 返回剧场 | 局部变量 `nextRoom` 指向剧场 |
| 6 | `Game.goRoom()` | `player.setCurrentRoom(nextRoom)`，经 `GameOutput` 输出新房间的 `getLongDescription()` | `Player.currentRoom` 变更 |

图形界面提交命令时从 `GameFrame` 的出口按钮、物品按钮或快捷按钮进入 `Game.handleCommandLine()`，该方法调用 `Parser.parseLine()` 后再进入同一个 `processCommand()`，所以界面纯按钮交互和命令行共用命令分发与状态变化。`take` 这类命令的链路比 `go` 长一层，多出物品归属的转移：`Room.getItem()` 取出、`Player.addItem()` 判断是否超重放入、`Room.removeItem()` 从房间删掉，三步顺序不能颠倒，先放背包再删房间，中途失败时物品仍在原地。

### 2.5 房间地图

![房间方位图](docs/room-map.svg)

图中的方位和 `go` 命令的方向是一一对应的，`outside` 往东是 `theater`，往西是 `pub`，往南是 `lab`，从 `lab` 再往东才到 `office`，往北则是 `portal`，每个房间当前可用的出口都标在框里。

整张地图一共六个房间、十一条有向出口，`outside` 处在枢纽的位置上，`lab` 和 `office` 连成了一条支线，`portal` 挂在 `outside` 北侧。这些数据全都硬编码在 `Game.createRooms()` 里面。房间里的物品有四件固定，`outside` 一张校园地图，`lab` 一把钥匙和一台 800g 的旧服务器，最后这件刻意超过 500g 的负重上限，用来观察拾取被拒绝时的提示；另有一块魔法饼干每局随机放在 `theater`、`pub`、`lab`、`office` 四个房间之一，对应任务要求里的“随机增加一个 magic cookie”。

`portal` 是带传输功能的房间，玩家从 `outside` 往北踏进去就会被随机送走。

### 2.6 设计缺陷分析

读代码的过程中记下了下面几个问题：

**D1 用 null 编码非法命令。** 校验没通过的时候，`Parser` 会返回 `new Command(null, word2)`，`Command.isUnknown()` 再拿 `commandWord == null` 去判断，等于用一个特殊值来表示命令不存在，调用方就得时刻记着判空，一旦漏掉，`equals` 那一行就会抛异常；命令越加越多，这个问题也会被放得越大。

**D2 输出职责散落在业务类中。** `Game.printHelp()`、`Room.getLongDescription()`、`CommandWords.showAll()` 这三处都在直接调 `System.out.print`，显示格式跟业务逻辑绑死在一起，如果要换一种输出方式，无论是做成图形界面还是走网络传输，都得同时动好几个类。

**D3 `processCommand()` 的 if 链。** 每多一个命令，就得往这个方法里再插一个 `else if` 分支，眼下只有三条命令还看不出问题，如果有其他命令，都加进来，方法体会迅速膨胀，而且每条命令的执行逻辑还得另写一个方法，可扩展性差，违反开闭原则。

**D4 地图数据硬编码。** 房间怎么建、出口怎么连，二十来行全堆在 `Game.createRooms()` 里，想调整地图就得改代码再重新编译，没法用配置的方式描述出来。

**D5 出口显示顺序不可控。** `Room.getExitString()` 遍历的是 `HashMap.keySet()`，打印出来的顺序由哈希桶的分布决定，跟方向本身没有关系，现在显示成 `east south west` 只能算碰巧，出口一增一减，已有方向的先后就可能被重排。

**D6 `help` 文本与命令词表分离。** 命令词放在 `CommandWords` 里维护，`help` 的引导语却写在 `Game.printHelp()` 里，两边得同步着改；新增命令时要是忘了动 `Game`，帮助信息就跟实际能用的命令对不上了。

## 三、设计改进与功能扩充

每一项改进都按问题、方案、实现、验证这四段来记，七项改动分别对应独立分支和合并记录，图形界面在 `feature/gui` 分支上完成，合并请求为 PR #7。

### 3.1 重构：命令分派改为可扩展结构

- 问题：见 D1、D3，命令靠字符串比较来分派，每加一个新命令都得去动 `processCommand()`。
- 方案：比较过三条路线。一条是把 `Command` 改成抽象类、由 `GoCommand` 之类的子类实现 `execute()`，这最接近命令模式的教科书形态，代价是 `Parser` 必须知道该造哪个子类，还得再引入一层工厂，改动面直接压到刚标注完的两个类上；另一条是给每条命令写独立处理器类，好处是职责最单一，问题是处理器要调 `goRoom()`、`printHelp()` 这些私有方法，只能把 `Game` 的内部方法改成包级可见，等于扩大公开面。最后选的是映射表加函数式接口，把“选哪个处理者”交给 `Map`，把“怎么处理”留给已有的方法，改动集中在一个类里，并且顺手把 `void` 与 `boolean` 混用的返回值统一成了 `boolean`。
- 实现：新增 `CommandHandler` 接口，只声明 `boolean execute(Command)`；`Game` 里维护 `Map<String, CommandHandler> handlers`，三条命令各写一个匿名内部类实现；`processCommand()` 从 21 行缩到 12 行，先判未知命令，再查表，查不到时按未知命令处理，查到就调 `execute()`。另有 `registerCommand()` 把命令词同时写进分派表和词表，两处只有一个写入点。
- 验证：九条场景（`help`、`go` 四方向、`go` 无方向、未知命令、`quit now`、`quit`）的输入输出与重构前逐字比对，除 `help` 打印的命令词变多之外没有任何差异。最实质的验收在第四点：后来新增 `look`、`take`、`drop`、`items`、`eat` 五条命令时，`processCommand()` 一行都没有改。

### 3.2 扩充：引入 Player 类

- 问题：`currentRoom` 一直由 `Game` 拿着，玩家的位置、随身带着的东西这些状态没有明确的归属，物件系统一旦动手，`Game` 会同时管地图、管流程、管背包。
- 方案：把玩家的数据整体挪进 `Player`，包括姓名、所在房间、随身物品和负重上限，`Game` 只保留一个 `Player` 引用。这样位置与物品的归属都落在玩家身上，与“谁的背包归谁管”的直觉一致；`Game` 退回到流程控制与命令分发的角色。
- 实现：`Player` 共十三个方法，位置的读写是 `getCurrentRoom()` 与 `setCurrentRoom()`，背包用 `Map<String, Item>` 按名查找，负重判断拆成两步：`canCarry()` 只算“加上这件会不会超”，`addItem()` 在其基础上真正放入并返回成功与否。`createRooms()` 改为返回起始房间，构造函数里用 `new Player("玩家", startRoom)` 创建玩家。
- 验证：移动逻辑的行为没有变化，九条场景回归中所有 `go` 相关输出与原版一致；负重判断在 `take` 场景里验过，50g 的背包加 800g 的服务器被拒绝，提示里带当前总重与上限。

### 3.3 扩充：房间物件与拾取丢弃

- 问题：房间目前只能被走过去，没法承载任何可以交互的内容，玩家除了移动没有别的事可做。
- 方案：`Item` 只保留名字、描述、重量三个字段，重量用克做单位便于累加；房间与玩家各自持有一张按名字索引的物品表，同名物品只允许一件，代价是同名物品无法叠放多个，换来的是 `take` 与 `drop` 都能 O(1) 定位。负重上限定在 500g，魔法饼干吃掉后加 200g。命令侧新增五条：`look` 看房间，`take` 取，`drop` 放（`drop all` 一次放完），`items` 同时列房间与背包，`eat cookie` 提升上限。
- 实现：`Room` 加六个方法支撑增删查，`getItemString()` 负责拼一行物品清单，空房间返回 `There is nothing here.`；`Game` 里五条命令各一个方法，`take` 的顺序是“查房间有 → 试放入背包 → 成功后从房间删除”，中途失败物品留在原地，不会凭空消失。地图上放了四件固定物品，其中机房那台 800g 的服务器故意超过上限，用来验证拒绝逻辑；魔法饼干每局在 `theater`、`pub`、`lab`、`office` 四个房间里随机挑一间放一块。
- 验证：手工跑了一遍完整场景，覆盖取物、超重拒绝、放回全部、吃饼干提升上限后继续取物。物品守恒也核过，`take` 之后房间少一件、背包多一件，`drop` 之后正好相反，`items` 报出的两处总重与逐件相加一致。对应单元测试见第四章 4.2 里 `GameTest` 的 `takeMovesItemFromRoomToPlayer` 与 `overweightItemIsRefusedWithCurrentLoad` 两条。

### 3.4 扩充：back 命令

- 问题：玩家只能往前走，走错了退不回来，而且没有线索显示自己是从哪条路来的。
- 方案：README 的候选清单把回退分成两条，一条是“回上一个房间”，一条是“反复 back 逐层退回起点”。后一条是前一条的严格超集，多出来的代价只是一个栈，所以直接按逐层回退做。历史栈放在 `Player` 里而不是 `Game` 里，理由与位置状态一致：谁在走，谁记路。入栈时机选在移动成功之后，走错方向（`There is no door!`）不记历史，否则回退会退到一个根本没去过的房间。
- 实现：`Player` 加一个 `Deque<Room>` 字段，`ArrayDeque` 实现，`rememberRoom()` 压栈、`stepBack()` 弹栈并改写当前位置，栈空时返回 null；`goRoom()` 在 `setCurrentRoom()` 之前多调一次 `rememberRoom()`；`Game` 注册 `back` 命令，`goBack()` 根据 `stepBack()` 的返回值决定是打印新房间还是提示 `You can't go back any further.`。
- 验证：手工跑了一遍 `outside → lab → office → back → back → back`，两次回退依次落回机房与主入口，第三次给出提示且位置不变。单元测试补了五个用例，覆盖单步回退、逐层退到起点、起点再退、走错方向不污染历史、以及 `Player` 层面栈空返回 null，全部通过。

### 3.5 扩充：传输房间

- 问题：地图只有房间与出口，走法完全可预测，没有任何意外，探索的动力不足。
- 方案：给 `Room` 加一个布尔标记表示这间房有没有传输功能，不新开子类。传输房间除了“进去就被送走”之外和普通房间没有区别，为它单开一个类要牵动构造、类图和调用方，收益不成比例。目的地从除传输房间与刚离开的房间之外的所有房间里随机挑：排除传输房间是避免传完仍站在原地，排除刚离开的房间是避免传回原地、看起来像什么都没发生。同一批改动里把魔法饼干从固定两处改成每局随机放一间。
- 实现：`Room` 增加 `transfer` 字段与重载构造函数 `Room(String, boolean)`，新增 `isTransfer()`；`createRooms()` 多建一个 `portal` 房间，挂在 `outside` 的 north 出口上，六个房间同时收进 `List<Room> rooms`；`goRoom()` 判断 `nextRoom.isTransfer()`，是就走 `teleport()`，打印提示语后随机挑目的地。`teleport()` 沿用 `goRoom()` 已经压入的那条历史，所以传送之后 `back` 回到的是进传输房间之前的房间，不是 `portal` 本身。
- 验证：`go north` 三次，三次落在不同房间，输出都以 `A strange force sweeps you away...` 开头，从未停在 `portal`，`back` 能回到 `outside`。单元测试补三个用例：传输标记存取、进入即传送且不停留、传送后 `back` 回原处，全部通过。随机性没有写成断言，目的地本来就随机，断言具体房间等于给测试埋雷，分布靠多次手工运行确认。

### 3.6 扩充：图形界面

- 问题：对应 2.6 中的 D2，原游戏只有基于 `System.in` 和 `System.out` 的控制台循环，`Parser.getCommand()` 会阻塞等待输入，`Game` 与 `CommandWords` 又直接向控制台写文本，玩家看不到独立的房间、出口、物品、背包和负重区域，单独加一个窗口也接不进现有的输入输出，所以界面改造前需要先把输入解析和文本输出从控制台里拆出来。
- 方案：图形界面继续使用 JDK 自带的 Swing 与 AWT，不引入 JavaFX、FlatLaf 等额外依赖，`pom.xml` 和控制台入口 `Main` 都保持原样；`Parser` 保留原有的阻塞读取方法并新增 `parseLine(String)`，`CommandWords` 的命令列表也通过 `GameOutput` 输出，`Game` 改为依赖 `GameOutput` 接口并增加接收输出实现的构造器、`handleCommandLine(String)` 以及当前房间和玩家的只读查询入口，
  Swing 窗口在事件分派线程中同步执行命令，每次命令后通过房间和玩家的公开查询结果重新生成房间描述、出口按钮、房间物品、背包和负重，界面外观统一使用 Nimbus 与中文可读的 14 号字体并保留系统外观和 `SansSerif` 回退，浅蓝灰窗口背景、白色卡片、蓝色重点按钮、深灰正文和浅灰次要文字共同组成固定配色，
  顶部标题栏显示游戏名与当前房间，中部用左右两张卡片分别展示当前房间和玩家背包与负重，卡片下方是一条操作栏，左侧放置四个快捷按钮、右侧放置退出按钮，全部操作通过按钮完成，命令产生的文字由 `SwingGameOutput` 缓冲后在操作完成后通过提示弹窗显示，启动时直接展示初始房间状态而不输出欢迎长文本。
- 实现：新增 `GameOutput` 接口和直接访问当前 `System.out` 的 `ConsoleOutput`，无参 `Game` 构造器委托给 `ConsoleOutput`，控制台文本输出保持原样；新增 `SwingGameOutput` 实现，构造时接收 `GameFrame` 作为父组件，`println(String)` 只把一行文本追加到 `StringBuilder` 缓冲，`showAndClear(String)` 在缓冲区非空时取出文本并清空缓冲区，再通过 `JOptionPane.showMessageDialog(parent, text, "提示", JOptionPane.INFORMATION_MESSAGE)` 弹出提示，缓冲区为空时直接返回、不打开空弹窗；
  `Parser.getCommand()` 继续输出提示符并读取标准输入，切词、校验和构造命令全部放入 `parseLine()`；`Game` 增加 `handleCommandLine()`、`getCurrentRoom()` 与 `getPlayer()`，`Room` 增加返回副本的 `getExitDirections()`；
  `GuiMain` 在创建窗口前设置 Nimbus 外观并遍历界面默认值统一字体，优先选择 Microsoft YaHei，当前环境没有该字体时回退到 `SansSerif`；`GameFrame` 构造时先创建 `SwingGameOutput` 并传给 `Game`，启动时不输出欢迎长文本，窗口用浅蓝灰背景、白色带标题卡片和统一留白组织布局，
  房间卡片左侧放 84×84 的图标框、右侧显示房间描述，图标按房间描述对应 `docs/assets/room-*.png` 六张图，房间与背包的物品行在名称前显示 22 像素图标（map、key、server、cookie 各一张），这些 PNG 是 Twemoji 的扁平图标（CC-BY 4.0），由 `loadRoomIcons()` 与 `loadItemIcons()` 一次读入并缩放到显示尺寸，来源与版权说明记录在 `docs/assets/README.md`，文件缺失时图标为空、界面照常运行；
  出口按钮固定按北、东、南、西排列并显示“北 north”“东 east”“南 south”“西 west”这类中文加方向文字，未知方向保持原文，房间物品区为每件物品生成物品说明和“拿取”按钮，背包区为每件物品生成物品说明和“放下”按钮，持有 cookie 时额外生成“吃掉”按钮，空列表显示“无”，背包底部固定提供“全部放下”按钮，卡片下方的操作栏放置“帮助 help”“环顾 look”“物品 items”“返回 back”四个快捷按钮和右侧“退出”按钮；
  物品名通过现有 `Room.getItems()` 与 `Player.getItems()` 读取后存入 `final` 局部变量并传入匿名 `ActionListener`，所有出口按钮、物品按钮、快捷按钮和退出按钮都统一调用 `submitCommand()`，`submitCommand()` 先调用 `game.handleCommandLine(line)`，返回退出时直接关闭窗口，否则先刷新房间描述、房间图标、出口按钮、房间物品、背包和负重，再调用 `output.showAndClear("提示")` 弹窗显示本轮文字，成功、超重、空背包、无法回退和命令错误等提示都通过同一流程呈现，窗口关闭按钮使用 `EXIT_ON_CLOSE`，本阶段仍没有加入音频、动画、存档或网络功能。
- 验证：`mvn test` 共运行八个测试类四十九个用例，全部通过；用 `.github/linters/sun_checks.xml` 对 `src` 与 `test` 下全部 Java 文件运行 Checkstyle 为 0 违规；实际编译并启动 `GuiMain` 后进程保持运行且标准错误为空，通过 Swing 组件树确认窗口中没有 `JTextField`、发送按钮和 `JScrollPane`，只剩一个显示房间描述的 `JTextArea`，启动时也没有欢迎长文本和初始弹窗；
  通过真实按钮驱动验证了拿取地图、放下全部物品、空背包再次全部放下、物品与房间查看、帮助、起点返回提示、向东移动与返回、进入机房后拿取服务器触发的超重提示以及退出按钮关闭窗口，弹窗标题均为“提示”，空缓冲区和退出操作不打开空弹窗，并确认 `760 × 540` 最小尺寸下两张卡片宽度足够且四个出口按钮保持同一行、操作栏位于卡片下方；`docs/assets` 下十张图标按相对路径读入并缩放到显示尺寸，所有按钮操作后的房间描述、出口按钮、房间物品、背包和负重均同步。

## 四、单元测试

### 4.1 框架与目录

- 构建工具：Maven 3.9.16，配置文件 `pom.xml` 放在仓库根目录，编译目标 Java 17（本机 JDK 21）。
- 测试框架：JUnit 5，依赖 `junit-jupiter` 5.9.2。
- 测试源码目录：`test/cn/edu/whut/sept/zuul/`。

### 4.2 用例清单

共八个测试类四十九个用例，全部通过。

| 测试类 | 用例 | 验证点 | 结果 |
|---|---|---|---|
| `CommandTest` | `oneWordCommandHasNoSecondWord` | 只给一个词时 `hasSecondWord()` 为 false | 通过 |
| `CommandTest` | `nullCommandWordIsUnknown` | 命令词为 null 时 `isUnknown()` 为 true | 通过 |
| `CommandTest` | `bothWordsAreStored` | 两个词都能原样取回 | 通过 |
| `CommandWordsTest` | `initialCommandsAreRecognised` | 初始登记的三条命令都能识别 | 通过 |
| `CommandWordsTest` | `unknownWordIsRejected` | 未登记的词返回 false | 通过 |
| `CommandWordsTest` | `nullIsRejectedWithoutException` | 传入 null 返回 false，不抛异常 | 通过 |
| `CommandWordsTest` | `addedCommandIsRecognised` | `addCommandWord()` 之后新词可用，重复添加无副作用 | 通过 |
| `ItemTest` | `fieldsAreStoredAsGiven` | 三个字段原样取回 | 通过 |
| `ItemTest` | `longDescriptionIsFormattedFromFields` | 长描述形如 `名字 (描述, 重量g)` | 通过 |
| `RoomTest` | `exitCanBeRetrievedByDirection` | 设置出口后按方向取回同一房间 | 通过 |
| `RoomTest` | `missingExitReturnsNull` | 不存在的方向返回 null | 通过 |
| `RoomTest` | `emptyRoomSaysNothingHere` | 空房间输出固定提示语，总重 0 | 通过 |
| `RoomTest` | `itemCanBeAddedAndRemoved` | 放入、查到、取走，取走后不再存在 | 通过 |
| `RoomTest` | `totalWeightSumsAllItems` | 多件物品总重等于各自重量之和 | 通过 |
| `RoomTest` | `getItemsReturnsCopy` | 清空返回的物品表不影响房间 | 通过 |
| `PlayerTest` | `initialStateIsEmpty` | 初始位置、空背包、上限 500 克 | 通过 |
| `PlayerTest` | `lightItemCanBeCarried` | 放得下时返回 true，总重增加 | 通过 |
| `PlayerTest` | `overweightItemIsRejected` | 超重时返回 false，背包与总重不变 | 通过 |
| `PlayerTest` | `removingMissingItemReturnsNull` | 取不存在的物品返回 null | 通过 |
| `PlayerTest` | `increasedCapacityAllowsHeavierLoad` | 上限提高后原本超重的物品可放入 | 通过 |
| `PlayerTest` | `getItemsReturnsCopy` | 清空返回的物品表不影响玩家 | 通过 |
| `GameTest` | `unknownCommandIsRejected` | 未知命令返回 false 并打印提示 | 通过 |
| `GameTest` | `quitWithoutArgumentEndsGame` | `quit` 无参数时要求结束游戏 | 通过 |
| `GameTest` | `quitWithArgumentDoesNotEndGame` | `quit now` 不退出，提示 `Quit what?` | 通过 |
| `GameTest` | `goEastMovesPlayerToTheater` | `go east` 之后再 `look` 位置变为剧场 | 通过 |
| `GameTest` | `helpListsAllRegisteredCommands` | `help` 列出分派表里的全部命令词 | 通过 |
| `GameTest` | `takeMovesItemFromRoomToPlayer` | `take map` 后 `items` 显示 50g 负重 | 通过 |
| `GameTest` | `overweightItemIsRefusedWithCurrentLoad` | 拾取 800g 服务器被拒，提示当前负重 | 通过 |
| `PlayerTest` | `stepBackReturnsToRememberedRoom` | 记下离开的房间后 `stepBack` 回到该房间并清空记录 | 通过 |
| `PlayerTest` | `stepBackWithoutHistoryReturnsNull` | 无历史时 `stepBack` 返回 null，位置不变 | 通过 |
| `GameTest` | `backReturnsToPreviousRoom` | `go east` 后 `back` 回到起点 | 通过 |
| `GameTest` | `repeatedBackWalksAllTheWayToStart` | 连续 `back` 逐层退回起点，再退给出提示 | 通过 |
| `GameTest` | `failedMoveDoesNotEnterHistory` | 走错方向不记历史，`back` 仍回到真正的上一站 | 通过 |
| `RoomTest` | `transferFlagIsStored` | 默认房间不带传输功能，显式指定为 true 的才是 | 通过 |
| `GameTest` | `enteringPortalTeleportsAway` | 进入传输房间被随机送走，输出提示语且不停留 | 通过 |
| `GameTest` | `backAfterTeleportReturnsToOrigin` | 传送后 `back` 回到进入前的房间 | 通过 |
| `ConsoleOutputTest` | `printlnUsesCurrentSystemOut` | 输出对象构造后再重定向 `System.out`，文本仍写入当前标准输出 | 通过 |
| `ParserTest` | `oneWordIsParsed` | 单个已登记命令被解析成无第二词的合法命令 | 通过 |
| `ParserTest` | `twoWordsAreParsed` | 两个词分别保存为命令词和第二词 | 通过 |
| `ParserTest` | `extraWordsAreTruncated` | 三个词只保留前两个，第三词被丢弃 | 通过 |
| `ParserTest` | `emptyLineIsUnknown` | 空行与纯空白输入都解析为未知命令且没有第二词 | 通过 |
| `ParserTest` | `unknownCommandIsParsedAsUnknown` | 未登记命令解析为未知命令并保留已经切出的第二词 | 通过 |
| `RoomTest` | `exitDirectionsAreReturnedAsCopy` | 清空返回的出口方向集合不影响房间原有出口 | 通过 |
| `PlayerTest` | `readOnlyAccessorsReflectNameAndCarriedItem` | 姓名、物品存在性、物品表和总重读取结果与当前玩家状态一致 | 通过 |
| `GameTest` | `readOnlyGettersReflectPlayerMovement` | 当前房间和玩家查询结果随 `go east` 更新 | 通过 |
| `GameTest` | `handleCommandLineExecutesMoveAndReturnsFalse` | 输入 `go east` 执行移动、输出房间描述并返回 false | 通过 |
| `GameTest` | `handleCommandLineReturnsTrueForQuit` | 输入无参数 `quit` 返回 true | 通过 |
| `GameTest` | `handleCommandLineHandlesUnknownCommand` | 未登记命令返回 false 并输出未知命令提示 | 通过 |
| `GameTest` | `handleCommandLineRejectsQuitWithArgument` | `quit now` 返回 false 并输出 `Quit what?` | 通过 |

`GameTest` 的断言方式是重定向 `System.out` 收集输出，再对关键文本做 `contains` 判断，`ConsoleOutputTest` 通过先构造输出对象再重定向标准输出来确认实现没有缓存旧的 `System.out`；`ParserTest` 中的 `parseLine()` 不读取标准输入，只验证单行文本的切词、截断和命令词校验；窗口类没有自动化测试，界面行为通过实际启动窗口操作验证。

### 4.3 测试执行结果

执行命令为 `mvn test`，结果为 `BUILD SUCCESS`：

| 测试类 | 用例数 | 失败 | 错误 | 跳过 | 耗时 |
|---|---|---|---|---|---|
| `CommandTest` | 3 | 0 | 0 | 0 | 0.056s |
| `CommandWordsTest` | 4 | 0 | 0 | 0 | 0.008s |
| `ConsoleOutputTest` | 1 | 0 | 0 | 0 | 0.005s |
| `GameTest` | 17 | 0 | 0 | 0 | 0.071s |
| `ItemTest` | 2 | 0 | 0 | 0 | 0.003s |
| `ParserTest` | 5 | 0 | 0 | 0 | 0.010s |
| `PlayerTest` | 9 | 0 | 0 | 0 | 0.010s |
| `RoomTest` | 8 | 0 | 0 | 0 | 0.007s |
| 合计 | 49 | 0 | 0 | 0 | — |

第一次跑时 `PlayerTest.increasedCapacityAllowsHeavierLoad` 失败，原因是用例本身算错了数：上限 500 加 200 得 700，装不下 50+800 的 850，测试断言写成了“应当能装下”。把增量改成 400 后通过，产品代码没有改动。

## 五、编码规范与注释

### 5.1 注释规范

全部源码都按 Javadoc 的规范来标注，包、类、方法、参数和返回值都要覆盖到，模板里 `Game` 类的标注样例可以当作风格上的参照，`@author`、`@version`、`@param`、`@return` 这几类标签统一用上。

### 5.2 采用的规范与取舍

代码规范参照的是 Google Java 编码规范，这也是模板自带工作流在 Java 上真正调用的检查依据：super-linter 对 Java 语言启用的是 checkstyle（默认规则文件为 sun_checks.xml）和 google-java-format 两个工具。

Google 规范里有若干条款与模板既有的排版直接冲突，逐条比较之后按“不改变模板结构与既有排版”的原则做了取舍。

| 条款 | 规范的要求 | 本工程的处理 | 原因 |
|---|---|---|---|
| 块缩进 | 每层增加 2 个空格 | 沿用模板的 4 个空格 | 改缩进会把六个源码文件整体重排，真正的标注工作反而被淹没 |
| 左花括号 | K&R 风格，与语句同行 | 沿用模板的另起一行 | 与上一条同因 |
| 常量字段名 | 全部大写加下划线 | 不再构成冲突 | 命令词表改成了实例字段 `validCommands`，按非常量字段的小驼峰命名，符合规范 |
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

其中行宽与变量声明两条指向的是模板原始代码本身，`LineLength` 报在 `printWelcome()` 那条 88 字符的语句上，`MultipleVariableDeclarations` 报在 `createRooms()` 并列声明五个 Room 的那一行。

所以没有动样例代码，改为给项目配置了一套自定义规则，做法见 5.4。补上两处 `@param` 并调整规则后重新推送（`97dc6f1`），检查通过。

### 5.4 自定义检查规则

super-linter 在 Java 上按 `JAVA_FILE_NAME` 指定的文件名到 `.github/linters/` 目录查找配置，该变量默认值为 `sun_checks.xml`，新增一个同名文件即可整套替换默认规则，不必改动模板提供的工作流。这份配置的取舍分两类。

保留的十一项检查针对代码实质，分三组。导入一组三条：`AvoidStarImport`、`UnusedImports`、`RedundantImport`。空白与行宽一组四条：`FileTabCharacter`、`NewlineAtEndOfFile`、`LineLength`、`RegexpSingleline`，其中列宽上限从 80 放宽到 120，样例里那条 88 字符的语句就不必折行。注释一组四条：`MissingJavadocType`、`JavadocType`、`MissingJavadocMethod`、`JavadocMethod`，负责公共类型与方法必须有注释，且 `@param`、`@return` 不得缺失。

去掉的五条只涉及排版，且与样例工程冲突：`LeftCurly`、`RightCurly`、`FinalParameters`、`WhitespaceAfter`、`NoWhitespaceAfter`。`JavadocStyle` 也没有保留，它要求注释首句以半角句点结尾，而中文注释用句号收尾更自然。

规则改动之后不能只看是否通过，还要确认它真能报错。为此单独写了一份故意违规的源文件做反例，星号导入、类缺注释、方法缺注释、行尾空白四处全部被抓出，说明保留的规则不是空配置。本地用与 super-linter v4.10.0 一致的 checkstyle 10.3.4 对全部源文件跑了一遍，零违规。

## 六、版本管理过程

### 6.1 分支策略

| 分支 | 用途 | 状态 |
|---|---|---|
| `master` | 稳定版本，始终可编译可运行 | 长期保留 |
| `feature/annotate` | Javadoc 标注与结构分析 | 已合并（PR #1） |
| `feature/refactor-command` | 命令分派重构与自定义检查规则 | 已合并（PR #2） |
| `feature/play-items` | Player 类与物件系统 | 已合并（PR #3） |
| `feature/back` | back 命令扩充 | 已合并（PR #5） |
| `feature/test` | 单元测试与构建配置 | 已合并（PR #4） |
| `feature/teleport` | 传输房间与随机放置魔法饼干 | 已合并（PR #6） |
| `feature/gui` | 输入输出解耦与 Swing 图形界面 | 已合并（PR #7） |

各阶段的分支在本地都已删除并合并进 `master`，`feature/gui` 在 PR #7 合并后也从远端删除了。

### 6.2 提交规范

提交信息按类型加简述的格式来写，类型从 `feat`、`fix`、`refactor`、`docs`、`test`、`chore` 里挑一个。

### 6.3 过程记录

前七个阶段按任务顺序切成七段，每段都在独立分支上完成，推送后由 super-linter 检查，通过之后再在 GitHub 上提合并请求，合并方式选 Create a merge commit，这样 `master` 上能留下每次合并的节点，七个合并提交依次是 `efd72e7`、`a0c2aa6`、`f1081fe`、`50babda`、`744e2b6`、`09ddfb3`、`57aa409`。

| 日期 | 阶段 | 分支与 PR | 主要改动 | 检查结果 |
|---|---|---|---|---|
| 12-09 至 12-10 | 代码阅读与标注 | `feature/annotate`，PR #1 | 报告骨架、房间方位图、六个源码文件与 `package-info.java` 的 Javadoc 标注 | 通过 |
| 12-11 至 12-13 | 命令分派重构 | `feature/refactor-command`，PR #2 | `CommandHandler` 接口、`handlers` 映射表、两处缺失的 `@param`、自定义 `sun_checks.xml` | 首次推送 checkstyle 报 35 条、markdownlint 报 4 条，修正后通过 |
| 12-15 | Player 与物件系统 | `feature/play-items`，PR #3 | `Player`、`Item`、`Room` 物品表，新增 `look`、`take`、`drop`、`items`、`eat` 五条命令，报告 3.2 与 3.3 | 通过 |
| 12-15 | 构建与单元测试 | `feature/test`，PR #4 | `pom.xml`、JUnit 5 依赖、六个测试类共 28 个用例，`processCommand()` 降为包级可见，报告第四章 | 通过 |
| 12-17 | back 命令 | `feature/back`，PR #5 | `Player` 历史栈与 `back` 命令，补 5 个用例，报告 3.4 | 通过 |
| 12-18 至 12-19 | 传输房间 | `feature/teleport`，PR #6 | `Room` 传输标记、`portal` 房间与 `teleport()`、魔法饼干随机放置，补 3 个用例，报告 3.5 | 通过 |
| 12-23 至 12-25 | 图形界面 | `feature/gui`，PR #7 | 输出接口解耦、Swing 窗口与房间背包按钮面板、纯按钮交互，测试补至 49 个，报告 3.6 | 本地 checkstyle 报过 1 条未使用导入，删除后通过 |

中间有几次失败和返工值得记下来。仓库刚 fork 出来时 Actions 处于关闭状态，要到 Actions 页面手动启用，工作流才会在每次推送后运行。重构分支第一次推送（`8ca7701`）触发了 35 条 checkstyle 错误，其中只有两条是缺 `@param`，另外 33 条全是 Sun 规则集和模板排版打架，处理办法写在 5.3 与 5.4；紧接着那一笔报告提交又被 markdownlint 拦下，四条错误里有两条是裸链接、一条是代码块没标语言、一条是行内代码里多写了空格，改完（`d3f86d4`）才放行。

测试第一次跑时 `PlayerTest.increasedCapacityAllowsHeavierLoad` 失败，查下来是断言里的数字算错了，改的是用例，产品代码没有动。拆提交的时候还出过一次错，用 `git reset --soft` 回退后忘了把暂存区清空，结果新提交里混进了不属于它的文件，最后回退到上一笔合并提交，用 `--force-with-lease` 重推并重新提了合并请求。

## 七、问题与反思

重构分支刚推上去那次，checkstyle 报了 35 条错，乍看像很多代码写得不合规范，逐条对着源码翻过才明白，真缺东西的只有 `goRoom()` 和 `quit()` 那两个漏写的 `@param`；要是当时图省事照着报错把六个文件重排一遍，标注阶段留下的注释全被格式差异盖住，合并请求里的对比也没法读，可要把检查关了，又等于把工具晾在一边，最后走了换规则这条路，跟代码质量有关的十一项留着，排版相关的六项拿掉。过后才体会到，工具报错得先分清问题出在代码还是规则上，改规则也得有依据，不能把报警当噪音。

3.1 里把 `processCommand()` 的 if 链换成映射表时，当场看到的收益不过是方法从二十一行缩到十二行，成没成还得看后面加命令时用不用回头改它，`look`、`take`、`drop`、`items`、`eat`、`back`、`teleport` 七条命令加进去，每回都是写个处理方法再调一次 `registerCommand()`，分派方法一行都没动过；倒过来想，当初要是选抽象类加子类工厂，`Parser` 和 `CommandWords` 免不了都得跟着改，新增命令的成本反倒更高。

`currentRoom` 写在 `Game` 类里，往 `Player` 里挪时只觉得玩家在哪该归玩家自己管，等做 `back` 才看到好处，历史栈顺着这个想法也放进了 `Player`，再到 `teleport()`，`Player.setCurrentRoom()` 早摆在那儿，`goRoom()` 只多一个判断分支；职责清爽，后面加功能要动的地方就少，要是当初把位置留在 `Game` 里，背包、负重、走过的路、传送目的地迟早全挤进同一个类，`Game` 也真成了什么都管的上帝类。

四十九个用例写下来，最管用的还是 `GameTest` 里那几条把整条命令链串起来的场景，拿 `take` 来说，东西从房间挪进背包后两边一增一减，人眼盯着很容易滑过去，机器跑一遍却骗不了；写用例时自己也犯过一回错，`increasedCapacityAllowsHeavierLoad` 的期望值一开始就算错了，上限提 200 克后是 700 克，装不下 50 克加 800 克那两件，跑红了我还先怀疑代码有问题，查来查去才发现是断言里的数字没算对，改增量成 400 才通过。

测试也有覆盖不到的地方，传送目的地是随机挑的，硬断言落在哪个房间等于给用例埋雷，能断的只有没停在原地、没停在 `portal`、`back` 还能回到进传送门之前那间房这三件事，分布匀不匀只能靠手工多跑几回凭感觉；`GameTest` 那边靠截获标准输出再对文案做包含判断，写起来省事，代价是提示语一改用例就得跟着动，图形界面阶段虽然已经把输出抽到 `GameOutput`，这些旧用例仍保留了原来的输出断言，界面类本身也没有写 Swing 自动化测试，只能通过实际窗口操作验证房间面板、动态出口按钮与刷新结果。

Git 上花的功夫比预想的多，七个阶段各自在分支上推进、分别合并，每段改动都能单独翻出来看、单独退回去；中途拆提交那回，用 `git reset --soft` 退回去后忘了清暂存区，新提交里混进了报告文件，只能退回上一笔合并提交，用 `--force-with-lease` 重推、重新提合并请求。

## 附录 A 编译与运行

```bash
git clone https://github.com/shunnnnn1/world-of-zuul.git
cd world-of-zuul
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out cn.edu.whut.sept.zuul.Main
java -cp out cn.edu.whut.sept.zuul.ui.GuiMain
```

`-encoding UTF-8` 这个参数不能省，源码里带着中文注释和房间描述；编译产物会输出到 `out/` 目录，该目录已经写进 `.gitignore` 排除掉了，末尾两条运行命令分别启动控制台入口和 Swing 图形入口。

## 附录 B 参考资料

- 《c7-样例工程结构基本说明》（第 7 章 类的设计）
- 模板仓库 README：任务要求与功能扩充候选清单
- Javadoc 官方规范、JUnit 5 用户指南
