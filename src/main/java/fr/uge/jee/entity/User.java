package fr.uge.jee.entity;

import javax.persistence.*;
import java.util.List;

@Entity
public class User {
    @Id
    @GeneratedValue
    private Long id;
    private String firstname;
    private String lastname;
    private String email;
    private String password;
    private String username;
    
    @OneToOne(optional = false, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Address address;

    @OneToMany(mappedBy = "borrower", cascade = CascadeType.ALL)
    private List<Borrow> borrows;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Waiting> waiting;
}