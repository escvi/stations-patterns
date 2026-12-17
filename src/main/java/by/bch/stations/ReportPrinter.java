package by.bch.stations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Формирует отчёт о станциях в разных форматах. */
public class ReportPrinter {
    private final Map<String, ReportFormat> formats = new HashMap<>();

    public ReportPrinter() {
        formats.put("text", new TextFormat());
        formats.put("csv", new CsvFormat());
        formats.put("html", new HtmlFormat());
        formats.put("json", new JsonFormat());
    }

    public String print(List<Station> stations, String format) {
        ReportFormat reportFormat = formats.get(format);
        if (reportFormat == null) {
            throw new IllegalArgumentException("Неизвестный формат: " + format);
        }
        return reportFormat.format(stations);
    }
}
