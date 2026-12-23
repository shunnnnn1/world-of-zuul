package cn.edu.whut.sept.zuul.ui;

import javax.swing.SwingUtilities;

/**
 * 该类是“World-of-Zuul”图形界面的启动类。
 * 它只负责在事件分派线程中创建并显示主窗口。
 *
 * @author  程子顺
 * @version 1.0
 */
public class GuiMain
{
    /**
     * 本类只提供静态的程序入口，不需要创建实例。
     */
    private GuiMain()
    {
    }

    /**
     * 图形界面程序入口。
     * @param args 命令行参数，本程序不使用
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            @Override
            public void run()
            {
                GameFrame frame = new GameFrame();
                frame.setVisible(true);
            }
        });
    }
}
