package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

@DataJpaTest
public class BookRepositoryTest {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    public void populateTestData() {
        bookRepository.deleteAll(); // delete all data so we perform tests only on our test books
        var testBooks = List.of(new Book());
        bookRepository.saveAll(testBooks);
    }

    @Test
    public void findByGlobalSearchTest() {

    }
}
