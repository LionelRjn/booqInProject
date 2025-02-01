package fr.uge.jee.hibernate.entity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Users")
public class User {
    @Id
    @GeneratedValue
    private Long id;
    private String firstname;
    private String lastname;
    private String email;
    private String password;
    private String username;
    
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Address address;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<BookCollection> collections = new ArrayList<>();

    @OneToMany(mappedBy = "borrower", cascade = CascadeType.ALL)
    private List<Borrow> borrows;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Waiting> waiting;

    public User() {

    }

    public User(String firstname, String lastname, String email, String password, String username, Address address, List<Borrow> borrows, List<Waiting> waiting) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.password = password;
        this.username = username;
        this.address = address;
        this.borrows = borrows;
        this.waiting = waiting;
    }
}