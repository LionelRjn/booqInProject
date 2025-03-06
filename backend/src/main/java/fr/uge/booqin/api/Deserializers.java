package fr.uge.booqin.api;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.util.regex.Pattern;

public class Deserializers {
    public static class PublishedYearDeserializer extends JsonDeserializer<Integer> {
        private static final Pattern PUBLISHED_YEAR_PATTERN = Pattern.compile("\\b(\\d{4})\\b");

        @Override
        public Integer deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            JsonNode node = jsonParser.getCodec().readTree(jsonParser);
            var publishedDate = node.asText();
            if (publishedDate == null) {
                return null;
            }
            // An english date in open library can be written like :
            // https://openlibrary.org/help/faq/editing#publication-date
            // https://openlibrary.org/works/OL257943W/editions.json (publish_date field)
            // and others links
            // January 13, 2004
            // 2003
            // 26 June 1997
            // 2005-08
            // June 2002
            // 1998 January 5
            // 1996 August
            // 2008-12-01

            // Possible date format for Google Books :
            // 1999-10-01
            // 1999
            // 2022-01-05T00:00:00+01:00
            var matcher = PUBLISHED_YEAR_PATTERN.matcher(publishedDate);
            return matcher.find() ? Integer.parseInt(matcher.group(1)) : null;
        }
    }
}
