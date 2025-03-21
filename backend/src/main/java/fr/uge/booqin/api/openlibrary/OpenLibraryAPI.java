package fr.uge.booqin.api.openlibrary;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.uge.booqin.api.BookAPIAdapter;
import fr.uge.booqin.api.QueryParametersStrategy;
import fr.uge.booqin.api.RetrieverUtils;
import fr.uge.booqin.controller.book.BookInfos;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Service
@Slf4j
public class OpenLibraryAPI implements BookAPIAdapter {
    static final String OPEN_LIBRARY_BASE_URL = "https://openlibrary.org";
    private static final String OPEN_LIBRARY_API_SEARCH_URL = OPEN_LIBRARY_BASE_URL + "/search.json";
    private static final int MAX_RESULTS = 10;

    private final WebClient webClient;

    public OpenLibraryAPI(WebClient webClient) {
        this.webClient = Objects.requireNonNull(webClient);
    }

    private record Docs(
            @JsonProperty("author_name")
            List<String> authors,
            @JsonProperty("cover_edition_key")
            String coverEditionKey,
            @JsonProperty("key")
            String worksKey,
            String title) {
    }

    private record SearchQueryInfo(int numFound, int start, int offset, List<Docs> docs) {

    }

    private BookInfos createBookInfos(List<String> authors, OpenLibraryBookPage.BookPageInfos bookPageInfos, OpenLibraryWorks.WorksInfos worksInfos) {
        var title = bookPageInfos.title();
        var author = RetrieverUtils.retrieveAuthor(authors).orElse(null);
        var publisher = OpenLibraryBookPage.retrievePublisher(bookPageInfos);
        var publishedYear = bookPageInfos.publishedYear();
        var pagesCount = bookPageInfos.pagesCount();
        var isbn = OpenLibraryBookPage.retrieveISBN(bookPageInfos);
        var isbn10 = isbn[0];
        var isbn13 = isbn[1];
        var description = worksInfos.description();
        var cover = OpenLibraryBookPage.retrieveCover(webClient, bookPageInfos);
        var categories = RetrieverUtils.retrieveCategories(worksInfos.categories());
        return new BookInfos(title, author, publisher, publishedYear, pagesCount, isbn10, isbn13, description, cover, categories);
    }

    private BookInfos retrieveBookInfos(List<String> authors, String bookEditionPageKey, String worksKey) {
        var bookPageInfos = OpenLibraryBookPage.retrieveBookPageInfos(webClient, bookEditionPageKey);
        var worksInfos = OpenLibraryWorks.retrieveWorksInfos(webClient, worksKey);
        if (bookPageInfos == null || worksInfos == null) {
            return null;
        }
        return createBookInfos(authors, bookPageInfos, worksInfos);
    }

    private BookInfos createPartialBookInfos(Docs doc) {
        var title = doc.title;
        var author = RetrieverUtils.retrieveAuthor(doc.authors).orElseThrow();
        log.warn("Creating partial book infos title={} author={}", title, author);
        return new BookInfos(title, author, null, null, null, null, null, null, null, Set.of());
    }

    private SearchResult retrieveSearchResult(SearchQueryInfo queryInfo) {
        if (queryInfo == null || queryInfo.numFound == 0 || queryInfo.docs == null) {
            return EMPTY_SEARCH_RESULT;
        }
        var infosList = new ArrayList<BookInfos>(MAX_RESULTS);
        for (var doc : queryInfo.docs) {
            if (doc.coverEditionKey == null) {
                var bestEdition = OpenLibraryBookEditions.searchPotentialBestEdition(webClient, doc.worksKey);
                if (bestEdition == null) {
                    infosList.add(createPartialBookInfos(doc));
                    continue;
                }
                log.info("Best edition for {} is {}", doc.worksKey, bestEdition);
                doc = new Docs(doc.authors, bestEdition.bookPage(), bestEdition.works().get(0).key(), doc.title);
            }
            var bookInfos = retrieveBookInfos(doc.authors, doc.coverEditionKey, doc.worksKey);
            if (bookInfos != null) {
                infosList.add(bookInfos);
            }
        }
        return new SearchResult(infosList.size(), infosList);
    }

    @Override
    public SearchResult searchByISBN(String isbn) {
        var bookPageInfos = OpenLibraryBookPage.retrieveByISBN(webClient, isbn);
        if (bookPageInfos == null || bookPageInfos.works().isEmpty()) {
            return EMPTY_SEARCH_RESULT;
        }
        var worksInfos = OpenLibraryWorks.retrieveWorksInfos(webClient, bookPageInfos.works().get(0).key());
        if (worksInfos == null || worksInfos.authorKeys().isEmpty()) {
            return EMPTY_SEARCH_RESULT;
        }
        var authorName = OpenLibraryAuthorPage.retrieveAuthorName(webClient, worksInfos.authorKeys().get(0));
        var bookInfos = createBookInfos(authorName != null ? List.of(authorName) : null, bookPageInfos, worksInfos);
        return new SearchResult(1, List.of(bookInfos));
    }

    @Override
    public SearchResult searchBooks(BookCriteria criteria) {
        if (StringUtils.hasText(criteria.isbn())) {
           return searchByISBN(criteria.isbn());
        }
        var requestURL = UriComponentsBuilder.fromUriString(OPEN_LIBRARY_API_SEARCH_URL)
                .queryParam("q", BookAPIAdapter.buildQueryRequest(criteria, QueryParametersStrategy.OPEN_LIBRARY_QUERY_PARAMETERS))
                .queryParam("language", "eng")
                .queryParam("page", criteria.page())
                .queryParam("limit", MAX_RESULTS)
                // Same constraints as Google Books
                .build(false)
                .toUriString()
                .replace(" ", "+");
        log.info(requestURL);
        try {
            var infos = webClient.get()
                    .uri(requestURL)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<SearchQueryInfo>() {})
                    .timeout(TIMEOUT)
                    .onErrorComplete()
                    .block();
            return retrieveSearchResult(infos);
        } catch (WebClientResponseException e) {
            // WebClientResponseException$InternalServerError: 500 Internal Server Error from GET
            log.warn("Error while retrieving search results", e);
            return EMPTY_SEARCH_RESULT;
        }
    }
}
