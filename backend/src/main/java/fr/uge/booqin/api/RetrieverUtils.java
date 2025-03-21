package fr.uge.booqin.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static fr.uge.booqin.api.BookAPIAdapter.TIMEOUT;

@Slf4j
public class RetrieverUtils {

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
                    .timeout(TIMEOUT)
                    .onErrorComplete()
                    .block());
        } catch (WebClientRequestException | WebClientResponseException e) {
            // happens sometimes with open library
            // WebClientRequestException "Connection prematurely closed BEFORE response"
            log.warn("Error while getting a cover from {}", link, e);
            return Optional.empty();
        }
    }
}
