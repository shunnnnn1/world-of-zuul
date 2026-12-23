package cn.edu.whut.sept.zuul.ui;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Enumeration;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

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
                configureLookAndFeel();
                configureGlobalFont();
                GameFrame frame = new GameFrame();
                frame.setVisible(true);
            }
        });
    }

    /**
     * 设置 Nimbus 外观，无法使用时退回当前系统外观。
     */
    private static void configureLookAndFeel()
    {
        UIManager.LookAndFeelInfo[] lookAndFeels = UIManager.getInstalledLookAndFeels();
        for(int i = 0; i < lookAndFeels.length; i++) {
            if("Nimbus".equals(lookAndFeels[i].getName())) {
                try {
                    UIManager.setLookAndFeel(lookAndFeels[i].getClassName());
                    return;
                }
                catch(Exception exception) {
                    break;
                }
            }
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch(Exception exception) {
            // 保留 Swing 默认外观，保证窗口仍可启动
        }
    }

    /**
     * 把界面默认字体统一为中文可读的 14 号字体。
     */
    private static void configureGlobalFont()
    {
        String fontFamily = chooseChineseFontFamily();
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while(keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if(value instanceof Font) {
                Font currentFont = (Font)value;
                UIManager.put(key,
                        new FontUIResource(fontFamily, currentFont.getStyle(), 14));
            }
        }
    }

    /**
     * 选择中文界面字体，优先使用 Microsoft YaHei。
     * @return 可用的字体族名称
     */
    private static String chooseChineseFontFamily()
    {
        String[] fontFamilies = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for(int i = 0; i < fontFamilies.length; i++) {
            if("Microsoft YaHei".equalsIgnoreCase(fontFamilies[i])) {
                return fontFamilies[i];
            }
        }
        return Font.SANS_SERIF;
    }
}
