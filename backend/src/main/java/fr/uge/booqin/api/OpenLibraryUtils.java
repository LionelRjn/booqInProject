package fr.uge.booqin.api;

import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Set;

class OpenLibraryUtils {
    private static final String OPEN_LIBRARY_API_COVER_ID = "https://covers.openlibrary.org/b/id/";

    static byte[] retrieveCover(WebClient webClient, List<Integer> covers) {
        if (covers == null || covers.isEmpty()) {
            return null;
        }
        var coverId = covers.get(0);
        return webClient.get()
                .uri(OPEN_LIBRARY_API_COVER_ID + coverId + "-M.jpg") // -S (small), -M (medium), -L (large)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
    }

    static Set<String> retrieveCategories(List<String> categories) {
        if (categories == null) {
            return Set.of();
        }
        return Set.copyOf(categories);
    }

    static String retrieveISBN(List<String> isbn10, List<String> isbn13) {
        if (isbn13 != null && !isbn13.isEmpty()) {
            return isbn13.get(0);
        }
        if (isbn10 != null && !isbn10.isEmpty()) {
            return isbn10.get(0);
        }
        return null;
    }

    static String retrievePublisher(List<String> publisher) {
        if (publisher == null || publisher.isEmpty()) {
            return null;
        }
        return publisher.get(0);
    }

    static String retrieveAuthor(List<String> authors) {
        if (authors == null || authors.isEmpty()) {
            return null;
        }
        return authors.get(0);
    }
}
