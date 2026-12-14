package project.report;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.data.category.DefaultCategoryDataset;
import project.database.Statistics;

import java.awt.Color;
import java.awt.Font;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class Charts {
    private static final int PAGE_SIZE = 40;
    final List<JFreeChart> economy = new ArrayList<>();
    final JFreeChart leaders;
    final JFreeChart comparison;

    public Charts(Statistics stats) {
        var countries = stats.countries();
        for (int start = 0; start < countries.size(); start += PAGE_SIZE) {
            int end = Math.min(start + PAGE_SIZE, countries.size());
            economy.add(ranking(countries.subList(start, end),
                    "Экономика по странам за 2015 год, места " + (start + 1) + "–" + end));
        }
        leaders = ranking(stats.leaders(),
                "Лидеры по экономике в Латинской Америке, Карибском регионе и Восточной Азии");

        var data = new DefaultCategoryDataset();
        var closest = stats.closest();
        for (var factor : closest.factors()) {
            data.addValue(factor.value(), closest.country(), factor.name());
            data.addValue(factor.mean(), "Среднее", factor.name());
        }
        comparison = create(data, closest.country() + " и средние показатели Западной Европы и Северной Америки");
    }

    private static JFreeChart ranking(List<Statistics.Entry> entries, String title) {
        var data = new DefaultCategoryDataset();
        for (var entry : entries) data.addValue(entry.economy(), "Экономика", entry.country());
        return create(data, title);
    }

    private static JFreeChart create(DefaultCategoryDataset data, String title) {
        boolean comparison = data.getRowCount() > 1;
        var chart = ChartFactory.createBarChart(title, null, comparison ? null : "Economy (GDP per Capita)",
                data, PlotOrientation.HORIZONTAL, comparison, true, false);
        chart.setPadding(new RectangleInsets(12, 12, 12, 12));
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 20));
        if (comparison) chart.getLegend().setItemFont(new Font("SansSerif", Font.PLAIN, 16));
        var plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setOutlineVisible(false);
        plot.getDomainAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 16));
        plot.getDomainAxis().setLowerMargin(0.01);
        plot.getDomainAxis().setUpperMargin(0.01);
        if (!comparison) plot.getDomainAxis().setFixedDimension(200);
        plot.getRangeAxis().setRange(0, comparison ? 1.5 : 1.9);

        BarRenderer bars = (BarRenderer) plot.getRenderer();
        bars.setBarPainter(new StandardBarPainter());
        bars.setShadowVisible(false);
        bars.setItemLabelAnchorOffset(6);
        bars.setMaximumBarWidth(0.09);
        bars.setSeriesPaint(0, new Color(46, 103, 163));
        bars.setSeriesPaint(1, new Color(219, 126, 46));
        bars.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("0.00000")));
        bars.setDefaultItemLabelFont(new Font("SansSerif", Font.PLAIN, 15));
        bars.setDefaultItemLabelsVisible(true);

        return chart;
    }
}
