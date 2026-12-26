package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.GameOutput;

import java.awt.Component;

import javax.swing.JOptionPane;

/**
 * 该类把游戏文本缓冲到内存并在需要时通过 Swing 弹窗显示。
 * 每次输出只追加一行文本，不直接操作 Swing 组件。
 *
 * @author  程子顺
 * @version 1.0
 */
public class SwingGameOutput implements GameOutput
{
    /**
     * 弹窗所属的父组件。
     */
    private final Component parent;

    /**
     * 保存尚未显示的文本行。
     */
    private final StringBuilder messageBuffer;

    /**
     * 创建绑定到指定父组件的弹窗输出实现。
     * @param parent 弹窗所属的父组件
     */
    public SwingGameOutput(Component parent)
    {
        this.parent = parent;
        this.messageBuffer = new StringBuilder();
    }

    /**
     * 把一行文本追加到内部缓冲区。
     * @param message 要缓冲的文本
     */
    @Override
    public void println(String message)
    {
        if(messageBuffer.length() > 0) {
            messageBuffer.append("\n");
        }
        messageBuffer.append(message);
    }

    /**
     * 把缓冲区文本放入提示弹窗并清空缓冲区。
     * @param title 弹窗标题
     */
    public void showAndClear(String title)
    {
        if(messageBuffer.length() == 0) {
            return;
        }

        String message = messageBuffer.toString();
        messageBuffer.setLength(0);
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
