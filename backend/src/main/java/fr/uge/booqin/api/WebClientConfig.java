package fr.uge.booqin.api;

import fr.uge.booqin.service.book.BookService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.io.IOException;

@Configuration
public class WebClientConfig {

    @Bean
    WebClient getWebClient(WebClient.Builder defaultBuilder) {
        return defaultBuilder.exchangeStrategies(ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024)).build())
                .clientConnector(new ReactorClientHttpConnector(
                        // HTTP redirection (mainly used to download a book cover in Open Library)
                        HttpClient.create().compress(true).followRedirect(true)
                )).build();
    }

    @Bean
    public RandomBookRegister makeRandomBookRegister(BookService bookService, BookApiService bookApiService) throws IOException {
        try(var ressource = getClass().getClassLoader().getResourceAsStream("authors.txt")) {
            return RandomBookRegister.of(ressource, bookService, bookApiService);
        }
    }
}