package fr.uge.booqin.hibernate.entity.user;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @NotBlank(message = "City is missing")
    private String city;
    @NotBlank(message = "Street name is missing")
    private String streetName;
    @Min(value = 0, message = "Street number can't be negativ")
    private int streetNumber;
    @Min(value = 0, message = "Zip code Can't be negativ")
    private int zipCode;
    @NotNull(message = "Country is missing")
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

    @Override
    public String toString() {
        return streetNumber + " " + streetName + ", " + zipCode + " " + city + ", " + country;
    }
}