package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * 该类是“World-of-Zuul”的图形游戏主窗口。
 * 窗口顶部显示标题和当前位置，中部展示房间与玩家卡片，下方显示游戏输出和命令输入区。
 *
 * @author  程子顺
 * @version 1.0
 */
public class GameFrame extends JFrame
{
    /**
     * 窗口和卡片使用的浅蓝灰色。
     */
    private static final Color WINDOW_BACKGROUND = new Color(235, 241, 248);

    /**
     * 卡片和输入面板使用的白色背景。
     */
    private static final Color CARD_BACKGROUND = Color.WHITE;

    /**
     * 标题栏和卡片标题使用的深蓝色。
     */
    private static final Color HEADER_BACKGROUND = new Color(45, 91, 151);

    /**
     * 主要按钮使用的蓝色。
     */
    private static final Color ACCENT_BLUE = new Color(42, 113, 193);

    /**
     * 次要按钮使用的浅蓝色。
     */
    private static final Color SOFT_BLUE = new Color(225, 236, 249);

    /**
     * 分隔线和卡片边框使用的蓝灰色。
     */
    private static final Color BORDER_COLOR = new Color(201, 214, 229);

    /**
     * 正文使用的深灰色。
     */
    private static final Color TEXT_PRIMARY = new Color(45, 55, 68);

    /**
     * 次要说明使用的浅灰色。
     */
    private static final Color TEXT_SECONDARY = new Color(102, 113, 128);

    /**
     * 游戏输出区使用的浅色背景。
     */
    private static final Color OUTPUT_BACKGROUND = new Color(248, 250, 253);

    /**
     * 退出按钮使用的红色文字。
     */
    private static final Color DANGER_COLOR = new Color(172, 63, 63);

    /**
     * 已知出口方向的固定排列顺序。
     */
    private static final String[] EXIT_DIRECTIONS = {"north", "east", "south", "west"};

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
     * 标题栏中显示当前房间位置的标签。
     */
    private final JLabel roomHintLabel;

    /**
     * 显示当前房间描述的文本区。
     */
    private final JTextArea roomDescriptionArea;

    /**
     * 承载当前房间出口按钮的面板。
     */
    private final JPanel exitsPanel;

    /**
     * 显示当前房间物品及拿取按钮的面板。
     */
    private final JPanel roomItemsPanel;

    /**
     * 显示玩家背包物品及操作按钮的面板。
     */
    private final JPanel inventoryPanel;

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
        setMinimumSize(new Dimension(760, 620));
        setSize(980, 720);
        setLocationRelativeTo(null);

        outputArea = createOutputArea();
        inputField = createInputField();
        roomHintLabel = new JLabel();
        roomDescriptionArea = createDisplayArea(2, 26);
        exitsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        roomItemsPanel = createVerticalPanel();
        inventoryPanel = createVerticalPanel();
        weightLabel = new JLabel();

        game = new Game(new SwingGameOutput(outputArea));

        getContentPane().setBackground(WINDOW_BACKGROUND);
        setLayout(new BorderLayout());
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createBodyPanel(), BorderLayout.CENTER);
        add(createInputPanel(), BorderLayout.SOUTH);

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

        roomHintLabel.setText("当前位置： " + room.getShortDescription());
        roomHintLabel.setToolTipText(room.getShortDescription());
        roomDescriptionArea.setText("You are " + room.getShortDescription() + ".");
        refreshExitButtons(room);
        refreshRoomItems(room);
        refreshInventory(player);
        weightLabel.setText("负重： " + player.getTotalWeight()
                + "g / " + player.getMaxWeight() + "g");
    }

    /**
     * 创建顶部标题栏。
     * @return 标题栏面板
     */
    private JPanel createHeaderPanel()
    {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BACKGROUND);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel titleLabel = new JLabel("World of Zuul");
        titleLabel.setFont(getBaseFont().deriveFont(Font.BOLD, 22.0f));
        titleLabel.setForeground(Color.WHITE);

        roomHintLabel.setFont(getBaseFont().deriveFont(Font.PLAIN, 14.0f));
        roomHintLabel.setForeground(new Color(221, 233, 247));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roomHintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(titleLabel);
        textPanel.add(roomHintLabel);
        headerPanel.add(textPanel, BorderLayout.CENTER);
        return headerPanel;
    }

    /**
     * 创建包含房间卡片、玩家卡片和输出区的主体面板。
     * @return 主体面板
     */
    private JPanel createBodyPanel()
    {
        JPanel bodyPanel = new JPanel(new BorderLayout(0, 14));
        bodyPanel.setBackground(WINDOW_BACKGROUND);
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.add(createRoomCard());
        cardsPanel.add(createPlayerCard());

        bodyPanel.add(cardsPanel, BorderLayout.NORTH);
        bodyPanel.add(createOutputPanel(), BorderLayout.CENTER);
        return bodyPanel;
    }

    /**
     * 创建当前房间卡片。
     * @return 当前房间卡片
     */
    private JPanel createRoomCard()
    {
        JPanel roomPanel = new JPanel(new BorderLayout(0, 10));
        configureCard(roomPanel, "当前房间");
        roomPanel.add(roomDescriptionArea, BorderLayout.NORTH);

        JPanel exitSection = new JPanel(new BorderLayout(0, 4));
        exitSection.setOpaque(false);
        exitSection.add(createSectionLabel("出口"), BorderLayout.NORTH);
        exitsPanel.setOpaque(false);
        exitSection.add(exitsPanel, BorderLayout.CENTER);
        roomPanel.add(exitSection, BorderLayout.CENTER);

        JPanel itemsSection = new JPanel(new BorderLayout(0, 4));
        itemsSection.setOpaque(false);
        itemsSection.add(createSectionLabel("房间物品"), BorderLayout.NORTH);
        itemsSection.add(roomItemsPanel, BorderLayout.CENTER);
        roomPanel.add(itemsSection, BorderLayout.SOUTH);
        return roomPanel;
    }

    /**
     * 创建玩家背包与负重卡片。
     * @return 玩家卡片
     */
    private JPanel createPlayerCard()
    {
        JPanel playerPanel = new JPanel(new BorderLayout(0, 10));
        configureCard(playerPanel, "玩家背包与负重");
        playerPanel.add(inventoryPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout(8, 0));
        footerPanel.setOpaque(false);
        weightLabel.setForeground(TEXT_SECONDARY);
        footerPanel.add(weightLabel, BorderLayout.CENTER);

        JButton dropAllButton = createSecondaryButton("全部放下");
        dropAllButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                submitCommand("drop all");
            }
        });
        footerPanel.add(dropAllButton, BorderLayout.EAST);
        playerPanel.add(footerPanel, BorderLayout.SOUTH);
        return playerPanel;
    }

    /**
     * 创建游戏输出卡片和快捷操作栏。
     * @return 游戏输出卡片
     */
    private JPanel createOutputPanel()
    {
        JPanel outputPanel = new JPanel(new BorderLayout(0, 10));
        configureCard(outputPanel, "游戏记录");

        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickPanel.setOpaque(false);
        quickPanel.add(createQuickButton("帮助 help", "help"));
        quickPanel.add(createQuickButton("环顾 look", "look"));
        quickPanel.add(createQuickButton("物品 items", "items"));
        quickPanel.add(createQuickButton("返回 back", "back"));
        outputPanel.add(quickPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
        scrollPane.getViewport().setBackground(OUTPUT_BACKGROUND);
        outputPanel.add(scrollPane, BorderLayout.CENTER);
        return outputPanel;
    }

    /**
     * 创建底部输入区和发送、退出按钮。
     * @return 输入区面板
     */
    private JPanel createInputPanel()
    {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(WINDOW_BACKGROUND);
        outerPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 14, 16));

        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(CARD_BACKGROUND);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        inputPanel.add(inputField, BorderLayout.CENTER);

        JButton sendButton = createPrimaryButton("发送");
        JButton exitButton = createDangerButton("退出");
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

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(sendButton);
        buttonPanel.add(exitButton);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        outerPanel.add(inputPanel, BorderLayout.CENTER);
        return outerPanel;
    }

    /**
     * 创建只读、自动换行的输出文本区。
     * @return 游戏输出文本区
     */
    private JTextArea createOutputArea()
    {
        JTextArea area = new JTextArea(12, 80);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFocusable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setForeground(TEXT_PRIMARY);
        area.setBackground(OUTPUT_BACKGROUND);
        area.setMargin(new Insets(10, 12, 10, 12));
        return area;
    }

    /**
     * 创建统一样式的单行输入框。
     * @return 命令输入框
     */
    private JTextField createInputField()
    {
        JTextField field = new JTextField();
        field.setMinimumSize(new Dimension(220, 38));
        field.setPreferredSize(new Dimension(420, 38));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(OUTPUT_BACKGROUND);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        return field;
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
        area.setForeground(TEXT_PRIMARY);
        area.setOpaque(false);
        area.setBorder(null);
        return area;
    }

    /**
     * 创建纵向排列物品行的透明面板。
     * @return 物品列表面板
     */
    private JPanel createVerticalPanel()
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    /**
     * 根据当前房间的出口重新生成方向按钮。
     * @param room 当前房间
     */
    private void refreshExitButtons(Room room)
    {
        exitsPanel.removeAll();

        List<String> directions = getOrderedExitDirections(room);
        if(directions.isEmpty()) {
            exitsPanel.add(createEmptyLabel());
        }
        else {
            for(String direction : directions) {
                final String exitDirection = direction;
                JButton exitButton = createPrimaryButton(getExitButtonText(direction));
                exitButton.setMinimumSize(new Dimension(68, 34));
                exitButton.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(HEADER_BACKGROUND, 1, true),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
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
     * 根据当前房间物品重新生成拿取按钮列表。
     * @param room 当前房间
     */
    private void refreshRoomItems(Room room)
    {
        roomItemsPanel.removeAll();

        if(room.getItems().isEmpty()) {
            roomItemsPanel.add(createEmptyLabel());
        }
        else {
            for(Item item : room.getItems().values()) {
                roomItemsPanel.add(createRoomItemRow(item));
            }
        }

        roomItemsPanel.revalidate();
        roomItemsPanel.repaint();
    }

    /**
     * 根据玩家背包重新生成放下、吃掉和负重显示。
     * @param player 当前玩家
     */
    private void refreshInventory(Player player)
    {
        inventoryPanel.removeAll();

        if(player.getItems().isEmpty()) {
            inventoryPanel.add(createEmptyLabel());
        }
        else {
            for(Item item : player.getItems().values()) {
                inventoryPanel.add(createInventoryItemRow(item));
            }
        }

        inventoryPanel.revalidate();
        inventoryPanel.repaint();
    }

    /**
     * 按北、东、南、西的固定顺序排列出口，未知方向排在后面。
     * @param room 当前房间
     * @return 排序后的出口方向列表
     */
    private List<String> getOrderedExitDirections(Room room)
    {
        List<String> remaining = new ArrayList<>(room.getExitDirections());
        List<String> ordered = new ArrayList<>();
        for(int i = 0; i < EXIT_DIRECTIONS.length; i++) {
            if(remaining.remove(EXIT_DIRECTIONS[i])) {
                ordered.add(EXIT_DIRECTIONS[i]);
            }
        }
        Collections.sort(remaining);
        ordered.addAll(remaining);
        return ordered;
    }

    /**
     * 把方向名转换成按钮上的中英文文字。
     * @param direction 出口方向名
     * @return 带中文说明的按钮文字，未知方向原样返回
     */
    private String getExitButtonText(String direction)
    {
        if("north".equals(direction)) {
            return "北 north";
        }
        if("east".equals(direction)) {
            return "东 east";
        }
        if("south".equals(direction)) {
            return "南 south";
        }
        if("west".equals(direction)) {
            return "西 west";
        }
        return direction;
    }

    /**
     * 创建一件房间物品的显示行和拿取按钮。
     * @param item 房间物品
     * @return 物品行面板
     */
    private JPanel createRoomItemRow(Item item)
    {
        JPanel row = createItemRow();
        row.add(createItemLabel(item), BorderLayout.CENTER);

        final String itemName = item.getName();
        JButton takeButton = createSmallButton("拿取");
        takeButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                submitCommand("take " + itemName);
            }
        });
        row.add(takeButton, BorderLayout.EAST);
        return row;
    }

    /**
     * 创建一件背包物品的显示行和放下、吃掉按钮。
     * @param item 背包物品
     * @return 物品行面板
     */
    private JPanel createInventoryItemRow(Item item)
    {
        JPanel row = createItemRow();
        row.add(createItemLabel(item), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actionPanel.setOpaque(false);

        final String itemName = item.getName();
        JButton dropButton = createSmallButton("放下");
        dropButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                submitCommand("drop " + itemName);
            }
        });
        actionPanel.add(dropButton);

        if("cookie".equals(itemName)) {
            JButton eatButton = createSmallButton("吃掉");
            eatButton.addActionListener(new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    submitCommand("eat cookie");
                }
            });
            actionPanel.add(eatButton);
        }

        row.add(actionPanel, BorderLayout.EAST);
        return row;
    }

    /**
     * 创建物品行的公共外观。
     * @return 空物品行
     */
    private JPanel createItemRow()
    {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(CARD_BACKGROUND);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        return row;
    }

    /**
     * 创建物品描述标签。
     * @param item 要显示的物品
     * @return 物品描述标签
     */
    private JLabel createItemLabel(Item item)
    {
        JLabel label = new JLabel(item.getLongDescription());
        label.setForeground(TEXT_PRIMARY);
        label.setToolTipText(item.getLongDescription());
        return label;
    }

    /**
     * 创建表示空列表的次要文字标签。
     * @return 显示“无”的标签
     */
    private JLabel createEmptyLabel()
    {
        JLabel label = new JLabel("无");
        label.setForeground(TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /**
     * 创建区域小标题。
     * @param text 标题文字
     * @return 区域标题标签
     */
    private JLabel createSectionLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(getBaseFont().deriveFont(Font.BOLD, 14.0f));
        label.setForeground(HEADER_BACKGROUND);
        return label;
    }

    /**
     * 创建快捷操作按钮。
     * @param text 按钮文字
     * @param command 点击后提交的命令
     * @return 快捷操作按钮
     */
    private JButton createQuickButton(String text, final String command)
    {
        JButton button = createSecondaryButton(text);
        button.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                submitCommand(command);
            }
        });
        return button;
    }

    /**
     * 创建主要操作按钮。
     * @param text 按钮文字
     * @return 主要操作按钮
     */
    private JButton createPrimaryButton(String text)
    {
        JButton button = new JButton(text);
        styleButton(button, ACCENT_BLUE, Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HEADER_BACKGROUND, 1, true),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        button.setMinimumSize(new Dimension(82, 36));
        return button;
    }

    /**
     * 创建次要操作按钮。
     * @param text 按钮文字
     * @return 次要操作按钮
     */
    private JButton createSecondaryButton(String text)
    {
        JButton button = new JButton(text);
        styleButton(button, SOFT_BLUE, HEADER_BACKGROUND);
        button.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        return button;
    }

    /**
     * 创建紧凑的物品操作按钮。
     * @param text 按钮文字
     * @return 物品操作按钮
     */
    private JButton createSmallButton(String text)
    {
        JButton button = new JButton(text);
        styleButton(button, SOFT_BLUE, HEADER_BACKGROUND);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setMinimumSize(new Dimension(62, 28));
        return button;
    }

    /**
     * 创建退出按钮。
     * @param text 按钮文字
     * @return 退出按钮
     */
    private JButton createDangerButton(String text)
    {
        JButton button = new JButton(text);
        styleButton(button, new Color(248, 232, 232), DANGER_COLOR);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 180, 180), 1, true),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        button.setMinimumSize(new Dimension(82, 36));
        return button;
    }

    /**
     * 设置按钮的公共视觉属性。
     * @param button 待设置的按钮
     * @param background 背景色
     * @param foreground 文字色
     */
    private void styleButton(JButton button, Color background, Color foreground)
    {
        button.setUI(new BasicButtonUI());
        button.setFont(getBaseFont().deriveFont(Font.BOLD, 14.0f));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * 配置白色卡片面板及带标题的蓝灰边框。
     * @param panel 待配置面板
     * @param title 卡片标题
     */
    private void configureCard(JPanel panel, String title)
    {
        panel.setBackground(CARD_BACKGROUND);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                getBaseFont().deriveFont(Font.BOLD, 15.0f),
                HEADER_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                titledBorder,
                BorderFactory.createEmptyBorder(8, 12, 12, 12)));
    }

    /**
     * 获取当前界面基础字体。
     * @return 基础字体
     */
    private Font getBaseFont()
    {
        Font font = UIManager.getFont("Label.font");
        if(font == null) {
            return new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        }
        return font;
    }
}
