package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * 该类是“World-of-Zuul”应用程序中的玩家。
 * 玩家保存自己的名字、当前所在的房间、随身携带的物品、负重上限，
 * 以及走过的房间序列，后者供 back 命令逐层回退。
 * 位置状态从 Game 移到这里之后，Game 只负责流程控制，不再保管玩家的数据。
 *
 * @author  程子顺
 * @version 1.0
 */
public class Player
{
    /**
     * 默认负重上限，单位克。
     */
    private static final int DEFAULT_MAX_WEIGHT = 500;

    /**
     * 玩家名，仅用于标识，不参与游戏逻辑。
     */
    private String name;

    /**
     * 玩家当前所在的房间。
     */
    private Room currentRoom;

    /**
     * 随身携带的物品，键是物品名。用 Map 存储是为了按名直接查找，
     * 代价是同一个玩家身上不能有两件同名物品。
     */
    private final Map<String, Item> items;

    /**
     * 负重上限，单位克。吃掉魔法饼干后会提高。
     */
    private int maxWeight;

    /**
     * 走过的房间栈，栈顶是最近离开的那一个。
     * 玩家每移动一次压入旧房间，back 时弹出并返回，重复使用可逐层退到起点。
     */
    private final Deque<Room> history;

    /**
     * 创建一个玩家，放在指定的房间里。
     * @param name 玩家名
     * @param currentRoom 玩家初始所在的房间
     */
    public Player(String name, Room currentRoom)
    {
        this.name = name;
        this.currentRoom = currentRoom;
        this.items = new HashMap<>();
        this.maxWeight = DEFAULT_MAX_WEIGHT;
        this.history = new ArrayDeque<>();
    }

    /**
     * 获取玩家名。
     * @return 玩家名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在的房间。
     * @return 当前房间，不会为 null
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 把玩家移动到另一个房间。
     * @param room 目标房间，调用方应当保证它不为 null
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    /**
     * 记下刚刚离开的房间，供 back 命令回退。
     * 只在移动成功之后调用，移动失败时不应记入历史。
     * @param room 玩家离开的房间
     */
    public void rememberRoom(Room room)
    {
        history.push(room);
    }

    /**
     * 回退到上一个房间。
     * 已经退到起点、历史栈为空时返回 null，当前位置不变。
     * @return 回退到的房间，退无可退时为 null
     */
    public Room stepBack()
    {
        if(history.isEmpty()) {
            return null;
        }
        currentRoom = history.pop();
        return currentRoom;
    }

    /**
     * 查询历史栈的深度，供测试断言与调试使用。
     * @return 还能回退几步
     */
    public int getHistorySize()
    {
        return history.size();
    }

    /**
     * 获取负重上限。
     * @return 上限，单位克
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 提高负重上限，用于吃掉魔法饼干之后的加成。
     * @param extra 增加的重量，单位克
     */
    public void increaseMaxWeight(int extra)
    {
        maxWeight += extra;
    }

    /**
     * 判断再加上一件物品是否会超过负重上限。
     * @param item 待判断的物品
     * @return 加上之后仍在限额内返回 true
     */
    public boolean canCarry(Item item)
    {
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 把一件物品放进背包。
     * @param item 待拾取的物品
     * @return 放入成功返回 true；会超过负重上限时返回 false，背包不变
     */
    public boolean addItem(Item item)
    {
        if(!canCarry(item)) {
            return false;
        }
        items.put(item.getName(), item);
        return true;
    }

    /**
     * 按名字取出一件物品。
     * @param itemName 物品名
     * @return 取出的物品；背包里没有这个名字时返回 null
     */
    public Item removeItem(String itemName)
    {
        return items.remove(itemName);
    }

    /**
     * 判断背包里是否有某件物品。
     * @param itemName 物品名
     * @return 有则返回 true
     */
    public boolean hasItem(String itemName)
    {
        return items.containsKey(itemName);
    }

    /**
     * 获取背包内容。
     * @return 物品名到物品的映射，不随外部修改影响本对象
     */
    public Map<String, Item> getItems()
    {
        return new HashMap<>(items);
    }

    /**
     * 计算随身物品的总重量。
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
     * 判断背包是否为空。
     * @return 没有携带任何物品时返回 true
     */
    public boolean isCarryingNothing()
    {
        return items.isEmpty();
    }
}
