package fr.uge.booqin.hibernate.entity.book;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

///  Represents an author entity in the database.
///
/// ### Table Mapping
/// - **Table Name**: `Authors`
/// - **Primary Key**: `id` (auto-generated)
///
/// ### Fields
/// - `id` *(Long, primary key, auto-generated)*: The unique identifier of the author.
/// - `name` *(String, required, max 255 chars, unique)*: The full name of the author.
@Entity
@Table(name = "Authors")
@Getter
@Setter
@NoArgsConstructor
public class Author {
    /// Maximum author name length allowed.
    public static final int MAX_AUTHOR_NAME_LENGTH = 255;

    @Id
    @GeneratedValue
    private Long id;

    @Column(length = MAX_AUTHOR_NAME_LENGTH, unique = true)
    private String name;

    @Version
    private Long version;

    /// Creates a new `Author` instance with the given name.
    ///
    /// @param name The full name of the author (required).
    /// @throws NullPointerException if `name` is `null`.
    public Author(String name) {
        this.name = Objects.requireNonNull(name).trim();
    }

    /// Returns a string representation of the author.
    ///
    /// @return The name of the author.
    @Override
    public String toString() {
        return name;
    }
}
