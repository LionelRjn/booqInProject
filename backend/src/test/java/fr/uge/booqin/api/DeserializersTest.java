package fr.uge.booqin.api;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeserializersTest {

    @Test
    public void shouldExtractYearInAllKindsOfDateFormat() throws NoSuchFieldException, IllegalAccessException {
        var field = Deserializers.PublishedYearDeserializer.class.getDeclaredField("PUBLISHED_YEAR_PATTERN");
        field.setAccessible(true);
        var pattern = (Pattern) field.get(null);
        var dates = List.of(
                "January 13, 2004",
                "2004",
                "26 June 2004",
                "2004-08",
                "June 2004",
                "2004 January 5",
                "2004 August",
                "2004-12-01",
                "2004-01-05T00:00:00+01:00"
        );
        for (var date : dates) {
            var matcher = pattern.matcher(date);
            assertTrue(matcher.find());
            assertEquals(2004, Integer.parseInt(matcher.group(1)));
        }
    }
}
