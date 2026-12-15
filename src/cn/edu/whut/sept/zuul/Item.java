package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序中的物品。
 * 每个物品有名字、描述和重量，重量以克为单位，玩家拾取时用它判断是否超过负重上限。
 *
 * @author  程子顺
 * @version 1.0
 */
public class Item
{
    /**
     * 物品名，玩家用这个名字执行 take 与 drop。
     */
    private String name;

    /**
     * 物品描述，输出物品清单时跟在名字后面。
     */
    private String description;

    /**
     * 物品重量，单位克，构造时应当传入正数。
     */
    private int weight;

    /**
     * 创建一个物品。
     * @param name 物品名，用于 take 与 drop 的匹配
     * @param description 物品描述，可为空字符串
     * @param weight 物品重量，单位克
     */
    public Item(String name, String description, int weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物品名。
     * @return 物品名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     * @return 重量，单位克
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回物品的完整描述，格式为“名字（描述，重量）”。
     * @return 供物品清单显示的文本
     */
    public String getLongDescription()
    {
        return name + " (" + description + ", " + weight + "g)";
    }
}
