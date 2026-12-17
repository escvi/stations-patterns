package by.bch.stations;

import java.util.List;

/** Формат JSON: массив объектов с полями name, type, tracks. */
public class JsonFormat implements ReportFormat {
    @Override
    public String format(List<Station> stations) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < stations.size(); i++) {
            if (i > 0) {
                result.append(",");
            }
            Station station = stations.get(i);
            result.append("\n  {\"name\": \"").append(escape(station.getName()))
                    .append("\", \"type\": \"").append(escape(station.getType().name()))
                    .append("\", \"tracks\": ").append(station.getTracks()).append("}");
        }
        if (!stations.isEmpty()) {
            result.append("\n");
        }
        result.append("]");
        return result.toString();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
