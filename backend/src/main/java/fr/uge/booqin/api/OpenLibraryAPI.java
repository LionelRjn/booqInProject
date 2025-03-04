package fr.uge.booqin.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.uge.booqin.controller.book.BookInfos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Service
public class OpenLibraryAPI implements BookAPIAdapter {
    static final String OPEN_LIBRARY_BASE_URL = "https://openlibrary.org";
    private static final String OPEN_LIBRARY_API_SEARCH_URL = OPEN_LIBRARY_BASE_URL + "/search.json";

    private static final int MAX_RESULTS = 10;

    private static final Logger LOGGER = LoggerFactory.getLogger(OpenLibraryAPI.class);

    private final WebClient webClient;

    public OpenLibraryAPI(WebClient webClient) {
        this.webClient = Objects.requireNonNull(webClient);
    }

    private record WorksInfos(
            @JsonDeserialize(using = OpenLibraryDeserializers.DescriptionDeserializer.class)
            String description,
            @JsonDeserialize(using = OpenLibraryDeserializers.AuthorPageKeys.class)
            @JsonProperty("authors")
            List<String> authorKeys,// when searching for a book by its ISBN
            @JsonProperty("subjects")
            List<String> categories) {

    }

    private record WorksKey (String key) {

    }

    private record BookPageInfos(
            List<Integer> covers,
            String title,
            List<String> publishers,
            @JsonProperty("number_of_pages")
            int pagesCount,
            @JsonDeserialize(using = OpenLibraryDeserializers.PublishedYearDeserializer.class)
            @JsonProperty("publish_date")
            Integer publishedDate,
            List<WorksKey> works, // when searching for a book by its ISBN
            @JsonProperty("isbn_10")
            List<String> isbn10,
            @JsonProperty("isbn_13")
            List<String> isbn13) {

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

    private WorksInfos retrieveWorksInfos(String worksPage) {
        return webClient.get()
                .uri(OPEN_LIBRARY_BASE_URL + worksPage + ".json")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<WorksInfos>() {})
                .block();
    }

    private BookPageInfos retrieveBookPageInfos(String coverEditionKey) {
        if (!coverEditionKey.startsWith("/books/")) {
            coverEditionKey = "/books/" + coverEditionKey;
        }
        return webClient.get()
                .uri(OPEN_LIBRARY_BASE_URL + coverEditionKey + ".json")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BookPageInfos>() {})
                .block();
    }

    private BookInfos createBookInfos(List<String> authors, BookPageInfos bookPageInfos, WorksInfos worksInfos) {
        var title = bookPageInfos.title;
        var author = OpenLibraryUtils.retrieveAuthor(authors);
        var publisher = OpenLibraryUtils.retrievePublisher(bookPageInfos.publishers);
        var publishedYear = bookPageInfos.publishedDate;
        var pagesCount = bookPageInfos.pagesCount;
        var isbn = OpenLibraryUtils.retrieveISBN(bookPageInfos.isbn10, bookPageInfos.isbn13);
        var description = worksInfos.description;
        var cover = OpenLibraryUtils.retrieveCover(webClient, bookPageInfos.covers);
        var categories = OpenLibraryUtils.retrieveCategories(worksInfos.categories);
        return new BookInfos(title, author, publisher, publishedYear, pagesCount, isbn, description, cover, categories);
    }

    private BookInfos retrieveBookInfos(List<String> authors, String bookEditionPageKey, String worksKey) {
        var bookPageInfos = retrieveBookPageInfos(bookEditionPageKey);
        var worksInfos = retrieveWorksInfos(worksKey);
        if (bookPageInfos == null || worksInfos == null) {
            return null;
        }
        return createBookInfos(authors, bookPageInfos, worksInfos);
    }

    private record Language(String key) {

    }

    private record Edition(
            @JsonDeserialize(using = OpenLibraryDeserializers.PublishedYearDeserializer.class)
            @JsonProperty("publish_date")
            Integer publishDate,
            @JsonProperty("key")
            String bookPage,
            List<WorksKey> works,
            List<Language> languages) {

    }

    private record EditionList(
            @JsonProperty("entries")
            List<Edition> editions) {

    }

    private Edition searchPotentialBestEdition(String worksPage) {
        var editions = webClient.get()
                .uri(OPEN_LIBRARY_BASE_URL + worksPage + "/editions.json")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<EditionList>() {})
                .block();
        if (editions == null) {
            return null;
        }
        // try to get the newest english edition of the book
        return editions.editions.stream()
                .filter(edition -> edition.languages != null
                        && edition.languages.stream().anyMatch(language -> language.key.equals("/languages/eng"))
                        && edition.publishDate != null)
                .max(Comparator.comparingInt(Edition::publishDate))
                .orElse(null);
    }

    private BookInfos createPartialBookInfos(Docs doc) {
        var title = doc.title;
        var author = OpenLibraryUtils.retrieveAuthor(doc.authors);
        LOGGER.warn("Creating partial book infos title={} author={}", title, author);
        return new BookInfos(title, author, null, null, null, null, null, null, Set.of());
    }

    private SearchResult retrieveSearchResult(SearchQueryInfo queryInfo) {
        if (queryInfo == null || queryInfo.numFound == 0 || queryInfo.docs == null) {
            return EMPTY_SEARCH_RESULT;
        }
        var infosList = new ArrayList<BookInfos>(MAX_RESULTS);
        for (var doc : queryInfo.docs) {
            if (doc.coverEditionKey == null) {
                var bestEdition = searchPotentialBestEdition(doc.worksKey);
                if (bestEdition == null) {
                    infosList.add(createPartialBookInfos(doc));
                    continue;
                }
                LOGGER.info("Best edition for {} is {}", doc.worksKey, bestEdition);
                doc = new Docs(doc.authors, bestEdition.bookPage, bestEdition.works.get(0).key, doc.title);
            }
            var bookInfos = retrieveBookInfos(doc.authors, doc.coverEditionKey, doc.worksKey);
            if (bookInfos != null) {
                infosList.add(bookInfos);
            }
        }
        return new SearchResult(queryInfo.numFound, infosList);
    }

    private record AuthorInfos(
            @JsonProperty("personal_name")
            String personalName,
            @JsonProperty("name")
            String name) {

    }

    private SearchResult searchByISBN(String ISBN) {
        var bookPageInfos = webClient.get()
                .uri(OPEN_LIBRARY_BASE_URL + "/isbn/" + ISBN + ".json")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<BookPageInfos>() {})
                .block();
        if (bookPageInfos == null || bookPageInfos.works.isEmpty()) {
            return EMPTY_SEARCH_RESULT;
        }
        var worksInfos = retrieveWorksInfos(bookPageInfos.works.get(0).key);
        if (worksInfos == null || worksInfos.authorKeys.isEmpty()) {
            return EMPTY_SEARCH_RESULT;
        }
        var author = webClient.get()
                .uri(OPEN_LIBRARY_BASE_URL + worksInfos.authorKeys.get(0) + ".json")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<AuthorInfos>() {})
                .block();
        String authorName = null;
        if (author != null) {
            if (author.name != null) {
                authorName = author.name;
            } else if (author.personalName != null) {
                authorName = author.personalName;
            }
        }
        var bookInfos = createBookInfos(authorName != null ? List.of(authorName) : null, bookPageInfos, worksInfos);
        return new SearchResult(1, List.of(bookInfos));
    }

    @Override
    public SearchResult searchBooks(BookCriteria criteria) {
        if (StringUtils.hasText(criteria.isbn())) {
           return searchByISBN(criteria.isbn());
        }
        var requestURL = UriComponentsBuilder.fromUriString(OPEN_LIBRARY_API_SEARCH_URL)
                .queryParam("q", BookAPIAdapter.buildQueryParameters(criteria, QueryParametersStrategy.OPEN_LIBRARY_QUERY_PARAMETERS))
                .queryParam("language", "eng")
                .queryParam("page", criteria.page())
                .queryParam("limit", MAX_RESULTS)
                // Same constraints as Google Books
                .build(false)
                .toUriString()
                .replace(" ", "+");
        LOGGER.info(requestURL);
        var infos = webClient.get()
                .uri(requestURL)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<SearchQueryInfo>() {})
                .block();
        return retrieveSearchResult(infos);
    }
}
