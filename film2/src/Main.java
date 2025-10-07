import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // 设置本地系统外观
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                // 设置中文字体
                UIManager.put("Button.font", new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 12));
                UIManager.put("Label.font", new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 12));
                UIManager.put("TextField.font", new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 12));
                UIManager.put("TextArea.font", new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 12));
                UIManager.put("ComboBox.font", new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 12));
                UIManager.put("PasswordField.font", new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 12));
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            new LoginFrame().setVisible(true);
        });
    }
} 