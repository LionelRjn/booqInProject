package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.repository.user.UserValidationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.Mockito.*;

class UserValidationServiceTest {

    @Mock // Création d'un mock pour le repository
    private UserValidationRepository userValidationRepository;

    @Mock // Création d'un mock pour le service de messagerie
    private MailerService mailerService;

    @InjectMocks // Injection des mocks dans le service testé
    private UserValidationService userValidationService;

    @BeforeEach // Initialisation des mocks avant chaque test
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void whenRegisterValidation_thenShouldSaveValidationAndSendMail() {
        var user = new User();
        var validation = new UserValidation(user);

        userValidationService.registerValidation(user);

        // Vérifie que la méthode save du repository a été appelée une fois
        verify(userValidationRepository, times(1)).save(any(UserValidation.class));
        // Vérifie que la méthode sendConfirmationCode a été appelée une fois
        verify(mailerService, times(1)).sendConfirmationCode(any(UserValidation.class));
    }

    @Test
    void whenRegisterValidationTime_thenShouldActivateValidation() {
        String validationCode = "123456";
        var validation = new UserValidation(new User());
        // Simule le comportement du repository pour retourner une validation existante
        when(userValidationRepository.findByCode(validationCode)).thenReturn(Optional.of(validation));

        userValidationService.registerValidationTime(validationCode);

        // Vérifie que la validation a bien été activée
        Assertions.assertNotNull(validation.getActivated());
        // Vérifie que la méthode save du repository a été appelée une fois
        verify(userValidationRepository, times(1)).save(validation);
    }

    @Test
    void whenRegisterValidationTime_withInvalidCode_thenShouldThrowException() {
        String validationCode = "invalid";
        // Simule le comportement du repository pour retourner un Optional vide
        when(userValidationRepository.findByCode(validationCode)).thenReturn(Optional.empty());

        // Vérifie que l'appel à registerValidationTime avec un code invalide lève une exception
        Assertions.assertThrows(NoSuchElementException.class, () -> {
            userValidationService.registerValidationTime(validationCode);
        });
    }

    @Test
    void whenFindByCode_thenShouldReturnValidation() {
        String validationCode = "123456";
        var validation = new UserValidation(new User());
        // Simule le comportement du repository pour retourner une validation existante
        when(userValidationRepository.findByCode(validationCode)).thenReturn(Optional.of(validation));

        Optional<UserValidation> result = userValidationService.findByCode(validationCode);

        // check si le résultat est null et si la valeur correspond a la validation attendu
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(validation, result.get());
    }
}
