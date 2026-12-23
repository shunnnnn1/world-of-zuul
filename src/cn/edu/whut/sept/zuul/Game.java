package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /**
     * 游戏文本的输出接口，控制台和图形界面通过不同实现接入。
     */
    private final GameOutput output;

    /**
     * 输入解析器，负责从控制台读取一行输入并解析成命令对象。
     */
    private Parser parser;

    /**
     * 玩家对象，保存玩家当前所在的房间与随身物品。
     * 位置状态从本类移到 Player 之后，Game 只负责流程控制。
     */
    private Player player;

    /**
     * 全部房间，供传输房间随机挑选目的地。
     * 建图时由 createRooms() 填入，顺序与房间创建顺序一致。
     */
    private final List<Room> rooms;

    /**
     * 随机源，传输房间挑目的地与魔法饼干挑房间都用它。
     * 单独成字段便于测试时用固定种子替换。
     */
    private Random random;

    /**
     * 命令分派表，键是命令词，值是该命令对应的处理者。
     * 新增一条命令时只需要调用一次 registerCommand()，processCommand() 不必改动。
     */
    private final Map<String, CommandHandler> handlers;

    /**
     * 创建使用控制台输出的游戏。
     */
    public Game()
    {
        this(new ConsoleOutput());
    }

    /**
     * 创建游戏并初始化房间、玩家、解析器与命令分派表.
     * @param output 游戏文本的输出接口
     */
    public Game(GameOutput output)
    {
        this.output = output;
        rooms = new ArrayList<>();
        random = new Random();

        Room startRoom = createRooms();
        parser = new Parser();
        player = new Player("玩家", startRoom);

        handlers = new HashMap<>();

        registerCommand("help", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                printHelp();
                return false;
            }
        });

        registerCommand("go", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                goRoom(command);
                return false;
            }
        });

        registerCommand("look", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                look();
                return false;
            }
        });

        registerCommand("take", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                takeItem(command);
                return false;
            }
        });

        registerCommand("drop", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                dropItem(command);
                return false;
            }
        });

        registerCommand("items", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                showItems();
                return false;
            }
        });

        registerCommand("eat", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                eatCookie(command);
                return false;
            }
        });

        registerCommand("back", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                goBack();
                return false;
            }
        });

        registerCommand("quit", new CommandHandler()
        {
            @Override
            public boolean execute(Command command)
            {
                return quit(command);
            }
        });
    }

    /**
     * 注册一条命令，同时写入分派表与命令词表。
     * 两处只在这一个方法里写入，新增命令不必记得改第二个地方。
     * @param word 命令词
     * @param handler 该命令的处理者
     */
    private void registerCommand(String word, CommandHandler handler)
    {
        handlers.put(word, handler);
        parser.addCommandWord(word);
    }

    /**
     * 创建所有房间对象、放置物品并连接出口用以构建迷宫.
     * 地图上除了五个普通房间，还有一间带传输功能的房间，从主入口往北进去，
     * 玩家一踏入就会被随机送到别处。
     * @return 游戏的起始房间，玩家从这里出发
     */
    private Room createRooms()
    {
        Room outside, theater, pub, lab, office, portal;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        portal = new Room("in a room of swirling mist", true);

        rooms.add(outside);
        rooms.add(theater);
        rooms.add(pub);
        rooms.add(lab);
        rooms.add(office);
        rooms.add(portal);

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        outside.setExit("north", portal);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        portal.setExit("south", outside);

        // put items into the rooms
        outside.addItem(new Item("map", "a campus map", 50));
        lab.addItem(new Item("key", "a small brass key", 30));
        lab.addItem(new Item("server", "an old server", 800));

        // the magic cookie appears in one random room each game
        Room[] cookieRooms = {theater, pub, lab, office};
        cookieRooms[random.nextInt(cookieRooms.length)]
                .addItem(new Item("cookie", "a magic cookie", 100));

        return outside;
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        output.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    public void printWelcome()
    {
        output.println("");
        output.println("Welcome to the World of Zuul!");
        output.println("World of Zuul is a new, incredibly boring adventure game.");
        output.println("Type 'help' if you need help.");
        output.println("");
        output.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 解析并执行用户输入的一行命令。
     * @param line 用户输入的一行原始文本
     * @return 命令要求结束游戏时返回 true，否则返回 false
     */
    public boolean handleCommandLine(String line)
    {
        Command command = parser.parseLine(line);
        return processCommand(command);
    }

    /**
     * 获取玩家当前所在的房间。
     * @return 玩家当前所在的房间
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 获取玩家对象，供界面读取位置、背包与负重信息。
     * @return 当前玩家对象
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 执行用户输入的游戏指令.
     * 分派不再依赖 if 链，而是拿命令词到分派表里取对应的处理者，
     * 因此新增命令时只需往表中注册，本方法保持不变.
     * 本方法降为包级可见，供同包的测试类直接调用，不再经由 play() 喂标准输入。
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            output.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = handlers.get(command.getCommandWord());
        if(handler == null) {
            // 命令词已登记在词表中却没有对应处理者，说明注册被遗漏了
            output.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(command);
    }

    // implementations of user commands:

    /**
     * 执行help指令，输出游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        output.println("You are lost. You are alone. You wander");
        output.println("around at the university.");
        output.println("");
        output.println("Your command words are:");
        parser.showCommands(output);
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     * @param command 待执行的go指令，第二词是要去的方向名
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            output.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            output.println("There is no door!");
        }
        else {
            player.rememberRoom(player.getCurrentRoom());
            if(nextRoom.isTransfer()) {
                teleport();
            }
            else {
                player.setCurrentRoom(nextRoom);
                output.println(nextRoom.getLongDescription());
            }
        }
    }

    /**
     * 把玩家随机传送到一个普通房间.
     * 目的地从除传输房间与刚离开的房间之外的全部房间里挑，
     * 避免传回原地，也避免玩家停在传输房间里。
     */
    private void teleport()
    {
        output.println("A strange force sweeps you away...");

        List<Room> candidates = new ArrayList<>(rooms);
        candidates.removeIf(room -> room.isTransfer() || room == player.getCurrentRoom());
        Room destination = candidates.get(random.nextInt(candidates.size()));

        player.setCurrentRoom(destination);
        output.println(destination.getLongDescription());
    }

    /**
     * 执行look指令，输出当前房间的描述、出口以及房间内的物品.
     */
    private void look()
    {
        output.println(player.getCurrentRoom().getLongDescription());
        output.println(player.getCurrentRoom().getItemString());
    }

    /**
     * 执行take指令，把房间里的指定物品放进背包.
     * 没写物品名、房间没有该物品、超过负重上限三种情况分别给出提示，
     * 只有真正放进背包之后才把物品从房间移除.
     * @param command 待执行的take指令，第二词是要拾取的物品名
     */
    private void takeItem(Command command)
    {
        if(!command.hasSecondWord()) {
            output.println("Take what?");
            return;
        }

        String itemName = command.getSecondWord();
        Room room = player.getCurrentRoom();

        if(!room.hasItem(itemName)) {
            output.println("There is no " + itemName + " here.");
            return;
        }

        Item item = room.getItem(itemName);
        if(!player.addItem(item)) {
            output.println("That is too heavy. You are carrying "
                    + player.getTotalWeight() + "g of " + player.getMaxWeight() + "g.");
            return;
        }

        room.removeItem(itemName);
        output.println("You take the " + itemName + ".");
    }

    /**
     * 执行drop指令，把背包里的物品放回当前房间.
     * 第二词写 all 时一次丢弃全部物品.
     * @param command 待执行的drop指令，第二词是要丢弃的物品名或 all
     */
    private void dropItem(Command command)
    {
        if(!command.hasSecondWord()) {
            output.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        if(itemName.equals("all")) {
            dropAllItems();
            return;
        }

        Item item = player.removeItem(itemName);
        if(item == null) {
            output.println("You don't have that.");
            return;
        }

        player.getCurrentRoom().addItem(item);
        output.println("You drop the " + itemName + ".");
    }

    /**
     * 把背包里的物品一次全部放回当前房间.
     * 遍历的是背包的副本，边遍历边移除不会打乱集合。
     */
    private void dropAllItems()
    {
        Map<String, Item> carried = player.getItems();
        if(carried.isEmpty()) {
            output.println("You are not carrying anything.");
            return;
        }

        for(Item item : carried.values()) {
            player.removeItem(item.getName());
            player.getCurrentRoom().addItem(item);
        }
        output.println("You drop everything you are carrying.");
    }

    /**
     * 执行items指令，输出当前房间内的物品与总重量，
     * 以及玩家随身携带的物品与总重量.
     */
    private void showItems()
    {
        Room room = player.getCurrentRoom();

        output.println("In this room:");
        output.println("  " + room.getItemString());
        output.println("  Total weight: " + room.getTotalWeight() + "g.");

        output.println("You are carrying:");
        if(player.isCarryingNothing()) {
            output.println("  nothing.");
        }
        else {
            for(Item item : player.getItems().values()) {
                output.println("  " + item.getLongDescription());
            }
        }
        output.println("  Total weight: " + player.getTotalWeight()
                + "g of " + player.getMaxWeight() + "g.");
    }

    /**
     * 执行eat指令，吃掉背包里的魔法饼干并提高负重上限.
     * 只有物品名是 cookie 时才生效。
     * @param command 待执行的eat指令，第二词应当是 cookie
     */
    private void eatCookie(Command command)
    {
        if(!command.hasSecondWord()) {
            output.println("Eat what?");
            return;
        }

        String itemName = command.getSecondWord();
        if(!itemName.equals("cookie")) {
            output.println("You can only eat a cookie.");
            return;
        }

        if(!player.hasItem("cookie")) {
            output.println("You don't have a cookie.");
            return;
        }

        player.removeItem("cookie");
        player.increaseMaxWeight(200);
        output.println("You eat the cookie. You feel stronger.");
        output.println("Your carrying capacity is now " + player.getMaxWeight() + "g.");
    }

    /**
     * 执行back指令，把玩家带回上一个房间.
     * 连续使用可以逐层退到起点，退无可退时给出提示.
     */
    private void goBack()
    {
        Room previous = player.stepBack();
        if(previous == null) {
            output.println("You can't go back any further.");
            return;
        }
        output.println(previous.getLongDescription());
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     * @param command 待执行的quit指令，若带了第二词则不会退出
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            output.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
