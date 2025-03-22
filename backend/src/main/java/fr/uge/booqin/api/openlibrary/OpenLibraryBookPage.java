package fr.uge.booqin.api.openlibrary;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.uge.booqin.api.Deserializers;
import fr.uge.booqin.api.RetrieverUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

import static fr.uge.booqin.api.BookAPIAdapter.TIMEOUT;
import static fr.uge.booqin.api.openlibrary.OpenLibraryAPI.OPEN_LIBRARY_BASE_URL;

@Slf4j
class OpenLibraryBookPage {
    private static final String OPEN_LIBRARY_API_COVER_ID = "https://covers.openlibrary.org/b/id/";
    private static final String OPEN_LIBRARY_API_ISBN = OPEN_LIBRARY_BASE_URL + "/isbn/";

    record WorksKey (String key) {

    }

    record BookPageInfos(
            List<Integer> covers,
            String title,
            List<String> publishers,
            @JsonProperty("number_of_pages")
            int pagesCount,
            @JsonDeserialize(using = Deserializers.PublishedYearDeserializer.class)
            @JsonProperty("publish_date")
            Integer publishedYear,
            List<WorksKey> works, // when searching for a book by its ISBN
            @JsonProperty("isbn_10")
            List<String> isbn10,
            @JsonProperty("isbn_13")
            List<String> isbn13) {

    }

    static String[] retrieveISBN(BookPageInfos bookPageInfos) {
        var isbn = new String[2];
        if (bookPageInfos.isbn10 != null && !bookPageInfos.isbn10.isEmpty()) {
            isbn[0] = bookPageInfos.isbn10.get(0);
        }
        if (bookPageInfos.isbn13 != null && !bookPageInfos.isbn13.isEmpty()) {
            isbn[1] = bookPageInfos.isbn13.get(0);
        }
        return isbn;
    }

    static String retrievePublisher(BookPageInfos bookPageInfos) {
        if (bookPageInfos.publishers == null || bookPageInfos.publishers.isEmpty()) {
            return null;
        }
        return bookPageInfos.publishers.get(0);
    }

    static byte[] retrieveCover(WebClient webClient, BookPageInfos bookPageInfos) {
        if (bookPageInfos.covers == null || bookPageInfos.covers.isEmpty()) {
            return null;
        }
        var coverId = bookPageInfos.covers.get(0);
        var link = OPEN_LIBRARY_API_COVER_ID + coverId + "-M.jpg"; // -S (small), -M (medium), -L (large)
        return RetrieverUtils.retrieveCover(webClient, link).orElse(null);
    }

    static BookPageInfos retrieveByISBN(WebClient webClient, String isbn) {
        try {
            var uri = OPEN_LIBRARY_API_ISBN + isbn + ".json";
            log.info(uri);
            return webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<BookPageInfos>() {})
                    .timeout(TIMEOUT)
                    .onErrorComplete()
                    .block();
        } catch (WebClientResponseException e) {
            log.warn("Error while getting a book by its ISBN \"{}\" : {}", isbn, e.getMessage());
            return null;
        }
    }

    static BookPageInfos retrieveBookPageInfos(WebClient webClient, String coverEditionKey) {
        if (!coverEditionKey.startsWith("/books/")) {
            coverEditionKey = "/books/" + coverEditionKey;
        }
        var bookPageURI = OPEN_LIBRARY_BASE_URL + coverEditionKey + ".json";
        try {
            return webClient.get()
                    .uri(bookPageURI)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<BookPageInfos>() {})
                    .timeout(TIMEOUT)
                    .onErrorComplete()
                    .block();
        } catch (WebClientResponseException e) {
            log.warn("Error while retrieving book page infos from {}", bookPageURI, e);
            return null;
        }
    }
}
