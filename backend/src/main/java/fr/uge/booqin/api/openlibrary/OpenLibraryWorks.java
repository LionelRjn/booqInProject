package fr.uge.booqin.api.openlibrary;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static fr.uge.booqin.api.openlibrary.OpenLibraryAPI.OPEN_LIBRARY_BASE_URL;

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
        return webClient.get()
                .uri(OPEN_LIBRARY_BASE_URL + worksPage + ".json")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<WorksInfos>() {})
                .block();
    }
}
