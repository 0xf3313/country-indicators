package project.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public record Statistics(List<Entry> countries, List<Entry> leaders, Comparison closest) {
    public record Entry(String country, String region, double economy) {}
    public record Factor(String name, double value, double mean) {}
    public record Comparison(String country, double distance, List<Factor> factors) {}

    public static Statistics read(Connection db) throws SQLException {
        var countries = ranking(db, """
                SELECT i.country, r.name AS region, AVG(i.economy) AS economy
                FROM indicators i
                JOIN countries c ON c.name = i.country
                JOIN regions r ON r.id = c.region_id
                GROUP BY i.country, r.name
                ORDER BY economy DESC, i.country
                """);

        var leaders = ranking(db, """
                SELECT i.country, r.name AS region, i.economy
                FROM indicators i
                JOIN countries c ON c.name = i.country
                JOIN regions r ON r.id = c.region_id
                WHERE r.name IN ('Latin America and Caribbean', 'Eastern Asia')
                ORDER BY i.economy DESC, i.country
                LIMIT 5
                """);
        return new Statistics(countries, leaders, closestToMean(db));
    }

    private static List<Entry> ranking(Connection db, String sql) throws SQLException {
        List<Entry> rows = new ArrayList<>();
        try (var statement = db.createStatement(); var result = statement.executeQuery(sql)) {
            while (result.next()) {
                rows.add(new Entry(result.getString("country"), result.getString("region"),
                        result.getDouble("economy")));
            }
        }
        if (rows.isEmpty()) throw new SQLException("Нет стран для рейтинга");
        return rows;
    }

    private static Comparison closestToMean(Connection db) throws SQLException {
        String sql = """
                WITH sample AS (
                    SELECT i.*
                    FROM indicators i
                    JOIN countries c ON c.name = i.country
                    JOIN regions r ON r.id = c.region_id
                    WHERE r.name IN ('Western Europe', 'North America')
                ),
                means AS (
                    SELECT AVG(economy) AS avg_economy, AVG(family) AS avg_family,
                           AVG(health) AS avg_health, AVG(freedom) AS avg_freedom,
                           AVG(trust) AS avg_trust, AVG(generosity) AS avg_generosity
                    FROM sample
                )
                SELECT s.*, m.*,
                       ABS(economy - avg_economy) + ABS(family - avg_family)
                     + ABS(health - avg_health) + ABS(freedom - avg_freedom)
                     + ABS(trust - avg_trust) + ABS(generosity - avg_generosity) AS distance
                FROM sample s CROSS JOIN means m
                ORDER BY distance, country
                LIMIT 1
                """;
        try (var statement = db.createStatement(); var row = statement.executeQuery(sql)) {
            if (!row.next()) throw new SQLException("Нет стран для сравнения");
            var factors = List.of(
                    new Factor("Экономика", row.getDouble("economy"), row.getDouble("avg_economy")),
                    new Factor("Семья", row.getDouble("family"), row.getDouble("avg_family")),
                    new Factor("Здоровье", row.getDouble("health"), row.getDouble("avg_health")),
                    new Factor("Свобода", row.getDouble("freedom"), row.getDouble("avg_freedom")),
                    new Factor("Доверие", row.getDouble("trust"), row.getDouble("avg_trust")),
                    new Factor("Щедрость", row.getDouble("generosity"), row.getDouble("avg_generosity")));
            return new Comparison(row.getString("country"), row.getDouble("distance"), factors);
        }
    }
}
