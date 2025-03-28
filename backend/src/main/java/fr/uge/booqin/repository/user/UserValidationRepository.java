package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.user.UserValidation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/// Repository for managing user validations.
///
/// Provides methods for:
/// - Finding validations by code
/// - Managing expired validations
///
/// Extends CrudRepository for basic CRUD operations.
@Repository
public interface UserValidationRepository extends CrudRepository<UserValidation, Integer> {

    /// Finds a user validation by its code.
    /// @param code The validation code to search for
    /// @return Optional containing the validation if found
    Optional<UserValidation> findByCode(String code);

    /// Retrieves expired and non-activated validations.
    /// @param now Current timestamp for comparison
    /// @return List of expired and non-activated validations
    List<UserValidation> findByExpiredBeforeAndActivatedIsNull(Instant now);
}
