package project;

import project.csv.CsvParser;
import project.database.Database;
import project.database.Statistics;
import project.report.ChartWindow;
import project.report.Charts;
import project.report.ConsoleReport;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        Locale.setDefault(Locale.forLanguageTag("ru-RU"));
        var countries = CsvParser.read();
        Statistics stats;
        try (var db = DriverManager.getConnection("jdbc:sqlite:happiness.db")) {
            Database.save(db, countries);
            stats = Statistics.read(db);
        }

        ConsoleReport.print(stats);
        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> ChartWindow.show(new Charts(stats)));
        }
    }
}
