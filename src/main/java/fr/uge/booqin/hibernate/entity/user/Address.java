package fr.uge.booqin.hibernate.entity.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Table(name = "Addresses")
@Getter
@Setter
@NoArgsConstructor
public class Address {
    public enum Country {
        FRANCE, SPAIN, GERMANY, USA, UK
    }

    @Id
    @GeneratedValue
    private Long id;
    private String city;
    private String streetName;
    private int streetNumber;
    private int zipCode;
    private Country country;

    public Address(int streetNumber, String streetName, int zipCode, String city, Country country) {
        if (streetNumber < 0) {
            throw new IllegalArgumentException("streetNumber < 0");
        }
        this.streetNumber = streetNumber;
        this.streetName = Objects.requireNonNull(streetName);
        if (zipCode < 0) {
            throw new IllegalArgumentException("zipCode < 0");
        }
        this.zipCode = zipCode;
        this.city = Objects.requireNonNull(city);
        this.country = Objects.requireNonNull(country);
    }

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

    public int getStreetNumber() {
        return streetNumber;
    }

    public String getStreetName() {
        return streetName;
    }

    public void setStreetName(String streetName) {
        this.streetName = streetName;
    }

    public void setStreetNumber(int streetNumber) {
        this.streetNumber = streetNumber;
    }

    public int getZipCode() {
        return zipCode;
    }

    public void setZipCode(int zipcode) {
        this.zipCode = zipcode;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }
}