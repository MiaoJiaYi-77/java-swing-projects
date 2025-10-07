import view.LoginFrame;

import javax.swing.*;

/**
 * 学生实习信息管理系统主程序类
 */
public class Main {
    public static void main(String[] args) {
        try {
            // 设置界面风格为系统风格
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 启动登录界面
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
} 