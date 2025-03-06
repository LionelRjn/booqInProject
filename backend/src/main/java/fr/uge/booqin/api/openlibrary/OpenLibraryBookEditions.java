package fr.uge.booqin.api.openlibrary;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.uge.booqin.api.Deserializers;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Comparator;
import java.util.List;

import static fr.uge.booqin.api.openlibrary.OpenLibraryAPI.OPEN_LIBRARY_BASE_URL;

class OpenLibraryBookEditions {

    private record Language(String key) {

    }

    record WorksKey (String key) {

    }

    record Edition(
            @JsonDeserialize(using = Deserializers.PublishedYearDeserializer.class)
            @JsonProperty("publish_date")
            Integer publishedYear,
            @JsonProperty("key")
            String bookPage,
            List<WorksKey> works,
            List<Language> languages) {

    }

    private record EditionList(
            @JsonProperty("entries")
            List<Edition> editions) {

    }

    private static EditionList retrieveAllEditions(WebClient webClient, String worksPage) {
        return webClient.get()
                .uri(OPEN_LIBRARY_BASE_URL + worksPage + "/editions.json")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<EditionList>() {})
                .block();
    }

    static Edition searchPotentialBestEdition(WebClient webClient, String worksPage) {
        var editions = retrieveAllEditions(webClient, worksPage);
        if (editions == null) {
            return null;
        }
        // get the latest english edition of the book
        return editions.editions.stream()
                .filter(edition -> edition.languages != null
                        && edition.languages.stream().anyMatch(language -> language.key.equals("/languages/eng"))
                        && edition.publishedYear != null)
                .max(Comparator.comparingInt(Edition::publishedYear))
                .orElse(null);
    }
}
