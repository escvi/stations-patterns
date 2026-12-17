package by.bch.stations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Проверка нового формата json (вариант 3). */
class JsonFormatTest {
    @Test
    void jsonFormat() {
        List<Station> stations = List.of(
                new Station("Речица", StationType.FREIGHT, 8),
                new Station("Гомель-Пассажирский", StationType.PASSENGER, 4));

        String expected = "[\n"
                + "  {\"name\": \"Речица\", \"type\": \"FREIGHT\", \"tracks\": 8},\n"
                + "  {\"name\": \"Гомель-Пассажирский\", \"type\": \"PASSENGER\", \"tracks\": 4}\n"
                + "]";

        assertEquals(expected, new ReportPrinter().print(stations, "json"));
    }
}
