package fr.uge.booqin.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Objects;

public class RandomBookRegister {
    private final List<String> authors;

    private RandomBookRegister(List<String> authors) {
        this.authors = Objects.requireNonNull(authors);
    }

    public static RandomBookRegister of(InputStream ressource) throws IOException {
        try(var reader = new BufferedReader(new InputStreamReader(ressource))) {
            var authors = reader.lines().filter(line -> !line.isEmpty()).toList();
            return new RandomBookRegister(authors);
        }
    }
}
