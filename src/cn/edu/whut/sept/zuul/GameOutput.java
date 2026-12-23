package cn.edu.whut.sept.zuul;

/**
 * 该类定义游戏向用户输出文本的统一接口。
 * 控制台和图形界面分别实现该接口，游戏逻辑不直接依赖具体的输出方式。
 *
 * @author  程子顺
 * @version 1.0
 */
public interface GameOutput
{
    /**
     * 输出一行文本。
     * @param message 要输出的文本
     */
    void println(String message);
}
