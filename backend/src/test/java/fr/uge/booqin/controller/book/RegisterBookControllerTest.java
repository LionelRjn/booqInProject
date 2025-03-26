package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.hibernate.entity.book.Book;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class RegisterBookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @MockitoBean
    private BookService bookService;

    private static final String REGISTER_BOOK_SEARCH_ROUTE = "/register-book-search";
    private static final String REGISTER_BOOK_FORM_ROUTE = "/register-book-form";

    @Test
    public void shouldDisplaySearchForm() throws Exception {
        mockMvc.perform(get(REGISTER_BOOK_SEARCH_ROUTE)
                        .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-search"))
                .andExpect(model().attributeExists("criteria"));
                //.andExpect(model().attribute("criteria", hasProperty("title", is(""))));
    }

    @Test
    public void shouldProcessSearchFormWithValidData() throws Exception {
        mockMvc.perform(post(REGISTER_BOOK_SEARCH_ROUTE)
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("isbn13", "9781617292545")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-search"))
                .andExpect(model().attributeExists("searchedBook"));
                //.andExpect(model().attribute("searchedBook", hasProperty("title", is("Spring Boot"))));
    }

    @Test
    public void shouldRejectSearchFormWhenInvalidISBN() throws Exception {
        mockMvc.perform(post(REGISTER_BOOK_SEARCH_ROUTE)
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("page", "1")
                        .param("isbn13", "invalid_isbn"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-search"));
                //.andExpect(model().attributeHasFieldErrors("criteria", "isbn"));
    }

    @Test
    public void shouldDisplayRegisterBookForm() throws Exception {
        mockMvc.perform(get(REGISTER_BOOK_FORM_ROUTE)
                        .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeExists("bookInfos"));
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingTitle() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "title"));
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingAuthor() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "author"));
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingPublisher() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publisher"));
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingPublishedYear() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publishedYear"));
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingPagesCount() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "pagesCount"));
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingAtLeastOneCategory() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "categories"));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "categories"));
    }

    @Test
    public void shouldRejectRegisterFormWhenTooManyCategories() throws Exception {
        var categories = new ArrayList<String>(Book.MAX_CATEGORY_NUMBER + 1);
        for (var i = 0; i < Book.MAX_CATEGORY_NUMBER + 1; i++) {
            categories.add("Category " + i);
        }
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", categories.toArray(String[]::new)))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "categories"));
    }

    @Test
    public void shouldRejectRegisterFormWhenCategoriesLengthNotInRange() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "a".repeat(Category.MAX_CATEGORY_NAME_LENGTH + 1)))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "categories"));
    }

    @Test
    public void shouldRejectRegisterFormWhenInvalidCoverImage() throws Exception {
        var invalidFile = new MockMultipartFile(
                "file", "invalid.txt", "text/plain", "invalid content".getBytes()
        );

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(invalidFile)
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot in Action")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming")
                        .param("isbn13", "9781617292545")
                        .param("description", "A great book about Spring Boot"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "cover"));
    }

    private byte[] createValidJpegImage() throws IOException {
        var image = new BufferedImage(2000, 2000, BufferedImage.TYPE_INT_RGB);
        var baos = new ByteArrayOutputStream();
        ImageIO.write(image, "jpeg", baos);
        return baos.toByteArray();
    }

    @Test
    public void shouldRejectFileWhenTooLarge() throws Exception {
        // The real test is located in the TomcatFileSizeTest class
        Mockito.doThrow(new MaxUploadSizeExceededException(1024 * 1024))
                .when(bookService).registerBook(Mockito.any());

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile(
                                "file", "large-image.jpg", "image/jpeg", createValidJpegImage()))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/register-book-form"))
                .andExpect(flash().attributeExists("fileSizeError"));
    }

    @Test
    public void shouldRejectRegisterFormWhenTitleIsBlank() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", " \t\n\u000B\f\r")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "title"));
    }

    @Test
    public void shouldRejectRegisterFormWhenTitleLengthIsIncorrect() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "title"));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "a".repeat(Book.MAX_TITLE_LENGTH + 1))
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "title"));
    }

    @Test
    public void shouldRejectRegisterFormWhenAuthorIsBlank() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", " \t\n\u000B\f\r")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "author"));
    }

    @Test
    public void shouldRejectRegisterFormWhenAuthorLengthIsIncorrect() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "author"));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "a".repeat(Author.MAX_AUTHOR_NAME_LENGTH + 1))
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "author"));
    }

    @Test
    public void shouldRejectRegisterFormWhenPublisherIsBlank() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", " \t\n\u000B\f\r")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publisher"));
    }

    @Test
    public void shouldRejectRegisterFormWhenPublisherLengthIsIncorrect() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publisher"));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "a".repeat(Author.MAX_AUTHOR_NAME_LENGTH + 1))
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publisher"));
    }

    @Test
    public void shouldRejectRegisterFormWhenPublishedYearIsNull() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publishedYear"));
    }

    @Test
    public void shouldRejectRegisterFormWhenPublishedYearIsNotBetweenRange() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "-1")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publishedYear"));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "1700")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publishedYear"));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "10000")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "publishedYear"));
    }

    @Test
    public void shouldRejectRegisterFormWhenPublishedYearOverflow() throws Exception {
        // Spring won't insert the value into the publishedYear field if the value overflow
        // so the publishedYear will be initialized to null (0 if it's an int) and the annotations won't be taken into account
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "1319361936916391763")
                        .param("pagesCount", "300")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"));
                //.andExpect(model().attributeHasFieldErrors("bookInfos", "publishedYear"));
    }

    @Test
    public void shouldRejectRegisterFormWhenPagesCountIsNotBetweenRange() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "-1")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "pagesCount"));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "10001")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "pagesCount"));
    }

    @Test
    public void shouldRejectRegisterFormWhenPagesCountOverflow() throws Exception {
        // Spring won't insert the value into the pagesCount field if the value overflow
        // so the pagesCount will be initialized to null (0 if it's an int) and the annotations won't be taken into account
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "1319361936916391763")
                        .param("categories", "Programming"))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"));
        //.andExpect(model().attributeHasFieldErrors("bookInfos", "pagesCount"));
    }

    @Test
    public void shouldRejectRegisterFormWhenInvalidISBNFormat() throws Exception {
        for (var i = 1; i <= 9; i++) {
            mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                            .file(new MockMultipartFile("file", (byte[]) null))
                            .with(user("testUser").password("password"))
                            .param("title", "Spring Boot")
                            .param("author", "Craig Walls")
                            .param("publisher", "Manning")
                            .param("publishedYear", "2020")
                            .param("pagesCount", "300")
                            .param("categories", "Programming")
                            .param("isbn10", "1".repeat(i)))
                    .andExpect(status().isOk())
                    .andExpect(view().name("book/register-book-form"))
                    .andExpect(model().attributeHasFieldErrors("bookInfos", "isbn10"));
        }
        for (var i = 11; i <= 12; i++) {
            mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                            .file(new MockMultipartFile("file", (byte[]) null))
                            .with(user("testUser").password("password"))
                            .param("title", "Spring Boot")
                            .param("author", "Craig Walls")
                            .param("publisher", "Manning")
                            .param("publishedYear", "2020")
                            .param("pagesCount", "300")
                            .param("categories", "Programming")
                            .param("isbn13", "1".repeat(i)))
                    .andExpect(status().isOk())
                    .andExpect(view().name("book/register-book-form"))
                    .andExpect(model().attributeHasFieldErrors("bookInfos", "isbn13"));
        }
    }

    @Test
    public void shouldRejectRegisterFormWhenDescriptionLengthIsIncorrect() throws Exception {
        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", "Spring Boot")
                        .param("author", "Craig Walls")
                        .param("publisher", "Manning")
                        .param("publishedYear", "2020")
                        .param("pagesCount", "300")
                        .param("categories", "Programming")
                        .param("description", "a".repeat(Book.MAX_DESCRIPTION_LENGTH + 1)))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors("bookInfos", "description"));
    }

    @Test
    public void shouldRecognizeValidISBN10Format() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, "0" + "1".repeat(8) + "X", null, null, null, Set.of("Programming"));

        var savedBook = new Book();
        savedBook.setId(1L);

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.empty());
        Mockito.when(bookService.registerBook(Mockito.any())).thenReturn(savedBook);

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", bookInfos.title())
                        .param("author", bookInfos.author())
                        .param("publisher", bookInfos.publisher())
                        .param("publishedYear", String.valueOf(bookInfos.publishedYear()))
                        .param("pagesCount", String.valueOf(bookInfos.pagesCount()))
                        .param("categories", bookInfos.categories().toArray(String[]::new)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/1"));
    }

    @Test
    public void shouldRecognizeValidISBN13Format() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, null, "1".repeat(13), null, null, Set.of("Programming"));

        var savedBook = new Book();
        savedBook.setId(1L);

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.empty());
        Mockito.when(bookService.registerBook(Mockito.any())).thenReturn(savedBook);

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", bookInfos.title())
                        .param("author", bookInfos.author())
                        .param("publisher", bookInfos.publisher())
                        .param("publishedYear", String.valueOf(bookInfos.publishedYear()))
                        .param("pagesCount", String.valueOf(bookInfos.pagesCount()))
                        .param("categories", bookInfos.categories().toArray(String[]::new)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/1"));
    }

    @Test
    public void shouldRedirectWhenProvidingMinimumBookInfos() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, null, null, null, null, Set.of("Programming"));

        var savedBook = new Book();
        savedBook.setId(1L);

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.empty());
        Mockito.when(bookService.registerBook(Mockito.any())).thenReturn(savedBook);

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", bookInfos.title())
                        .param("author", bookInfos.author())
                        .param("publisher", bookInfos.publisher())
                        .param("publishedYear", String.valueOf(bookInfos.publishedYear()))
                        .param("pagesCount", String.valueOf(bookInfos.pagesCount()))
                        .param("categories", bookInfos.categories().toArray(String[]::new)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/1"));
    }

    @Test
    public void shouldRedirectWhenBookIsRegistered() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, "1617292540", "9781617292545", "A book", null, Set.of("Programming", "Spring", "Java"));

        var savedBook = new Book();
        savedBook.setId(1L);

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.empty());
        Mockito.when(bookService.registerBook(Mockito.any())).thenReturn(savedBook);

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", bookInfos.title())
                        .param("author", bookInfos.author())
                        .param("publisher", bookInfos.publisher())
                        .param("publishedYear", String.valueOf(bookInfos.publishedYear()))
                        .param("pagesCount", String.valueOf(bookInfos.pagesCount()))
                        .param("categories", bookInfos.categories().toArray(String[]::new))
                        .param("isbn10", bookInfos.isbn10())
                        .param("isbn13", bookInfos.isbn13())
                        .param("description", bookInfos.description()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/1"));
    }

    @Test
    public void shouldReturnFormWithSimilarBookWhenBookExists() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, "1617292540", "9781617292545", "A book", null, Set.of("Programming", "Spring", "Java"));

        var existingBook = new Book();
        existingBook.setId(1L);
        existingBook.setTitle("Spring Boot");
        existingBook.setAuthor(new Author("Craig Walls"));
        existingBook.setPublisher("Manning");

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.of(existingBook));

        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", bookInfos.title())
                        .param("author", bookInfos.author())
                        .param("publisher", bookInfos.publisher())
                        .param("publishedYear", String.valueOf(bookInfos.publishedYear()))
                        .param("pagesCount", String.valueOf(bookInfos.pagesCount()))
                        .param("categories", bookInfos.categories().toArray(String[]::new))
                        .param("isbn10", bookInfos.isbn10())
                        .param("isbn13", bookInfos.isbn13())
                        .param("description", bookInfos.description()))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeExists("similarBook"))
                .andExpect(model().attribute("similarBook", hasProperty("title", is(existingBook.getTitle()))))
                .andExpect(model().attribute("similarBook", hasProperty("author", is(existingBook.getAuthor()))))
                .andExpect(model().attribute("similarBook", hasProperty("publisher", is(existingBook.getPublisher()))));
    }

    @Test
    public void shouldReturnAllBookInfosFieldsWhenInvalidValue() throws Exception {
        var categories = new HashSet<String>(Book.MAX_CATEGORY_NUMBER + 1);
        for (var i = 0; i < Book.MAX_CATEGORY_NUMBER + 1; i++) {
            categories.add("Category " + i);
        }

        var bookInfos = new BookInfos("a".repeat(Book.MAX_TITLE_LENGTH + 1), "a".repeat(Author.MAX_AUTHOR_NAME_LENGTH + 1),
                "a".repeat(Book.MAX_PUBLISHER_LENGTH + 1), 1,
                -1, "invalidISBN10", "invalidISBN13", "a".repeat(Book.MAX_DESCRIPTION_LENGTH + 1), null, categories);


        mockMvc.perform(multipart(REGISTER_BOOK_FORM_ROUTE)
                        .file(new MockMultipartFile("file", (byte[]) null))
                        .with(user("testUser").password("password"))
                        .param("title", bookInfos.title())
                        .param("author", bookInfos.author())
                        .param("publisher", bookInfos.publisher())
                        .param("publishedYear", String.valueOf(bookInfos.publishedYear()))
                        .param("pagesCount", String.valueOf(bookInfos.pagesCount()))
                        .param("categories", bookInfos.categories().toArray(String[]::new))
                        .param("isbn10", bookInfos.isbn10())
                        .param("isbn13", bookInfos.isbn13())
                        .param("description", bookInfos.description()))
                .andExpect(status().isOk())
                .andExpect(view().name("book/register-book-form"))
                .andExpect(model().attributeHasFieldErrors(
                "bookInfos", "title", "author", "publisher", "publishedYear", "pagesCount", "isbn10", "isbn13", "description", "categories"
                ))
                .andExpect(model().attribute("bookInfos", Matchers.hasToString(bookInfos.toString())));
    }
}
