package project.report;

import project.database.Statistics;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class ConsoleReport {
    public static void print(Statistics stats) {
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        out.println("1. Экономика по странам за 2015 год");
        int rank = 1;
        for (var entry : stats.countries()) {
            out.printf("%3d. %-25s %.5f%n", rank++, entry.country(), entry.economy());
        }

        out.println();
        out.println("2. Латинская Америка и Карибы, Восточная Азия");
        rank = 1;
        for (var entry : stats.leaders()) {
            out.printf("%d. %-20s %-28s %.5f%n", rank++, entry.country(), entry.region(), entry.economy());
        }

        var closest = stats.closest();
        out.println();
        out.println("3. Западная Европа и Северная Америка");
        out.printf("Минимальная сумма отклонений у %s (%.5f)%n", closest.country(), closest.distance());
        out.printf("%-15s %10s %10s%n", "Фактор", closest.country(), "Среднее");
        for (var factor : closest.factors()) {
            out.printf("%-15s %10.5f %10.5f%n", factor.name(), factor.value(), factor.mean());
        }
    }
}
