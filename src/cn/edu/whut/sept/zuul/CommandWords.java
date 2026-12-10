package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序的合法命令词表。
 *
 * <p>Parser 借助它判断用户敲入的第一个词是不是一条有效命令，Game 再通过 Parser 调用
 * {@link #showAll()} 把全部命令词打印出来。整个工程的命令词只在这里登记一次。</p>
 *
 * <p>新增一条命令时，本类的词表与 Game.processCommand() 里的分派分支必须同时修改，
 * 否则会出现“词表认得这条命令、程序却不知道该怎么执行”的不一致。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @author  程子顺（Javadoc 标注）
 * @version 1.0
 */
public class CommandWords
{
    /**
     * 全部合法命令词。静态常量，随类加载创建一次，所有 CommandWords 实例共享同一份，
     * 目前登记 go、quit、help 三条。
     */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建一个命令词表。
     *
     * <p>词表是静态常量，构造对象不产生任何状态，保留这个空构造函数，
     * 只是为了让调用方仍能按常规方式创建实例。</p>
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定的词是否为合法命令词。
     *
     * <p>比较时把常量放在 equals 的一侧，因此传入 null 不会抛空指针，而是直接返回 false。
     * Parser 在用户直接回车、输入为空的情况下，正是靠这一点安全地完成校验。</p>
     *
     * @param aString 待校验的词，可能为 null
     * @return 该词在词表中时返回 true，为 null 或不在词表中时返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 把全部合法命令词打印到控制台，供 help 命令使用。
     *
     * <p>本方法直接操作 System.out，输出格式由本类自行决定；日后若改成图形界面
     * 或者网络输出，这里连同 Game、Room 中的打印语句都需要一并调整。</p>
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
