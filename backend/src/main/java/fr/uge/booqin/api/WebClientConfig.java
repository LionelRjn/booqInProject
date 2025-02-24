package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.RegisterBookController;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient getWebClient(WebClient.Builder defaultBuilder) {
        return defaultBuilder.exchangeStrategies(ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024)).build()).build();
    }

    @Bean
    public GoogleBooksAPI getGoogleBooksAPI(WebClient webClient) {
        return new GoogleBooksAPI(webClient);
    }

    @Bean
    public CommandLineRunner testGoogleBooks(GoogleBooksAPI googleBooksAPI) {
        return args -> {
            googleBooksAPI.searchBooks(new RegisterBookController.BookCriteria("Harry Potter", "Rowling", null, null));
        };
    }

//    @Bean
//    public OpenLibraryAPI getOpenLibraryAPI(WebClient webClient) {
//        return new OpenLibraryAPI(webClient);
//    }
//
//    @Bean
//    public CommandLineRunner testOpenLibrary(OpenLibraryAPI openLibraryAPI) {
//        return args -> {
//            //openLibraryAPI.searchBooks(new RegisterBookController.BookCriteria("Harry Potter", "Rowling", null, null, 1));
//        };
//    }
}