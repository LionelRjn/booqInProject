package fr.uge.booqin.api.googlebooks;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.uge.booqin.api.BookAPIAdapter;
import fr.uge.booqin.api.Deserializers;
import fr.uge.booqin.api.QueryParametersStrategy;
import fr.uge.booqin.api.RetrieverUtils;
import fr.uge.booqin.controller.book.BookInfos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class GoogleBooksAPI implements BookAPIAdapter {
    private static final String GOOGLE_BOOKS_API_BASE_URL = "https://www.googleapis.com/books/v1/volumes";
    private static final int MAX_RESULTS = 10;

    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleBooksAPI.class);

    private static final Duration TIMEOUT = Duration.ofSeconds(30L);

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
            @JsonDeserialize(using = Deserializers.PublishedYearDeserializer.class)
            @JsonProperty("publishedDate")
            Integer publishedYear,
            String description,
            List<IndustryIdentifier> industryIdentifiers,
            int pageCount,
            String printType,
            List<String> categories,
            ImageLink imageLinks,
            String language) {

    }

    private record Item(VolumeInfo volumeInfo) {

    }

    private record SearchQueryInfo(int totalItems, List<Item> items) {

    }

    private byte[] retrieveCover(ImageLink imageLinks) {
        if (imageLinks == null || imageLinks.thumbnail == null) {
            return null;
        }
        return RetrieverUtils.retrieveCover(webClient, imageLinks.thumbnail).orElse(null);
    }

    private String[] retrieveISBN(List<IndustryIdentifier> industryIdentifiers) {
        var isbn = new String[2];
        if (industryIdentifiers == null) {
            return isbn;
        }
        for (var identifier : industryIdentifiers) {
            switch (identifier.type) {
                case "ISBN_10" -> isbn[0] = identifier.identifier;
                case "ISBN_13" -> isbn[1] = identifier.identifier;
            }
        }
        return isbn;
    }

    private BookInfos retrieveBookInfos(VolumeInfo volumeInfo) {
        var title = volumeInfo.title;
        var author = RetrieverUtils.retrieveAuthor(volumeInfo.authors).orElse(null);
        var publisher = volumeInfo.publisher;
        var publishedYear = volumeInfo.publishedYear;
        var pagesCount = volumeInfo.pageCount;
        var isbn = retrieveISBN(volumeInfo.industryIdentifiers);
        var isbn10 = isbn[0];
        var isbn13 = isbn[1];
        var description = volumeInfo.description;
        var cover = retrieveCover(volumeInfo.imageLinks);
        var categories = RetrieverUtils.retrieveCategories(volumeInfo.categories);
        return new BookInfos(title, author, publisher, publishedYear, pagesCount, isbn10, isbn13, description, cover, categories);
    }

    private SearchResult convertToSearchResult(SearchQueryInfo queryInfo) {
        if (queryInfo == null || queryInfo.totalItems == 0 || queryInfo.items == null) {
            return EMPTY_SEARCH_RESULT;
        }
        var infosList = new ArrayList<BookInfos>(MAX_RESULTS);
        for (var item : queryInfo.items) {
            var bookInfos = retrieveBookInfos(item.volumeInfo);
            infosList.add(bookInfos);
        }
        return new SearchResult(queryInfo.totalItems, infosList);
    }

    @Override
    public SearchResult searchBooks(BookCriteria criteria) {
        var requestURL = UriComponentsBuilder.fromUriString(GOOGLE_BOOKS_API_BASE_URL)
                .queryParam("q", BookAPIAdapter.buildQueryRequest(criteria, QueryParametersStrategy.GOOGLE_BOOKS_QUERY_PARAMETERS))
                .queryParam("langRestrict", "en")
                .queryParam("printType", "books")
                .queryParam("startIndex", (criteria.page() - 1) * MAX_RESULTS)
                .queryParam("maxResults", MAX_RESULTS)
                // Google books doesn't want the space to be encoded with %20 but with +
                // Otherwise, we don't get the same search results as with curl or a web browser.
                .build(false) // and don't encode because letters like 'é' won't get recognized
                .toUriString()
                .replace(" ", "+");
        LOGGER.info(requestURL);
        var infos = webClient.get()
                .uri(requestURL)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<SearchQueryInfo>() {})
                .timeout(TIMEOUT)
                .onErrorComplete() // possible error : java.util.concurrent.TimeoutException
                .block();
        return convertToSearchResult(infos);
    }
}
