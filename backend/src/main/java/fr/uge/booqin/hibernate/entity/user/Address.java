package fr.uge.booqin.hibernate.entity.user;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
}