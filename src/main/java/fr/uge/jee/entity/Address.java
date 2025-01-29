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



    public Address(String city, String street_number, String number, String zipcode, String country) {
        this.id = id;
        this.city = city;
        this.street_number = street_number;
        this.number = number;
        this.zipcode = zipcode;
        this.country = country;
        this.user = user;
    }

    @OneToOne(optional = false, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private User user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getStreet_number() {
        return street_number;
    }

    public void setStreet_number(String street_number) {
        this.street_number = street_number;
    }

    public String getZipcode() {
        return zipcode;
    }

    public void setZipcode(String zipcode) {
        this.zipcode = zipcode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}