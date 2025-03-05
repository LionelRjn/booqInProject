package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.user.UserValidation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserValidationRepository extends CrudRepository<UserValidation, Integer> {

    Optional<UserValidation> findByCode(String code);


}
