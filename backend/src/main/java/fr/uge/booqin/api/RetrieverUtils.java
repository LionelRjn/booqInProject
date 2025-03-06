package fr.uge.booqin.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class RetrieverUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(RetrieverUtils.class);

    public static Set<String> retrieveCategories(List<String> categories) {
        if (categories == null) {
            return Set.of();
        }
        return Set.copyOf(categories);
    }

    public static Optional<String> retrieveAuthor(List<String> authors) {
        if (authors == null || authors.isEmpty()) {
            return Optional.empty();
        }
        // We should check every author in the list, because it may not contain the one we searched for
        // (Google suggests other books by authors with similar names).
        // We'd have to use Levenshtein's distance or something else to compare it with the name of the author we're looking for.
        // For example, "Alix André" is written "André, Alix".

        // only get the first author :(
        return Optional.ofNullable(authors.get(0));
    }

    public static Optional<byte[]> retrieveCover(WebClient webClient, String link) {
        try {
            return Optional.ofNullable(webClient.get()
                    .uri(link)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block());
        } catch (WebClientRequestException e) {
            // happens sometimes with open library
            // "Connection prematurely closed BEFORE response"
            LOGGER.warn("Error while getting a cover from {}", link, e);
            return Optional.empty();
        }
    }
}
