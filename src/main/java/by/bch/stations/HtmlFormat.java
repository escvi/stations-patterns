package by.bch.stations;

import java.util.List;

/** Формат HTML: маркированный список станций с числом путей. */
public class HtmlFormat implements ReportFormat {
    @Override
    public String format(List<Station> stations) {
        StringBuilder result = new StringBuilder();
        result.append("<ul>\n");
        for (Station station : stations) {
            result.append("<li>").append(station.getName()).append(" (")
                    .append(station.getTracks()).append(")</li>\n");
        }
        result.append("</ul>\n");
        return result.toString();
    }
}
