package fr.uge.booqin.hibernate.entity.book;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "languages")
@Getter
@Setter
@NoArgsConstructor
public class Language {

    @Getter
    public enum LanguageType {
        ENGLISH("en"),
        FRENCH("fr"),
        SPANISH("es"),
        GERMAN("de"),
        ITALIAN("it"),
        CHINESE("cn"),
        JAPANESE("jp");

        private final String name;

        LanguageType(String name) {
            this.name = name;
        }
    }

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private LanguageType name;

    @ManyToMany(mappedBy = "languages")
    private Set<Book> books = new HashSet<>();

    public Language(LanguageType languageType) {
        this.name = languageType;
    }
}
