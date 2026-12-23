package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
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
     * 显示当前房间描述的文本区。
     */
    private final JTextArea roomDescriptionArea;

    /**
     * 承载当前房间出口按钮的面板。
     */
    private final JPanel exitsPanel;

    /**
     * 显示当前房间物品的文本区。
     */
    private final JTextArea roomItemsArea;

    /**
     * 显示玩家背包内容的文本区。
     */
    private final JTextArea inventoryArea;

    /**
     * 显示玩家当前负重和上限的标签。
     */
    private final JLabel weightLabel;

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
        JButton exitButton = new JButton("退出");

        roomDescriptionArea = createDisplayArea(2, 24);
        exitsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        roomItemsArea = createDisplayArea(3, 24);
        inventoryArea = createDisplayArea(4, 18);
        weightLabel = new JLabel();

        JPanel roomPanel = new JPanel(new BorderLayout(6, 6));
        roomPanel.setBorder(BorderFactory.createTitledBorder("当前房间"));
        roomPanel.add(roomDescriptionArea, BorderLayout.NORTH);

        JPanel exitRow = new JPanel(new BorderLayout(6, 0));
        exitRow.add(new JLabel("出口："), BorderLayout.WEST);
        exitRow.add(exitsPanel, BorderLayout.CENTER);
        roomPanel.add(exitRow, BorderLayout.CENTER);
        roomPanel.add(roomItemsArea, BorderLayout.SOUTH);

        JPanel playerPanel = new JPanel(new BorderLayout(6, 6));
        playerPanel.setBorder(BorderFactory.createTitledBorder("玩家状态"));
        playerPanel.add(inventoryArea, BorderLayout.CENTER);
        playerPanel.add(weightLabel, BorderLayout.SOUTH);

        JPanel statusPanel = new JPanel(new BorderLayout(8, 0));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        statusPanel.add(roomPanel, BorderLayout.CENTER);
        statusPanel.add(playerPanel, BorderLayout.EAST);

        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        inputPanel.add(inputField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttonPanel.add(sendButton);
        buttonPanel.add(exitButton);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(statusPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(680, 480));
        setSize(900, 640);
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
        exitButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                submitCommand("quit");
            }
        });

        game.printWelcome();
        refreshState();
    }

    /**
     * 读取输入框中的一行命令并交给游戏处理。
     * 命令要求退出时关闭窗口，否则继续把焦点放回输入框。
     */
    private void submitCurrentInput()
    {
        String line = inputField.getText();
        inputField.setText("");

        submitCommand(line);
    }

    /**
     * 执行一行命令，并在命令未要求退出时刷新游戏状态。
     * @param line 待执行的完整命令行
     */
    private void submitCommand(String line)
    {
        boolean finished = game.handleCommandLine(line);
        if(finished) {
            dispose();
            return;
        }
        refreshState();
        inputField.requestFocusInWindow();
    }

    /**
     * 刷新当前房间、出口按钮、房间物品、玩家背包和负重。
     */
    private void refreshState()
    {
        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        roomDescriptionArea.setText("You are " + room.getShortDescription() + ".");
        refreshExitButtons(room);
        roomItemsArea.setText("房间物品：\n" + formatItems(room.getItems()));
        inventoryArea.setText("背包：\n" + formatItems(player.getItems()));
        weightLabel.setText("负重：" + player.getTotalWeight()
                + "g / " + player.getMaxWeight() + "g");
    }

    /**
     * 根据当前房间的出口重新生成方向按钮。
     * @param room 当前房间
     */
    private void refreshExitButtons(Room room)
    {
        exitsPanel.removeAll();

        List<String> directions = new ArrayList<>(room.getExitDirections());
        Collections.sort(directions);
        if(directions.isEmpty()) {
            exitsPanel.add(new JLabel("无"));
        }
        else {
            for(String direction : directions) {
                final String exitDirection = direction;
                JButton exitButton = new JButton(exitDirection);
                exitButton.addActionListener(new ActionListener()
                {
                    @Override
                    public void actionPerformed(ActionEvent event)
                    {
                        submitCommand("go " + exitDirection);
                    }
                });
                exitsPanel.add(exitButton);
            }
        }

        exitsPanel.revalidate();
        exitsPanel.repaint();
    }

    /**
     * 把物品映射格式化为逐行文本。
     * @param items 待显示的物品映射
     * @return 物品描述文本；映射为空时返回“无”
     */
    private String formatItems(Map<String, Item> items)
    {
        if(items.isEmpty()) {
            return "无";
        }

        StringBuilder result = new StringBuilder();
        for(Item item : items.values()) {
            if(result.length() > 0) {
                result.append("\n");
            }
            result.append(item.getLongDescription());
        }
        return result.toString();
    }

    /**
     * 创建只读、自动换行且不获取焦点的信息展示区。
     * @param rows 显示行数
     * @param columns 显示列数
     * @return 信息展示区
     */
    private JTextArea createDisplayArea(int rows, int columns)
    {
        JTextArea area = new JTextArea(rows, columns);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        return area;
    }
}
