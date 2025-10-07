package log;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Help extends JPanel {

    public Help() {
        setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(null);

        JButton refreshButton = new JButton("刷新主页面");
        JButton logoutButton = new JButton("返回登录界面");
        JButton exitButton = new JButton("退出系统");

        refreshButton.setBounds(300, 150, 200, 50);
        logoutButton.setBounds(300, 250, 200, 50);
        exitButton.setBounds(300, 350, 200, 50);

        setButtonStyle(refreshButton);
        setButtonStyle(logoutButton);
        setButtonStyle(exitButton);

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
                JOptionPane.showMessageDialog(null, "主页面已刷新！");
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new User().setVisible(true);
            }
        });

        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        buttonPanel.add(refreshButton);
        buttonPanel.add(logoutButton);
        buttonPanel.add(exitButton);

        add(buttonPanel, BorderLayout.CENTER);
    }

    private void setButtonStyle(JButton button) {
        button.setBackground(new Color(60, 179, 113));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("宋体", Font.PLAIN, 25));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
    }


}
