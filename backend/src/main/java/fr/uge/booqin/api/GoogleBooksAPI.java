package fr.uge.booqin.api;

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
import java.util.Set;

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
            String publishedDate,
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

    private Set<String> retrieveCategories(List<String> categories) {
        if (categories == null) {
            return Set.of();
        }
        return Set.copyOf(categories);
    }

    private byte[] retrieveCover(ImageLink imageLinks) {
        if (imageLinks == null || imageLinks.thumbnail == null) {
            return null;
        }
        return webClient.get()
                .uri(imageLinks.thumbnail)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
    }

    private String retrieveISBN(List<IndustryIdentifier> industryIdentifiers) {
        if (industryIdentifiers == null) {
            return null;
        }
        for (var identifier : industryIdentifiers) {
            // "ISBN_10" or "ISBN_13"
            if (identifier.type.contains("ISBN")) {
                return identifier.identifier;
            }
        }
        return null;
    }

    private Integer retrievePublishedYear(String publishedDate) {
        if (publishedDate == null) {
            return null;
        }
        // possible date format :
        // 1999-10-01
        // 1999
        // 2022-01-05T00:00:00+01:00
        var matcher = PUBLISHED_YEAR_PATTERN.matcher(publishedDate);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : null;
    }

    private String retrieveAuthor(List<String> authors) {
        if (authors == null || authors.isEmpty()) {
            return null;
        }
        // We should check every author in the list, because it may not contain the one we searched for
        // (Google suggests other books by authors with similar names).
        // We'd have to use Levenshtein's distance or something else to compare it with the name of the author we're looking for.
        // For example, "Alix André" is written "André, Alix".
        return authors.get(0);
    }

    private BookInfos retrieveBookInfos(VolumeInfo volumeInfo) {
        var title = volumeInfo.title;
        var author = retrieveAuthor(volumeInfo.authors);
        var publisher = volumeInfo.publisher;
        var publishedYear = retrievePublishedYear(volumeInfo.publishedDate);
        var pagesCount = volumeInfo.pageCount;
        var isbn = retrieveISBN(volumeInfo.industryIdentifiers);
        var description = volumeInfo.description;
        var cover = retrieveCover(volumeInfo.imageLinks);
        var categories = retrieveCategories(volumeInfo.categories);
        return new BookInfos(title, author, publisher, publishedYear, pagesCount, isbn, description, cover, categories);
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
                .queryParam("q", BookAPIAdapter.buildQueryParameters(criteria, QueryParametersStrategy.GOOGLE_BOOKS_QUERY_PARAMETERS))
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
