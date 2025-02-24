package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.controller.book.RegisterBookController;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Objects;

public class GoogleBooksAPI implements BookAPIAdapter {
    private final static String GOOGLE_BOOKS_API_BASE_URL = "https://www.googleapis.com/books/v1/volumes";
    private final WebClient webClient;

    public GoogleBooksAPI(WebClient webClient) {
        this.webClient = Objects.requireNonNull(webClient);
    }

    private record ImageLink(String smallThumbnail, String thumbnail) {

    }

    private record IndustryIdentifier(String type, String identifier) {

    }

    private record VolumeInfo(
            String title,
            List<String> authors,
            String publisher,
            String publishedDate,
            String description,
            List<IndustryIdentifier> industryIdentifiers,
            int pageCount,
            List<String> categories,
            ImageLink imageLinks,
            String language) {

    }

    private record Item(VolumeInfo volumeInfo) {

    }

    private record QueryInfo(int totalItems, List<Item> items) {

    }

    @Override
    public List<BookInfos> searchBooks(RegisterBookController.BookCriteria criteria) {
        var requestURL = UriComponentsBuilder.fromUriString(GOOGLE_BOOKS_API_BASE_URL)
                .queryParam("q", BookAPIAdapter.buildQueryParameters(criteria, QueryParametersStrategy.GOOGLE_BOOKS_QUERY_PARAMETERS))
                .queryParam("langRestrict", "en")
                .queryParam("printType", "books")
                .toUriString();
        System.out.println(requestURL);
        var infos = webClient.get()
                .uri(requestURL)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<QueryInfo>() {})
                .block();
        System.out.println(infos);
        System.out.println(infos.items().size());
        return null;
    }
}
