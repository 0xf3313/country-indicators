package project.database;

import project.model.Country;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Database {
    public static void save(Connection db, List<Country> countries) throws SQLException, IOException {
        try (var file = Database.class.getResourceAsStream("/schema.sql");
             var statement = db.createStatement()) {
            if (file == null) throw new IOException("Не найден schema.sql");
            String schema = new String(file.readAllBytes(), StandardCharsets.UTF_8);
            statement.execute("PRAGMA foreign_keys = ON");
            db.setAutoCommit(false);
            try {
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) statement.execute(sql);
                }
                // При повторном запуске заменяем данные в порядке зависимостей.
                statement.executeUpdate("DELETE FROM indicators");
                statement.executeUpdate("DELETE FROM countries");
                statement.executeUpdate("DELETE FROM regions");
                insert(db, countries);
                db.commit();
            } catch (SQLException e) {
                db.rollback();
                throw e;
            } finally {
                db.setAutoCommit(true);
            }
        }
    }

    private static void insert(Connection db, List<Country> countries) throws SQLException {
        try (var region = db.prepareStatement("INSERT OR IGNORE INTO regions(name) VALUES (?)");
             var country = db.prepareStatement(
                     "INSERT INTO countries VALUES (?, (SELECT id FROM regions WHERE name = ?))");
             var values = db.prepareStatement("INSERT INTO indicators VALUES (?,?,?,?,?,?,?,?,?,?,?)")) {
            for (Country c : countries) {
                region.setString(1, c.region());
                region.executeUpdate();
                country.setString(1, c.name());
                country.setString(2, c.region());
                country.executeUpdate();

                values.setString(1, c.name());
                values.setInt(2, c.rank());
                values.setDouble(3, c.score());
                values.setDouble(4, c.error());
                values.setDouble(5, c.economy());
                values.setDouble(6, c.family());
                values.setDouble(7, c.health());
                values.setDouble(8, c.freedom());
                values.setDouble(9, c.trust());
                values.setDouble(10, c.generosity());
                values.setDouble(11, c.residual());
                values.executeUpdate();
            }
        }
    }
}
