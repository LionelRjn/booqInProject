package fr.uge.booqin.model.user;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserValidationDTO {
    @Pattern(regexp = "^[0-9]+$", message = "Le code ne peut contenir que des chiffres.")
    private String code;
}