package fr.uge.booqin.hibernate.entity.user;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

@Entity
@Table(name = "Users")
@Getter
@Setter
@NoArgsConstructor
public class User implements UserDetails {
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "Le nom d'utilisateur ne doit contenir que des lettres et chiffres.")
    private String username;

    @NotBlank(message = "Le prénom est obligatoire.")
    private String firstname;

    @NotBlank(message = "Le nom est obligatoire.")
    private String lastname;

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "L'email doit être valide.")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères.")
    private String password;

    @Valid
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Address address;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<BookCollection> collections = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private BookCollection likedCollection;

    @OneToMany(mappedBy = "owner")
    private List<Loan> loansGiven = new ArrayList<>(); // TODO: unused?

    @OneToMany(mappedBy = "borrower")
    private List<Loan> loansReceived = new ArrayList<>(); // TODO: unused?

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<UserFollow> followingUsers = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BookFollow> followingBooks = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CollectionFollow> followingCollections = new ArrayList<>();

    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL , fetch = FetchType.LAZY)
    private List<UserFollow> followers = new ArrayList<>();

    private boolean active = false;

    @OneToOne(cascade = CascadeType.ALL)
    private Authority authority;

    public User(String username, String firstname, String lastname, String email, String password, Authority authority, Address address) {
        this.username = Objects.requireNonNull(username);
        this.firstname = Objects.requireNonNull(firstname);
        this.lastname = Objects.requireNonNull(lastname);
        this.email = Objects.requireNonNull(email);
        this.password = Objects.requireNonNull(password);
        this.authority = authority;
        this.address = Objects.requireNonNull(address);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + authority.getAuthorityLevel()));
    }

    @Override
    public boolean isAccountNonExpired() {
        return active;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return active;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }

    /// Determines equality based on the `id` field.
    ///
    /// @param o The object to compare.
    /// @return `true` if the objects are equal, otherwise `false`.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User user)) {
            return false;
        }
        if (id == null) {
            return false;
        }
        return id.equals(user.id);
    }

    /// Computes the hash code based on the `id` field.
    ///
    /// @return The hash code of the user.
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }
}