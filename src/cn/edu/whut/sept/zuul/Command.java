package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序中承载一条用户命令的数据载体。
 *
 * <p>一条命令由两个词构成：命令词与第二词。命令词决定这条命令要做什么，
 * 第二词则携带执行时需要的附加信息，例如 {@code go east} 里的方向名 east。</p>
 *
 * <p>本类用 null 表示“缺失”：命令词为 null 说明用户输入的词不在合法命令表中，
 * 第二词为 null 说明用户只敲了一个词。调用方通过 {@link #isUnknown()} 判断前一种情况、
 * 通过 {@link #hasSecondWord()} 判断后一种，不必直接访问字段，也不必自行判空。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @author  程子顺（Javadoc 标注）
 * @version 1.0
 */
public class Command
{
    /**
     * 命令词，取值为 CommandWords 中登记过的合法命令之一；未被识别时为 null。
     */
    private String commandWord;

    /**
     * 第二词，承载方向名一类的附加信息；用户只输入一个词时为 null。
     */
    private String secondWord;

    /**
     * 构造一条命令。
     *
     * <p>本类不对传入的词做合法性校验，校验由 Parser 在调用构造函数之前完成，
     * 因此传入 null 是允许的，其含义见类注释。</p>
     *
     * @param firstWord 命令词，用户输入未被识别时传 null
     * @param secondWord 第二词，用户只输入一个词时传 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取这条命令的命令词。
     *
     * @return 命令词，命令未被识别时返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取这条命令的第二词。
     *
     * @return 第二词，用户没有输入第二个词时返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断这条命令是否未被识别。
     *
     * <p>判定依据只有命令词是否为 null，而这一约定由 Parser 在构造命令时保证：
     * 输入的第一个词不在合法命令词表中，它就会拿 null 当命令词来构造对象。</p>
     *
     * @return 命令词为 null 时返回 true，表示这是一条无效命令
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断这条命令是否带有第二词。
     *
     * <p>go 命令靠它区分“给了方向”和“没给方向”两种输入，没给方向时应当提示
     * 用户补充方向，而不是直接让玩家移动。</p>
     *
     * @return 第二词不为 null 时返回 true
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
