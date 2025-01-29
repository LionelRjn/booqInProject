package fr.uge.jee.entity;
import javax.persistence.*;
@Entity
public class Address {
    @Id
    @GeneratedValue
    private Long id;
    private String city;
    private String number;
    private String street_number;
    private String zipcode;
    private String country;

    @OneToOne(optional = false, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private User user;
}