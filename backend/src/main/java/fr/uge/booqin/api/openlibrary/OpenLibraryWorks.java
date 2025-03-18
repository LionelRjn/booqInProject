package fr.uge.booqin.api.openlibrary;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

import static fr.uge.booqin.api.BookAPIAdapter.TIMEOUT;
import static fr.uge.booqin.api.openlibrary.OpenLibraryAPI.OPEN_LIBRARY_BASE_URL;

@Slf4j
class OpenLibraryWorks {

    record WorksInfos(
            @JsonDeserialize(using = OpenLibraryDeserializers.DescriptionDeserializer.class)
            String description,
            @JsonDeserialize(using = OpenLibraryDeserializers.AuthorPageKeys.class)
            @JsonProperty("authors")
            List<String> authorKeys,// when searching for a book by its ISBN
            @JsonProperty("subjects")
            List<String> categories) {

    }

    static WorksInfos retrieveWorksInfos(WebClient webClient, String worksPage) {
        var worksURI = OPEN_LIBRARY_BASE_URL + worksPage + ".json";
        try {
            return webClient.get()
                    .uri(worksURI)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<WorksInfos>() {})
                    .timeout(TIMEOUT)
                    .onErrorComplete()
                    .block();
        } catch (WebClientResponseException e) {
            log.warn("Error while retrieving works infos from {}", worksURI, e);
            return null;
        }
    }
}
