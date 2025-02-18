package fr.uge.booqin.hibernate.entity.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Random;

@Entity
@Table(name = "Validations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserValidation {
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant created;
    private Instant expired;
    private Instant activated;
    @Pattern(regexp = "^[0-9]+$", message = "Le code ne peut contenir que des chiffres.")
    private String code;
    @OneToOne(cascade = CascadeType.ALL)
    private User user;

    public UserValidation(User user) {
        Objects.requireNonNull(user);
        created = Instant.now();
        expired = created.plus(20, ChronoUnit.MINUTES);
        var random = new Random();
        var randomInt = random.nextInt(999999);
        code = String.format("%06d", randomInt);
        this.user = user;
    }


}
