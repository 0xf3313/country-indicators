package project.report;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.*;
import java.awt.*;

public class ChartWindow {
    public static void show(Charts charts) {
        JPanel pages = new JPanel(new GridLayout(0, 1));
        for (var chart : charts.economy) {
            pages.add(panel(chart));
        }
        pages.setPreferredSize(new Dimension(620, 1300 * charts.economy.size()));
        JScrollPane scroll = new JScrollPane(pages);
        scroll.getVerticalScrollBar().setUnitIncrement(30);

        UIManager.put("TabbedPane.tabInsets", new Insets(8, 12, 8, 12));
        JTabbedPane tabs = new JTabbedPane();
        tabs.setOpaque(true);
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 16));
        tabs.addTab("1. Экономика по странам", scroll);
        tabs.addTab("2. Лидеры двух регионов", panel(charts.leaders));
        tabs.addTab("3. Сравнение со средними", panel(charts.comparison));

        JFrame frame = new JFrame("Показатели стран за 2015 год");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(tabs);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setMinimumSize(new Dimension(Math.min(760, screen.width), Math.min(500, screen.height)));
        frame.setSize(Math.min(1100, screen.width), Math.min(780, screen.height));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static ChartPanel panel(JFreeChart chart) {
        var panel = new ChartPanel(chart, false, false, false, false, true);
        panel.setMaximumDrawWidth(4000);
        panel.setMaximumDrawHeight(2000);
        return panel;
    }
}
