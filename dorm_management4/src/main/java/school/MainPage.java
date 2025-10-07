package school;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainPage extends JFrame {
    private JTabbedPane tabbedPane;

    public MainPage() {
        setTitle("宿舍管理系统");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("宿舍楼管理", new CooBuilding());
        tabbedPane.addTab("宿舍管理", new CooDorm());
        tabbedPane.addTab("学生管理", new CooStu());
        tabbedPane.addTab("宿舍管理员管理", new CooDormManager());
        tabbedPane.addTab("缺寝管理", new CooAbsent());

        add(tabbedPane, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu fileMenu = new JMenu("关于系统");
        menuBar.add(fileMenu);

        JMenuItem exitMenuItem = new JMenuItem("退出");
        fileMenu.add(exitMenuItem);

        exitMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    public static void main(String[] args) {
        new MainPage().setVisible(true);
    }
}
