package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 该类是“World-of-Zuul”应用程序中的房间。
 * 一个房间由一段描述和一张出口表构成，出口表把方向名映射到邻接房间，
 * 若干房间通过 setExit() 互相连接，整体构成一张有向图，玩家沿着出口在图上移动。
 *
 * 房间并不关心玩家是谁、从哪里来，只回答这个方向通向哪个房间；
 * 谁在移动、移动到哪里，由 Game 决定。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Room
{
    /**
     * 房间的描述短语，会被拼进 getLongDescription() 显示给玩家，
     * 例如 in a lecture theater。
     */
    private String description;

    /**
     * 出口表，键是方向名（如 east），值是该方向通向的房间。
     * 这里用的是 HashMap，它不保证遍历顺序与插入顺序或方向约定一致，
     * 因此 getExitString() 输出的方向先后并不稳定。
     */
    private HashMap<String, Room> exits;

    /**
     * 房间内放置的物品，键是物品名。一个房间可以放任意数量、不同名的物品，
     * 同名物品只能有一件，这一限制与 Player 的背包一致。
     */
    private Map<String, Item> items;

    /**
     * 是否是具有传输功能的房间。玩家一旦进入，就会被随机传送到别的房间，
     * 因此玩家实际上不会停在这里。
     */
    private final boolean transfer;

    /**
     * 创建一个普通房间，并为它初始化一张空的出口表。
     * 房间里的物品另行添加，初始为空。
     * @param description 房间的描述短语，应当是能直接接在 You are 后面的一句话片段
     */
    public Room(String description)
    {
        this(description, false);
    }

    /**
     * 创建一个房间，可以指定它是否具有传输功能。
     * @param description 房间的描述短语
     * @param transfer 为 true 时玩家进入即被随机传送
     */
    public Room(String description, boolean transfer)
    {
        this.description = description;
        this.exits = new HashMap<>();
        this.items = new HashMap<>();
        this.transfer = transfer;
    }

    /**
     * 判断这个房间是否具有传输功能。
     * @return 具有传输功能时返回 true
     */
    public boolean isTransfer()
    {
        return transfer;
    }

    /**
     * 在房间的指定方向上开一个出口。
     * 本方法只登记单向连接，反向的出口需要由调用方另外设置；
     * 同一方向重复设置会覆盖原来的邻接房间。
     * @param direction 方向名，全小写英文，与玩家在 go 后面输入的词保持一致
     * @param neighbor 该方向通向的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     * @return 房间的描述短语，只含房间本身，不含出口信息
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，供玩家进入房间时查看。
     * 内容由两部分拼成：一句说明玩家身处何处的话，加上当前房间的出口列表。
     * 显示格式在这里固定下来，因此换一种输出方式时需要改动本方法。
     * @return 由所在位置与出口列表拼成的多行文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 把当前房间的所有方向名拼成一行出口信息。
     * 遍历的是 HashMap 的 keySet，输出顺序由哈希桶的分布决定，与方向的
     * 自然顺序无关，方向一增一减，已有方向的先后就可能重排。
     * @return 以 Exits: 开头、后接各方向名的一行文本
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 获取指定方向上的邻接房间。
     * @param direction 方向名，取自玩家在 go 后面输入的词
     * @return 该方向通向的房间；这个方向上没有出口时返回 null，调用方必须判空
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 获取房间当前所有出口的方向名。
     * @return 出口方向名集合的副本，修改它不影响房间
     */
    public Set<String> getExitDirections()
    {
        return new HashSet<>(exits.keySet());
    }

    /**
     * 往房间里放一件物品。
     * 同名物品会被覆盖，因此放置前应当确认房间里还没有同名物品。
     * @param item 待放置的物品
     */
    public void addItem(Item item)
    {
        items.put(item.getName(), item);
    }

    /**
     * 按名字取走一件物品。
     * @param itemName 物品名
     * @return 取走的物品；房间里没有这个名字时返回 null
     */
    public Item removeItem(String itemName)
    {
        return items.remove(itemName);
    }

    /**
     * 按名字查找房间里的物品，但不取走。
     * @param itemName 物品名
     * @return 对应的物品；房间里没有时返回 null
     */
    public Item getItem(String itemName)
    {
        return items.get(itemName);
    }

    /**
     * 判断房间里是否有某件物品。
     * @param itemName 物品名
     * @return 有则返回 true
     */
    public boolean hasItem(String itemName)
    {
        return items.containsKey(itemName);
    }

    /**
     * 获取房间内的全部物品。
     * @return 物品名到物品的映射，返回的是副本，修改它不影响房间
     */
    public Map<String, Item> getItems()
    {
        return new HashMap<>(items);
    }

    /**
     * 计算房间内物品的总重量。
     * @return 总重量，单位克
     */
    public int getTotalWeight()
    {
        int total = 0;
        for(Item item : items.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 把房间里的物品拼成一行文本，供 look 命令显示。
     * 遍历的是 Map 的值集合，输出顺序不保证与放置顺序一致。
     * @return 以 Items: 开头的文本；房间空着时返回 There is nothing here.
     */
    public String getItemString()
    {
        if(items.isEmpty()) {
            return "There is nothing here.";
        }
        StringBuilder result = new StringBuilder("Items:");
        for(Item item : items.values()) {
            result.append(" ").append(item.getLongDescription()).append(";");
        }
        return result.toString();
    }
}
