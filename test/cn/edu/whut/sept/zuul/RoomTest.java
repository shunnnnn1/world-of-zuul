package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 Room 的出口与物品管理。
 * @author  程子顺
 * @version 1.0
 */
class RoomTest
{
    /**
     * 设置出口之后按方向能取回同一个房间。
     */
    @Test
    void exitCanBeRetrievedByDirection()
    {
        Room outside = new Room("outside");
        Room theater = new Room("in a lecture theater");
        outside.setExit("east", theater);

        assertEquals(theater, outside.getExit("east"));
    }

    /**
     * 没有设置过的方向返回 null。
     */
    @Test
    void missingExitReturnsNull()
    {
        Room room = new Room("outside");

        assertNull(room.getExit("north"));
    }

    /**
     * 空房间的物品清单是固定的提示语。
     */
    @Test
    void emptyRoomSaysNothingHere()
    {
        Room room = new Room("outside");

        assertEquals("There is nothing here.", room.getItemString());
        assertEquals(0, room.getTotalWeight());
    }

    /**
     * 放入物品后可查到、可取走，取走后不再存在。
     */
    @Test
    void itemCanBeAddedAndRemoved()
    {
        Room room = new Room("in a computing lab");
        Item key = new Item("key", "a small brass key", 30);

        room.addItem(key);

        assertTrue(room.hasItem("key"));
        assertEquals(key, room.getItem("key"));
        assertEquals(30, room.getTotalWeight());

        assertEquals(key, room.removeItem("key"));
        assertFalse(room.hasItem("key"));
    }

    /**
     * 多件物品的总重量等于各自重量之和。
     */
    @Test
    void totalWeightSumsAllItems()
    {
        Room room = new Room("in a computing lab");
        room.addItem(new Item("key", "a small brass key", 30));
        room.addItem(new Item("server", "an old server", 800));

        assertEquals(830, room.getTotalWeight());
    }

    /**
     * 默认创建的房间不带传输功能，显式指定为 true 的才是传输房间。
     */
    @Test
    void transferFlagIsStored()
    {
        Room ordinary = new Room("outside");
        Room portal = new Room("in a room of swirling mist", true);

        assertFalse(ordinary.isTransfer());
        assertTrue(portal.isTransfer());
    }

    /**
     * 取回的物品表是副本，清空它不会影响房间。
     */
    @Test
    void getItemsReturnsCopy()
    {
        Room room = new Room("outside");
        room.addItem(new Item("map", "a campus map", 50));

        room.getItems().clear();

        assertTrue(room.hasItem("map"));
    }

    /**
     * 获取出口方向时返回副本，修改返回值不影响房间。
     */
    @Test
    void exitDirectionsAreReturnedAsCopy()
    {
        Room outside = new Room("outside");
        Room theater = new Room("in a lecture theater");
        outside.setExit("east", theater);

        outside.getExitDirections().clear();

        assertTrue(outside.getExitDirections().contains("east"));
        assertEquals(1, outside.getExitDirections().size());
    }
}
