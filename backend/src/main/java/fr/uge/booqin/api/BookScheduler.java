package fr.uge.booqin.api;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@EnableScheduling
public class BookScheduler {

    private final RandomBookRegister randomBookRegister;

    public BookScheduler(RandomBookRegister randomBookRegister) {
        this.randomBookRegister = Objects.requireNonNull(randomBookRegister);
    }

    @Scheduled(cron = "0 0 8 * * *") // every day at 08:00 am
    //@Scheduled(cron = "0 * * * * *") // every minute, for testing
    public void registerBooks() {
        randomBookRegister.enrichDatabaseWithBooks();
    }
}
