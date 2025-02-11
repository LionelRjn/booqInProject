package fr.uge.booqin.hibernate.entity.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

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

    private Instant creation;
    private Instant expiration;
    private Instant activation;
    @Pattern(regexp = "^[0-9]+$", message = "Le code ne peut contenir que des chiffres.")
    private String code;
    @OneToOne(cascade = CascadeType.ALL)
    private User user;


}
