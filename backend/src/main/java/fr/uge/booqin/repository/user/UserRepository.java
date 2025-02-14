package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;


public interface UserRepository extends CrudRepository<User, String> {
    @Override
    Optional<User> findById(String s);

    Iterable<User> findByUsernameContainingIgnoreCase(String username);

    Optional<User> findByEmail(String mail);
}
