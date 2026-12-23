package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * 该类是“World-of-Zuul”的图形游戏主窗口。
 * 窗口中部显示游戏输出，底部接收单行命令，并把命令交给游戏对象处理。
 *
 * @author  程子顺
 * @version 1.0
 */
public class GameFrame extends JFrame
{
    /**
     * 游戏对象，负责解析和执行界面提交的命令。
     */
    private final Game game;

    /**
     * 显示游戏输出的文本区。
     */
    private final JTextArea outputArea;

    /**
     * 接收用户输入的单行文本框。
     */
    private final JTextField inputField;

    /**
     * 创建并初始化图形游戏窗口。
     */
    public GameFrame()
    {
        super("World of Zuul");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        outputArea = new JTextArea(22, 64);
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(outputArea);

        inputField = new JTextField();
        JButton sendButton = new JButton("发送");

        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(480, 320));
        setSize(760, 520);
        setLocationRelativeTo(null);

        game = new Game(new SwingGameOutput(outputArea));

        ActionListener submitListener = new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                submitCurrentInput();
            }
        };
        inputField.addActionListener(submitListener);
        sendButton.addActionListener(submitListener);

        game.printWelcome();
    }

    /**
     * 读取输入框中的一行命令并交给游戏处理。
     * 命令要求退出时关闭窗口，否则继续把焦点放回输入框。
     */
    private void submitCurrentInput()
    {
        String line = inputField.getText();
        inputField.setText("");

        boolean finished = game.handleCommandLine(line);
        if(finished) {
            dispose();
            return;
        }
        inputField.requestFocusInWindow();
    }
}
