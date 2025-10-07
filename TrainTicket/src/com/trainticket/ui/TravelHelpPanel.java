package com.trainticket.ui;

import javax.swing.*;
import java.awt.*;

public class TravelHelpPanel extends JPanel {
    private JList<String> categoryList;
    private JTextArea contentArea;
    private String[] categories = {
        "行李托运",
        "宠物托运",
        "退改签政策",
        "系统使用说明",
        "其他帮助"
    };

    public TravelHelpPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // 创建标题
        JLabel titleLabel = new JLabel("出行帮助");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        // 创建分类列表
        categoryList = new JList<>(categories);
        categoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryList.setPreferredSize(new Dimension(150, 0));
        categoryList.setBorder(BorderFactory.createEtchedBorder());
        
        // 添加选择监听器
        categoryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadHelpContent(categoryList.getSelectedValue());
            }
        });

        // 创建内容显示区域
        contentArea = new JTextArea();
        contentArea.setEditable(false);
        contentArea.setWrapStyleWord(true);
        contentArea.setLineWrap(true);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建分隔面板
        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            new JScrollPane(categoryList),
            new JScrollPane(contentArea)
        );
        splitPane.setDividerLocation(150);
        
        add(splitPane, BorderLayout.CENTER);

        // 默认选中第一项
        categoryList.setSelectedIndex(0);
    }

    private void loadHelpContent(String category) {
        // TODO: 从数据库加载对应分类的帮助内容
        switch (category) {
            case "行李托运":
                contentArea.setText(
                    "行李托运规则：\n\n" +
                    "1. 托运行李限重：\n" +
                    "   - 普通旅客：20公斤\n" +
                    "   - 儿童票：10公斤\n\n" +
                    "2. 托运费用计算方式：\n" +
                    "   - 基础费用：￥20/件\n" +
                    "   - 超重费用：￥2/公斤\n\n" +
                    "3. 禁止托运物品：\n" +
                    "   - 易燃易爆物品\n" +
                    "   - 剧毒物品\n" +
                    "   - 腐蚀性物品\n" +
                    "   - 贵重物品\n\n" +
                    "4. 托运时间：\n" +
                    "   - 开车前2小时办理\n" +
                    "   - 到站后24小时内领取"
                );
                break;
            case "宠物托运":
                contentArea.setText(
                    "宠物托运规则：\n\n" +
                    "1. 可托运宠物类型：\n" +
                    "   - 犬类\n" +
                    "   - 猫类\n" +
                    "   - 其他小型宠物\n\n" +
                    "2. 托运要求：\n" +
                    "   - 需提供宠物健康证明\n" +
                    "   - 宠物必须装在专用笼具中\n" +
                    "   - 提供足够的食物和水\n\n" +
                    "3. 费用标准：\n" +
                    "   - 基础费用：￥50/只\n" +
                    "   - 笼具租赁：￥30/个\n\n" +
                    "4. 注意事项：\n" +
                    "   - 提前24小时预约\n" +
                    "   - 准备宠物相关证件"
                );
                break;
            case "退改签政策":
                contentArea.setText(
                    "退改签规则：\n\n" +
                    "1. 退票规则：\n" +
                    "   - 开车前48小时以上：全额退款\n" +
                    "   - 开车前24-48小时：收取5%手续费\n" +
                    "   - 开车前24小时内：收取10%手续费\n" +
                    "   - 开车前30分钟内：不予退票\n\n" +
                    "2. 改签规则：\n" +
                    "   - 同一车次：免费改签一次\n" +
                    "   - 不同车次：补差价\n" +
                    "   - 开车前30分钟内：不予改签\n\n" +
                    "3. 特殊情况：\n" +
                    "   - 列车晚点：可免费退票\n" +
                    "   - 旅客患病：凭医院证明办理"
                );
                break;
            case "系统使用说明":
                contentArea.setText(
                    "系统使用指南：\n\n" +
                    "1. 查询车票：\n" +
                    "   - 选择出发地和目的地\n" +
                    "   - 选择出行日期\n" +
                    "   - 点击查询按钮\n\n" +
                    "2. 购买车票：\n" +
                    "   - 选择合适的车次\n" +
                    "   - 选择乘车人\n" +
                    "   - 确认订单支付\n\n" +
                    "3. 个人中心：\n" +
                    "   - 查看订单记录\n" +
                    "   - 管理常用乘客\n" +
                    "   - 查看账户余额\n\n" +
                    "4. 其他功能：\n" +
                    "   - 在线退票\n" +
                    "   - 在线改签\n" +
                    "   - 查看系统公告"
                );
                break;
            default:
                contentArea.setText(
                    "其他帮助信息：\n\n" +
                    "1. 紧急联系方式：\n" +
                    "   - 客服电话：400-123-4567\n" +
                    "   - 服务时间：7:00-23:00\n\n" +
                    "2. 投诉建议：\n" +
                    "   - 在线提交\n" +
                    "   - 电话反馈\n\n" +
                    "3. 常见问题：\n" +
                    "   - 账户相关\n" +
                    "   - 订票相关\n" +
                    "   - 支付相关"
                );
                break;
        }
    }
} 