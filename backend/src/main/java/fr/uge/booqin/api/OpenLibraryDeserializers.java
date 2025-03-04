package fr.uge.booqin.api;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

class OpenLibraryDeserializers {
    private static final Pattern OPEN_LIBRARY_PUBLISHED_YEAR_PATTERN = Pattern.compile("\\b(\\d{4})\\b");

    static class DescriptionDeserializer extends JsonDeserializer<String> {
        @Override
        public String deserialize(JsonParser jsonParser, DeserializationContext ctxt) throws IOException {
            JsonNode node = jsonParser.getCodec().readTree(jsonParser);
            // When the description is a simple string
            if (node.isTextual()) {
                return node.asText();
            }
            // When the description is an object with a "value" field
            if (node.has("value")) {
                return node.get("value").asText();
            }
            return null;
        }
    }

    static class AuthorPageKeys extends JsonDeserializer<List<String>> {
        @Override
        public List<String> deserialize(JsonParser jsonParser, DeserializationContext ctxt) throws IOException {
            JsonNode node = jsonParser.getCodec().readTree(jsonParser);
            var authorKeys = new ArrayList<String>();
            if (node.isArray()) {
                for (var authorNode : node) {
                    if (authorNode.has("author")) {
                        authorKeys.add(authorNode.get("author").get("key").asText());
                    } else if (authorNode.has("key")) {
                        authorKeys.add(authorNode.get("key").asText());
                    }
                }
            }
            return authorKeys;
        }
    }

     static class PublishedYearDeserializer extends JsonDeserializer<Integer> {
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
            var matcher = OPEN_LIBRARY_PUBLISHED_YEAR_PATTERN.matcher(publishedDate);
            return matcher.find() ? Integer.parseInt(matcher.group(1)) : null;
        }
    }
}
