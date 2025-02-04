package fr.uge.booqin.hibernate.entity.user;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "Users")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    private String username;
    private String firstname;
    private String lastname;
    private String email;
    private String password;
    
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Address address;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<BookCollection> collections = new ArrayList<>();

    @OneToMany(mappedBy = "owner")
    private List<Loan> loansGiven = new ArrayList<>();

    @OneToMany(mappedBy = "borrower")
    private List<Loan> loansReceived = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<UserFollow> followingUsers = new ArrayList<>();

    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    private List<UserFollow> followers = new ArrayList<>();

    public User(String username, String firstname, String lastname, String email, String password, Address address) {
        this.username = Objects.requireNonNull(username);
        this.firstname = Objects.requireNonNull(firstname);
        this.lastname = Objects.requireNonNull(lastname);
        this.email = Objects.requireNonNull(email);
        this.password = Objects.requireNonNull(password);
        this.address = Objects.requireNonNull(address);
    }
}