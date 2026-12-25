package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 Game 的命令分派与几条命令的实际效果。
 * 通过重定向 System.out 收集输出，再对关键文本做断言。
 * @author  程子顺
 * @version 1.0
 */
class GameTest
{
    private PrintStream originalOut;

    private ByteArrayOutputStream captured;

    /**
     * 每个用例开始前接管标准输出。
     */
    @BeforeEach
    void redirectOut()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    /**
     * 每个用例结束后恢复标准输出。
     */
    @AfterEach
    void restoreOut()
    {
        System.setOut(originalOut);
    }

    /**
     * 取出目前捕获到的全部输出。
     * @return 控制台文本
     */
    private String transcript()
    {
        return captured.toString(StandardCharsets.UTF_8);
    }

    /**
     * 命令词为 null 时按未知命令处理，返回 false 并打印提示。
     */
    @Test
    void unknownCommandIsRejected()
    {
        Game game = new Game();

        boolean wantToQuit = game.processCommand(new Command(null, null));

        assertFalse(wantToQuit);
        assertTrue(transcript().contains("I don't know what you mean..."));
    }

    /**
     * quit 不带第二词时要求结束游戏。
     */
    @Test
    void quitWithoutArgumentEndsGame()
    {
        Game game = new Game();

        boolean wantToQuit = game.processCommand(new Command("quit", null));

        assertTrue(wantToQuit);
    }

    /**
     * quit 带了多余的第二词时不退出，而是反问。
     */
    @Test
    void quitWithArgumentDoesNotEndGame()
    {
        Game game = new Game();

        boolean wantToQuit = game.processCommand(new Command("quit", "now"));

        assertFalse(wantToQuit);
        assertTrue(transcript().contains("Quit what?"));
    }

    /**
     * go east 之后再看一次，位置应当变成剧场。
     */
    @Test
    void goEastMovesPlayerToTheater()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("look", null));

        String output = transcript();
        assertTrue(output.contains("You are in a lecture theater."));
    }

    /**
     * 只读查询方法应当反映玩家移动后的当前房间和玩家状态。
     */
    @Test
    void readOnlyGettersReflectPlayerMovement()
    {
        Game game = new Game();

        assertEquals(
                "outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertTrue(game.getPlayer().isCarryingNothing());

        game.handleCommandLine("go east");

        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        assertEquals(game.getCurrentRoom(), game.getPlayer().getCurrentRoom());
    }

    /**
     * help 会列出全部分派表里的命令词，包括扩充的五条。
     */
    @Test
    void helpListsAllRegisteredCommands()
    {
        Game game = new Game();

        game.processCommand(new Command("help", null));

        String output = transcript();
        assertTrue(output.contains("help"));
        assertTrue(output.contains("take"));
        assertTrue(output.contains("drop"));
        assertTrue(output.contains("items"));
        assertTrue(output.contains("eat"));
        assertTrue(output.contains("back"));
    }

    /**
     * go east 之后再 back，应当回到起点。
     */
    @Test
    void backReturnsToPreviousRoom()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("back", null));
        game.processCommand(new Command("look", null));

        String output = transcript();
        assertTrue(output.contains("You are outside the main entrance of the university."));
    }

    /**
     * 连续 back 能逐层退回起点，退到起点之后继续 back 给出提示。
     */
    @Test
    void repeatedBackWalksAllTheWayToStart()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "south"));
        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("back", null));
        game.processCommand(new Command("back", null));
        game.processCommand(new Command("back", null));

        String output = transcript();
        assertTrue(output.contains("You are in a computing lab."));
        assertTrue(output.contains("You are outside the main entrance of the university."));
        assertTrue(output.contains("You can't go back any further."));
    }

    /**
     * 走进传输房间会被随机送走，输出提示语，且不会停在传输房间本身。
     */
    @Test
    void enteringPortalTeleportsAway()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "north"));

        String output = transcript();
        assertTrue(output.contains("A strange force sweeps you away..."));
        assertFalse(output.contains("swirling mist"));
    }

    /**
     * 被传送之后 back，回到进入传输房间之前的房间。
     */
    @Test
    void backAfterTeleportReturnsToOrigin()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "north"));
        game.processCommand(new Command("back", null));
        game.processCommand(new Command("look", null));

        assertTrue(transcript().contains("You are outside the main entrance of the university."));
    }

    /**
     * 失败移动不应当进入历史，back 仍回到真正的上一站。
     */
    @Test
    void failedMoveDoesNotEnterHistory()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("go", "north"));
        game.processCommand(new Command("back", null));
        game.processCommand(new Command("look", null));

        String output = transcript();
        assertTrue(output.contains("There is no door!"));
        assertTrue(output.contains("You are outside the main entrance of the university."));
    }

    /**
     * take 之后房间少一件、背包多一件，items 能同时看到两边。
     */
    @Test
    void takeMovesItemFromRoomToPlayer()
    {
        Game game = new Game();

        game.processCommand(new Command("take", "map"));
        game.processCommand(new Command("items", null));

        String output = transcript();
        assertTrue(output.contains("You take the map."));
        assertTrue(output.contains("Total weight: 50g of 500g."));
    }

    /**
     * 超重物品被拒绝时不改变两边状态，并给出当前负重。
     */
    @Test
    void overweightItemIsRefusedWithCurrentLoad()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "south"));
        game.processCommand(new Command("take", "server"));

        String output = transcript();
        assertTrue(output.contains("That is too heavy."));
        assertTrue(output.contains("0g of 500g"));
    }

    /**
     * handleCommandLine 应当解析并执行一段命令行文本，再返回命令的执行结果。
     */
    @Test
    void handleCommandLineExecutesMoveAndReturnsFalse()
    {
        Game game = new Game();

        boolean wantToQuit = game.handleCommandLine("go east");

        assertFalse(wantToQuit);
        assertTrue(transcript().contains("You are in a lecture theater."));
    }

    /**
     * 输入不带参数的 quit 时 handleCommandLine 应当返回 true。
     */
    @Test
    void handleCommandLineReturnsTrueForQuit()
    {
        Game game = new Game();

        boolean wantToQuit = game.handleCommandLine("quit");

        assertTrue(wantToQuit);
    }

    /**
     * handleCommandLine 收到未登记命令时应当返回 false 并输出提示。
     */
    @Test
    void handleCommandLineHandlesUnknownCommand()
    {
        Game game = new Game();

        boolean wantToQuit = game.handleCommandLine("dance");

        assertFalse(wantToQuit);
        assertTrue(transcript().contains("I don't know what you mean..."));
    }

    /**
     * quit 带有多余参数时 handleCommandLine 应当返回 false 并输出询问提示。
     */
    @Test
    void handleCommandLineRejectsQuitWithArgument()
    {
        Game game = new Game();

        boolean wantToQuit = game.handleCommandLine("quit now");

        assertFalse(wantToQuit);
        assertTrue(transcript().contains("Quit what?"));
    }
}
