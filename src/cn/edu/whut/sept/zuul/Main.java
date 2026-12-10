package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序的启动类。
 *
 * <p>它只做一件事：创建一个 Game 实例并启动主循环。把启动动作与游戏逻辑分开，
 * 是为了让 Game 专注于游戏本身，日后更换启动方式（例如改成图形界面入口）时
 * 也不必改动游戏内部的代码。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @author  程子顺（Javadoc 标注）
 * @version 1.0
 */
public class Main {

    /**
     * 本类只提供静态的程序入口，不需要创建实例。
     */
    private Main() {
    }

    /**
     * 程序入口。
     *
     * @param args 命令行参数，本程序不使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
