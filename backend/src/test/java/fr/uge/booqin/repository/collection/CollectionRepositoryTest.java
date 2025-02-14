package fr.uge.booqin.repository.collection;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.CategoryRepository;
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

    private BookCollection withTitle(String title) {
        BookCollection bookCollection = new BookCollection();
        bookCollection.setTitle(title);
        return bookCollection;
    }

    @Test
    public void findByTitleContainingIgnoreCaseReturnsValidResultTest() {
        var c1 = collectionRepository.save(withTitle("Harry Potter"));
        var c2 = collectionRepository.save(withTitle("Les aventures de Harry potter vol.4"));
        var c3 = collectionRepository.save(withTitle("Hunger Games"));
        var result = StreamSupport.stream(collectionRepository.findByTitleContainingIgnoreCase("Harry Potter").spliterator(), false).toList();
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.containsAll(List.of(c1, c2)));
    }

}
