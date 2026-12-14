package project.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import project.model.Country;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {
    public static List<Country> read() throws IOException {
        List<Country> countries = new ArrayList<>();
        CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setTrim(true).get();
        var file = CsvParser.class.getResourceAsStream("/happiness_2015.csv");
        if (file == null) throw new IOException("Не найден happiness_2015.csv");
        try (var reader = new InputStreamReader(file, StandardCharsets.UTF_8); var csv = format.parse(reader)) {
            for (CSVRecord row : csv) {
                if (row.size() != 12 || row.get("Country").isBlank() || row.get("Region").isBlank()) {
                    throw new IOException("Ошибка в записи CSV №" + row.getRecordNumber());
                }
                countries.add(new Country(row.get("Country"), row.get("Region"),
                        Integer.parseInt(row.get("Happiness Rank")), number(row, "Happiness Score"),
                        number(row, "Standard Error"), number(row, "Economy (GDP per Capita)"),
                        number(row, "Family"), number(row, "Health (Life Expectancy)"),
                        number(row, "Freedom"), number(row, "Trust (Government Corruption)"),
                        number(row, "Generosity"), number(row, "Dystopia Residual")));
            }
        }
        if (countries.isEmpty()) throw new IOException("В CSV нет данных");
        return countries;
    }

    private static double number(CSVRecord row, String column) {
        double value = Double.parseDouble(row.get(column));
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Ошибка в поле " + column);
        return value;
    }
}
