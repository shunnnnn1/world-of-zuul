package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 该类是“World-of-Zuul”应用程序中的房间。
 *
 * <p>一个房间由一段描述和一张出口表构成。出口表把方向名映射到邻接房间，
 * 若干房间通过 {@link #setExit(String, Room)} 互相连接，整体构成一张有向图，
 * 玩家沿着出口在图上移动。</p>
 *
 * <p>房间并不关心玩家是谁、从哪里来，只回答“这个方向通向哪个房间”；
 * 谁在移动、移动到哪里，由 Game 决定。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @author  程子顺（Javadoc 标注）
 * @version 1.0
 */
public class Room
{
    /**
     * 房间的描述短语，会被拼进 {@link #getLongDescription()} 显示给玩家，
     * 例如 in a lecture theater。
     */
    private String description;

    /**
     * 出口表，键是方向名（如 east），值是该方向通向的房间。
     *
     * <p>这里用的是 HashMap，它不保证遍历顺序与插入顺序或方向约定一致，
     * 因此 {@link #getExitString()} 输出的方向先后并不稳定。</p>
     */
    private HashMap<String, Room> exits;

    /**
     * 创建一个房间，并为它初始化一张空的出口表。
     *
     * @param description 房间的描述短语，应当是能直接接在 You are 后面的一句话片段
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 在房间的指定方向上开一个出口。
     *
     * <p>本方法只登记单向连接，反向的出口需要由调用方另外设置。
     * 同一方向重复设置会覆盖原来的邻接房间。</p>
     *
     * @param direction 方向名，全小写英文，与玩家在 go 后面输入的词保持一致
     * @param neighbor 该方向通向的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 房间的描述短语，只含房间本身，不含出口信息
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，供玩家进入房间时查看。
     *
     * <p>内容由两部分拼成：一句说明玩家身处何处的话，加上当前房间的出口列表。
     * 显示格式在这里固定下来，因此换一种输出方式时需要改动本方法。</p>
     *
     * @return 由所在位置与出口列表拼成的多行文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 把当前房间的所有方向名拼成一行出口信息。
     *
     * <p>遍历的是 HashMap 的 keySet，输出顺序由哈希桶的分布决定，与方向的
     * 自然顺序无关，方向一增一减，已有方向的先后就可能重排。</p>
     *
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
     *
     * @param direction 方向名，取自玩家在 go 后面输入的词
     * @return 该方向通向的房间；这个方向上没有出口时返回 null，调用方必须判空
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
