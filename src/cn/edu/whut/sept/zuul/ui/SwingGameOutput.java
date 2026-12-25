package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.GameOutput;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * 该类把游戏文本输出追加到 Swing 文本区。
 * 每次输出都通过事件分派线程更新界面，并在追加后把光标移动到文本末尾。
 *
 * @author  程子顺
 * @version 1.0
 */
public class SwingGameOutput implements GameOutput
{
    /**
     * 接收游戏输出的文本区。
     */
    private final JTextArea outputArea;

    /**
     * 创建绑定到指定文本区的 Swing 输出实现。
     * @param outputArea 接收游戏输出的文本区
     */
    public SwingGameOutput(JTextArea outputArea)
    {
        this.outputArea = outputArea;
    }

    /**
     * 在事件分派线程中把文本追加到文本区并滚动到底部。
     * @param message 要输出的文本
     */
    @Override
    public void println(final String message)
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            @Override
            public void run()
            {
                outputArea.append(message);
                outputArea.append("\n");
                outputArea.setCaretPosition(outputArea.getDocument().getLength());
            }
        });
    }
}
