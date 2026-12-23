package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 Player 的背包、负重与位置。
 * @author  程子顺
 * @version 1.0
 */
class PlayerTest
{
    /**
     * 初始状态下玩家在指定房间、背包为空、上限为 500 克。
     */
    @Test
    void initialStateIsEmpty()
    {
        Room room = new Room("outside");
        Player player = new Player("玩家", room);

        assertEquals(room, player.getCurrentRoom());
        assertTrue(player.isCarryingNothing());
        assertEquals(0, player.getTotalWeight());
        assertEquals(500, player.getMaxWeight());
    }

    /**
     * 背包放得下时返回 true，总重相应增加。
     */
    @Test
    void lightItemCanBeCarried()
    {
        Player player = new Player("玩家", new Room("outside"));

        boolean added = player.addItem(new Item("map", "a campus map", 50));

        assertTrue(added);
        assertEquals(50, player.getTotalWeight());
        assertTrue(player.hasItem("map"));
    }

    /**
     * 会超过负重上限的物品放不进去，背包与总重都不变。
     */
    @Test
    void overweightItemIsRejected()
    {
        Player player = new Player("玩家", new Room("outside"));
        player.addItem(new Item("map", "a campus map", 50));

        boolean added = player.addItem(new Item("server", "an old server", 800));

        assertFalse(added);
        assertFalse(player.hasItem("server"));
        assertEquals(50, player.getTotalWeight());
    }

    /**
     * 取走背包里没有的物品返回 null，不抛异常。
     */
    @Test
    void removingMissingItemReturnsNull()
    {
        Player player = new Player("玩家", new Room("outside"));

        assertNull(player.removeItem("cookie"));
    }

    /**
     * 提高上限之后，原本超重的物品可以放进背包。
     * 上限 500 加 400 到 900，50+800 的负重刚好放得下。
     */
    @Test
    void increasedCapacityAllowsHeavierLoad()
    {
        Player player = new Player("玩家", new Room("outside"));
        player.addItem(new Item("map", "a campus map", 50));
        player.increaseMaxWeight(400);

        boolean added = player.addItem(new Item("server", "an old server", 800));

        assertTrue(added);
        assertEquals(900, player.getMaxWeight());
        assertEquals(850, player.getTotalWeight());
    }

    /**
     * 取回的物品表是副本，清空它不影响玩家。
     */
    @Test
    void getItemsReturnsCopy()
    {
        Player player = new Player("玩家", new Room("outside"));
        player.addItem(new Item("map", "a campus map", 50));

        player.getItems().clear();

        assertTrue(player.hasItem("map"));
    }

    /**
     * 记下离开的房间之后，stepBack 回到该房间并清空记录。
     */
    @Test
    void stepBackReturnsToRememberedRoom()
    {
        Room outside = new Room("outside");
        Room theater = new Room("in a lecture theater");
        Player player = new Player("玩家", theater);
        player.rememberRoom(outside);

        Room back = player.stepBack();

        assertEquals(outside, back);
        assertEquals(outside, player.getCurrentRoom());
        assertEquals(0, player.getHistorySize());
    }

    /**
     * 没有可回退的房间时 stepBack 返回 null，位置不变。
     */
    @Test
    void stepBackWithoutHistoryReturnsNull()
    {
        Room outside = new Room("outside");
        Player player = new Player("玩家", outside);

        assertNull(player.stepBack());
        assertEquals(outside, player.getCurrentRoom());
    }

    /**
     * 姓名的读取以及背包中已有物品的查询应当直接反映玩家当前状态。
     */
    @Test
    void readOnlyAccessorsReflectNameAndCarriedItem()
    {
        Player player = new Player("Alice", new Room("outside"));
        Item map = new Item("map", "a campus map", 50);
        player.addItem(map);

        assertEquals("Alice", player.getName());
        assertTrue(player.hasItem("map"));
        assertEquals(map, player.getItems().get("map"));
        assertEquals(50, player.getTotalWeight());
    }
}
