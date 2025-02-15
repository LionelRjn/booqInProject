package fr.uge.booqin.repository.collection;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.CategoryRepository;
import fr.uge.booqin.utils.MockCollectionUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.stream.StreamSupport;

@DataJpaTest
public class CollectionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private CollectionRepository collectionRepository;

    @BeforeEach
    public void setup() {
        collectionRepository.deleteAll(); // delete all data so we perform tests only on our test collections
    }

    @Test
    public void findByTitleContainingIgnoreCaseReturnsValidResultTest() {
        var c1 = collectionRepository.save(MockCollectionUtils.withTitle("Harry Potter"));
        var c2 = collectionRepository.save(MockCollectionUtils.withTitle("Les aventures de Harry potter vol.4"));
        var c3 = collectionRepository.save(MockCollectionUtils.withTitle("Hunger Games"));
        var result = collectionRepository.findByTitleContainingIgnoreCase("Harry Potter");
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.containsAll(List.of(c1, c2)));
    }

}
