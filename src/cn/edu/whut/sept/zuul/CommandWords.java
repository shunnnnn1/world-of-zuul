package cn.edu.whut.sept.zuul;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 该类是“World-of-Zuul”应用程序的合法命令词表。
 * Parser 借助它判断用户敲入的第一个词是不是一条有效命令，
 * Game 再通过 Parser 调用 showAll() 把全部命令词打印出来。
 *
 * 命令词由 Game 在注册命令处理者时一并写入，词表与分派表因此只有一个写入点，
 * 新增命令时不会出现“词表登记了却没有处理者”或反过来的不一致。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords
{
    /**
     * 全部合法命令词。用 LinkedHashSet 保存，既能按词查找，
     * 又能让 help 的输出顺序保持稳定；初始登记 go、quit、help 三条。
     */
    private final Set<String> validCommands;

    /**
     * 创建一个命令词表，并登记游戏初始支持的三条命令。
     */
    public CommandWords()
    {
        validCommands = new LinkedHashSet<>();
        validCommands.add("go");
        validCommands.add("quit");
        validCommands.add("help");
    }

    /**
     * 往词表里追加一条命令词。
     * 由 Game 在注册命令处理者时调用，已经存在的词不会重复添加。
     * @param word 命令词，调用方应当保证它不为 null
     */
    public void addCommandWord(String word)
    {
        validCommands.add(word);
    }

    /**
     * 判断给定的词是否为合法命令词。
     * 词表用 Set 保存，contains 传入 null 时返回 false 而不抛异常，
     * Parser 在用户直接回车、输入为空的情况下正是靠这一点安全地完成校验。
     * @param aString 待校验的词，可能为 null
     * @return 该词在词表中时返回 true，为 null 或不在词表中时返回 false
     */
    public boolean isCommand(String aString)
    {
        return validCommands.contains(aString);
    }

    /**
     * 把全部合法命令词输出到指定接口，供 help 命令使用。
     * 命令词按注册先后排列在同一行，每个词之后保留两个空格。
     * @param output 游戏文本的输出接口
     */
    public void showAll(GameOutput output)
    {
        StringBuilder commandLine = new StringBuilder();
        for(String command : validCommands) {
            commandLine.append(command).append("  ");
        }
        output.println(commandLine.toString());
    }
}
