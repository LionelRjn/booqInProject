package fr.uge.booqin;

import fr.uge.booqin.controller.book.GoogleBooksAPI;
import fr.uge.booqin.controller.book.OpenLibraryAPI;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class);
    }

    @Bean
    public MessageSource messageSource() {
        var messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    @Bean
    public LocalValidatorFactoryBean getValidator() {
        var bean = new LocalValidatorFactoryBean();
        bean.setValidationMessageSource(messageSource());
        return bean;
    }

    @Bean
    WebClient getWebClient(WebClient.Builder defaultBuilder) {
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
    public OpenLibraryAPI getOpenLibraryAPI(WebClient webClient) {
        return new OpenLibraryAPI(webClient);
    }

    @Bean
    public CommandLineRunner testGoogleBooks(GoogleBooksAPI googleBooksAPI) {
        return args -> {
            //googleBooksAPI.searchBooks(new RegisterBookController.BookCriteria("Harry Potter", "Rowling", null, null, 1));
        };
    }
    @Bean
    public CommandLineRunner testOpenLibrary(OpenLibraryAPI openLibraryAPI) {
        return args -> {
            //openLibraryAPI.searchBooks(new RegisterBookController.BookCriteria("Harry Potter", "Rowling", null, null, 1));
        };
    }
}