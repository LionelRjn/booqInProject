package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.user.UserValidation;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface UserValidationRepository extends CrudRepository<UserValidation, Integer> {

    Optional<UserValidation> findByCode(String code);
}
