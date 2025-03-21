package fr.uge.booqin.api.openlibrary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import static fr.uge.booqin.api.BookAPIAdapter.TIMEOUT;
import static fr.uge.booqin.api.openlibrary.OpenLibraryAPI.OPEN_LIBRARY_BASE_URL;

@Slf4j
class OpenLibraryAuthorPage {

    private record AuthorInfos(
            @JsonProperty("personal_name")
            String personalName,
            @JsonProperty("name")
            String name) {

    }

    private static AuthorInfos retrieveAuthorInfos(WebClient webClient, String authorPage) {
        var authorPageURI = OPEN_LIBRARY_BASE_URL + authorPage + ".json";
        try {
            return webClient.get()
                    .uri(authorPageURI)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<AuthorInfos>() {})
                    .timeout(TIMEOUT)
                    .onErrorComplete()
                    .block();
        } catch (WebClientResponseException e) {
            log.warn("Could not retrieve author infos from {}", authorPageURI, e);
            return null;
        }
    }

    static String retrieveAuthorName(WebClient webClient, String authorPage) {
        var authorInfos = retrieveAuthorInfos(webClient, authorPage);
        String authorName = null;
        if (authorInfos != null) {
            if (authorInfos.name != null) {
                authorName = authorInfos.name;
            } else if (authorInfos.personalName != null) {
                authorName = authorInfos.personalName;
            }
        }
        return authorName;
    }
}
