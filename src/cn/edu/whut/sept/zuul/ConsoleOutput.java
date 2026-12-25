package cn.edu.whut.sept.zuul;

/**
 * 该类把游戏文本输出到标准输出。
 * 每次调用都直接访问当前的 System.out，确保测试重定向输出后仍然生效。
 *
 * @author  程子顺
 * @version 1.0
 */
public class ConsoleOutput implements GameOutput
{
    /**
     * 把指定文本输出到标准输出并换行。
     * @param message 要输出的文本
     */
    @Override
    public void println(String message)
    {
        System.out.println(message);
    }
}
