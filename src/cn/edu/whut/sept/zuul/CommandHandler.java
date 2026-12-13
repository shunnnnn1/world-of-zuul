package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序中命令处理者的统一接口。
 * 每条命令对应一个实现，登记在 Game 的命令分派表里，
 * 由 processCommand() 按命令词取出来调用。
 * @author  程子顺
 * @version 1.0
 */
public interface CommandHandler
{
    /**
     * 执行一条命令.
     * @param command 待执行的命令，第二词可能为 null.
     * @return 该命令要求结束游戏时返回true，否则返回false.
     */
    boolean execute(Command command);
}
