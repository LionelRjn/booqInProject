package fr.uge.jee.entity;

import javax.persistence.*;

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
    
    @OneToOne(optional = false, cascade = CascadeType.ALL)
    private Address address;
}