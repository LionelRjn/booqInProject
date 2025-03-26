package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.repository.book.CategoryRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @Test
    public void shouldFindByNameIgnoreCase() {
        var category = "Programming";
        Mockito.when(categoryRepository.findByNameIgnoreCase(category)).thenReturn(Optional.of(new Category(category)));
        var foundCategory = categoryService.findByNameIgnoreCase(category);

        Assertions.assertTrue(foundCategory.isPresent());
        Assertions.assertTrue(category.equalsIgnoreCase(foundCategory.orElseThrow().getName()));
    }

    @Test
    public void shouldReturnEmptyWhenAuthorDoesNotExist() {
        var foundCategory = categoryService.findByNameIgnoreCase("Unknown Category");

        Assertions.assertTrue(foundCategory.isEmpty());
    }
}

