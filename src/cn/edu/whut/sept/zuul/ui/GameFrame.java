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
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * 该类是“World-of-Zuul”的图形游戏主窗口。
 * 窗口顶部显示标题和当前位置，中部展示房间与玩家卡片，卡片下方提供快捷操作栏。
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
     * 卡片和操作面板使用的白色背景。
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
     * 房间图标框使用的浅色背景。
     */
    private static final Color ICON_BACKGROUND = new Color(248, 250, 253);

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
     * 收集游戏文本并弹出提示窗口的输出实现。
     */
    private final SwingGameOutput output;

    /**
     * 标题栏中显示当前房间位置的标签。
     */
    private final JLabel roomHintLabel;

    /**
     * 显示当前房间描述的文本区。
     */
    private final JTextArea roomDescriptionArea;

    /**
     * 显示当前房间图标的标签。
     */
    private final JLabel roomIconLabel;

    /**
     * 按房间标记索引的图标表。
     */
    private final Map<String, ImageIcon> roomIcons;

    /**
     * 按物品名索引的图标表。
     */
    private final Map<String, ImageIcon> itemIcons;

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

        output = new SwingGameOutput(this);
        game = new Game(output);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        roomHintLabel = new JLabel();
        roomDescriptionArea = createDisplayArea(4, 18);
        roomIconLabel = createRoomIconLabel();
        roomIcons = loadRoomIcons();
        itemIcons = loadItemIcons();
        exitsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        roomItemsPanel = createVerticalPanel();
        inventoryPanel = createVerticalPanel();
        weightLabel = new JLabel();

        getContentPane().setBackground(WINDOW_BACKGROUND);
        setLayout(new BorderLayout());
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createBodyPanel(), BorderLayout.CENTER);

        pack();
        setMinimumSize(new Dimension(760, 540));
        setSize(900, 580);
        setLocationRelativeTo(null);
        refreshState();
    }

    /**
     * 执行一行命令，并在命令未要求退出时刷新游戏状态和显示提示弹窗。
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
        output.showAndClear("提示");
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
        roomIconLabel.setIcon(getRoomIcon(room));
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
     * 创建包含房间卡片、玩家卡片和快捷操作栏的主体面板。
     * @return 主体面板
     */
    private JPanel createBodyPanel()
    {
        JPanel bodyPanel = new JPanel(new BorderLayout(0, 14));
        bodyPanel.setBackground(WINDOW_BACKGROUND);
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.add(createRoomCard());
        cardsPanel.add(createPlayerCard());

        bodyPanel.add(cardsPanel, BorderLayout.CENTER);
        bodyPanel.add(createActionBar(), BorderLayout.SOUTH);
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

        JPanel summaryPanel = new JPanel(new BorderLayout(10, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.add(roomIconLabel, BorderLayout.WEST);
        summaryPanel.add(roomDescriptionArea, BorderLayout.CENTER);
        roomPanel.add(summaryPanel, BorderLayout.NORTH);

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
     * 创建卡片下方的快捷操作栏。
     * @return 快捷操作栏
     */
    private JPanel createActionBar()
    {
        JPanel actionBar = new JPanel(new BorderLayout(8, 0));
        actionBar.setBackground(CARD_BACKGROUND);
        actionBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickPanel.setOpaque(false);
        quickPanel.add(createQuickButton("帮助 help", "help"));
        quickPanel.add(createQuickButton("环顾 look", "look"));
        quickPanel.add(createQuickButton("物品 items", "items"));
        quickPanel.add(createQuickButton("返回 back", "back"));
        actionBar.add(quickPanel, BorderLayout.CENTER);

        JButton exitButton = createDangerButton("退出");
        exitButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                submitCommand("quit");
            }
        });
        actionBar.add(exitButton, BorderLayout.EAST);
        return actionBar;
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
     * 创建当前房间图标的展示标签。
     * @return 房间图标标签
     */
    private JLabel createRoomIconLabel()
    {
        JLabel label = new JLabel("", JLabel.CENTER);
        label.setPreferredSize(new Dimension(84, 84));
        label.setMinimumSize(new Dimension(84, 84));
        label.setOpaque(true);
        label.setBackground(ICON_BACKGROUND);
        label.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
        label.setToolTipText("房间图标来自 Twemoji（CC-BY 4.0），来源见 docs/assets/README.md");
        return label;
    }

    /**
     * 根据房间描述选择对应的房间图标。
     * @param room 当前房间
     * @return 房间图标，图标不可用时返回 null
     */
    private ImageIcon getRoomIcon(Room room)
    {
        String description = room.getShortDescription();
        String key;
        if(description.contains("outside")) {
            key = "outside";
        }
        else if(description.contains("theater")) {
            key = "theater";
        }
        else if(description.contains("pub")) {
            key = "pub";
        }
        else if(description.contains("admin office")) {
            key = "office";
        }
        else if(description.contains("swirling mist")) {
            key = "portal";
        }
        else {
            key = "lab";
        }
        return roomIcons.get(key);
    }

    /**
     * 读取六个房间的图标素材。
     * @return 按房间标记索引的图标表
     */
    private Map<String, ImageIcon> loadRoomIcons()
    {
        Map<String, ImageIcon> icons = new HashMap<>();
        icons.put("outside", loadScaledImage("docs/assets/room-outside.png", 72, 72));
        icons.put("theater", loadScaledImage("docs/assets/room-theater.png", 72, 72));
        icons.put("pub", loadScaledImage("docs/assets/room-pub.png", 72, 72));
        icons.put("lab", loadScaledImage("docs/assets/room-lab.png", 72, 72));
        icons.put("office", loadScaledImage("docs/assets/room-office.png", 72, 72));
        icons.put("portal", loadScaledImage("docs/assets/room-portal.png", 72, 72));
        return icons;
    }

    /**
     * 读取四件物品的图标素材。
     * @return 按物品名索引的图标表
     */
    private Map<String, ImageIcon> loadItemIcons()
    {
        Map<String, ImageIcon> icons = new HashMap<>();
        icons.put("map", loadScaledImage("docs/assets/item-map.png", 22, 22));
        icons.put("key", loadScaledImage("docs/assets/item-key.png", 22, 22));
        icons.put("server", loadScaledImage("docs/assets/item-server.png", 22, 22));
        icons.put("cookie", loadScaledImage("docs/assets/item-cookie.png", 22, 22));
        return icons;
    }

    /**
     * 读取本地图片并等比缩放到指定范围内。
     * @param path 图片文件路径
     * @param maxWidth 最大显示宽度
     * @param maxHeight 最大显示高度
     * @return 缩放后的图片，文件不可用时返回 null
     */
    private ImageIcon loadScaledImage(String path, int maxWidth, int maxHeight)
    {
        File file = new File(path);
        if(!file.isFile()) {
            return null;
        }

        ImageIcon original = new ImageIcon(file.getAbsolutePath());
        int width = original.getIconWidth();
        int height = original.getIconHeight();
        if(width <= 0 || height <= 0) {
            return null;
        }

        double scale = Math.min((double) maxWidth / width, (double) maxHeight / height);
        int scaledWidth = Math.max(1, (int) Math.round(width * scale));
        int scaledHeight = Math.max(1, (int) Math.round(height * scale));
        Image scaled = original.getImage()
                .getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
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
        ImageIcon icon = itemIcons.get(item.getName());
        JLabel label = new JLabel(item.getLongDescription(), icon, JLabel.LEFT);
        label.setIconTextGap(8);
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
