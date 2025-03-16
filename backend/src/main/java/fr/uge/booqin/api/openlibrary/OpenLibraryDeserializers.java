package fr.uge.booqin.api.openlibrary;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

class OpenLibraryDeserializers {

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
}
