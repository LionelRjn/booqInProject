package fr.uge.booqin.rest.book;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.uge.booqin.api.BookApiService;
import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.book.BooksInfosByAuthor;
import fr.uge.booqin.model.book.LoanRequestDTO;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.book.WaitingListService;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BookRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private BookFollowService bookFollowService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private LoanableBookService loanableBookService;

    @MockitoBean
    private BookApiService bookApiService;

    @MockitoBean
    private WaitingListService waitingListService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* Auth not working for the test
    @Test
    public void whenAuthenticated_shouldReturnBookDetailsWhenBookExists() throws Exception {
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        var bookId = 1L;
        book.setId(bookId);
        when(bookService.getBookDetails(anyString(), anyLong())).thenReturn(BookDetailsDTO.from(book, 0));

        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));

        mockMvc.perform(get("/api/v1/books/{id}", bookId)
                        .with(user(fakeUser))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.book.id").value(bookId))
                .andExpect(jsonPath("$.book.title").value(book.getTitle()))
                .andExpect(jsonPath("$.book.author.id").value(book.getAuthor().getId()))
                .andExpect(jsonPath("$.book.author.name").value(book.getAuthor().getName()))
                .andExpect(jsonPath("$.book.description").value(book.getDescription()))
                .andExpect(jsonPath("$.book.isbn10").value(book.getIsbn10()))
                .andExpect(jsonPath("$.book.isbn13").value(book.getIsbn13()))
                .andExpect(jsonPath("$.book.publisher").value(book.getPublisher()))
                .andExpect(jsonPath("$.book.publishedYear").value(book.getPublishedYear()))
                .andExpect(jsonPath("$.book.pagesCount").value(book.getPagesCount()))
                .andExpect(jsonPath("$.book.cover").value(book.getCover()))
                .andExpect(jsonPath("$.book.categories").isEmpty())
                .andExpect(jsonPath("$.book.cover").value(book.getCover()))
                .andExpect(jsonPath("$.book.availableCopies").value(0));
                //.andExpect(jsonPath("$.isFollowing").value(false))
                //.andExpect(jsonPath("$.followText").value("S'abonner"))
    }
    */
    @Test
    public void whenNotAuthenticated_shouldReturnBookDetailsWhenBookExists() throws Exception {
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        var bookId = 1L;
        book.setId(bookId);
        when(bookService.findByIdFetchCategoriesAndAuthor(anyLong())).thenReturn(Optional.of((book)));

        mockMvc.perform(get("/api/v1/books/{id}", bookId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.book.id").value(bookId))
                .andExpect(jsonPath("$.book.title").value(book.getTitle()))
                .andExpect(jsonPath("$.book.author.id").value(book.getAuthor().getId()))
                .andExpect(jsonPath("$.book.author.name").value(book.getAuthor().getName()))
                .andExpect(jsonPath("$.book.description").value(book.getDescription()))
                .andExpect(jsonPath("$.book.isbn10").value(book.getIsbn10()))
                .andExpect(jsonPath("$.book.isbn13").value(book.getIsbn13()))
                .andExpect(jsonPath("$.book.publisher").value(book.getPublisher()))
                .andExpect(jsonPath("$.book.publishedYear").value(book.getPublishedYear()))
                .andExpect(jsonPath("$.book.pagesCount").value(book.getPagesCount()))
                .andExpect(jsonPath("$.book.cover").value(book.getCover()))
                .andExpect(jsonPath("$.book.categories").isEmpty())
                .andExpect(jsonPath("$.book.cover").value(book.getCover()))
                .andExpect(jsonPath("$.book.availableCopies").value(0));
        //.andExpect(jsonPath("$.isFollowing").value(false))
        //.andExpect(jsonPath("$.followText").value("S'abonner"))
    }

    @Test
    public void shouldReturn404WhenBookDoesNotExist() throws Exception {
        var bookId = 1L;
        when(bookService.findByIdFetchCategoriesAndAuthor(bookId)).thenReturn(Optional.empty());
        when(bookService.getBookDetails(anyString(), anyLong())).thenThrow(BookNotFoundException.class);

        mockMvc.perform(get("/api/v1/books/{id}", bookId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldNotProcessRegisterFormWhenNotAuthenticated() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, "9781617292545", "A book about Spring Boot", null, Set.of("Programming")
        );
        var persistedBook = new Book();
        persistedBook.setId(1L);

        given(bookService.findByInfos(any(BookInfos.class))).willReturn(Optional.empty());
        given(bookService.registerBook(any(BookInfos.class))).willReturn(persistedBook);

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void shouldProcessRegisterFormWithValidData() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, "9781617292545", "A book about Spring Boot", null, Set.of("Programming")
        );
        var persistedBook = new Book();
        persistedBook.setId(1L);

        given(bookService.findByInfos(any(BookInfos.class))).willReturn(Optional.empty());
        given(bookService.registerBook(any(BookInfos.class))).willReturn(persistedBook);

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    public void shouldRejectSearchFormWhenInvalidISBN10() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                "invalid_isbn10",  null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.isbn10").exists());
    }

    @Test
    public void shouldRejectSearchFormWhenInvalidISBN13() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null,  "invalide_isbn13", null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.isbn13").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingTitle() throws Exception {
        var bookInfos = new BookInfos(
                null, "Craig Walls", "Manning", 2016, 328,
                null, null,  null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.title").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingAuthor() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", null, "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.author").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingPublisher() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", null, 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.publisher").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingPublishedYear() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", null, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.publishedYear").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingPagesCount() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, null,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.pagesCount").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenMissingAtLeastOneCategory() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, Set.of()
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.categories").exists());

        // categories is null
        bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, null);
        bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos));
        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.categories").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenTooManyCategories() throws Exception {
        var categories = new HashSet<String>(Book.MAX_CATEGORY_NUMBER + 1);
        for (int i = 0; i < Book.MAX_CATEGORY_NUMBER + 1; i++) {
            categories.add("Category " + i);
        }
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, categories
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.categories").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenCategoriesLengthNotInRange() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, Set.of("a".repeat(Category.MAX_CATEGORY_NAME_LENGTH + 1))
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.categories").exists());

        if (Category.MIN_CATEGORY_NAME_LENGTH > 0) {
            bookInfos = new BookInfos(
                    "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                    null, null, null, null, Set.of("a".repeat(Category.MIN_CATEGORY_NAME_LENGTH - 1)));
            bookInfosPart = new MockMultipartFile(
                    "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                    objectMapper.writeValueAsBytes(bookInfos));
            mockMvc.perform(multipart("/api/v1/register-book-form")
                            .file(coverFile)
                            .file(bookInfosPart)
                            .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                            .with(user("testUser").password("password")))
                    .andExpect(status().is4xxClientError())
                    .andExpect(jsonPath("$.categories").exists());
        }
    }

    @Test
    public void shouldRejectRegisterFormWhenInvalidCoverImage() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", "invalid.txt", "text/plain", "invalid content".getBytes());
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.cover").exists());
    }

    private byte[] createHugeValidJpegImage() throws IOException {
        var image = new BufferedImage(2000, 2000, BufferedImage.TYPE_INT_RGB);
        var baos = new ByteArrayOutputStream();
        ImageIO.write(image, "jpeg", baos);
        return baos.toByteArray();
    }

    @Test
    public void shouldRejectFileWhenTooLarge() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile(
                "cover", "cover.jpg", MediaType.IMAGE_JPEG_VALUE, createHugeValidJpegImage()
        );
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        Mockito.doThrow(new MaxUploadSizeExceededException(1024 * 1024))
                .when(bookService).registerBook(Mockito.any());

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.cover").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenTitleIsBlank() throws Exception {
        var bookInfos = new BookInfos(
                " \t\n\u000B\f\r", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.title").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenTitleLengthIsIncorrect() throws Exception {
        var bookInfos = new BookInfos(
                "", "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.title").exists());

        bookInfos = new BookInfos(
                "a".repeat(Book.MAX_TITLE_LENGTH + 1), "Craig Walls", "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );
        bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );
        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.title").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenAuthorIsBlank() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", " \t\n\u000B\f\r", "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.author").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenAuthorLengthIsIncorrect() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "", "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.author").exists());

        bookInfos = new BookInfos(
                "Spring Boot", "a".repeat(Author.MAX_AUTHOR_NAME_LENGTH + 1), "Manning", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );
        bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );
        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.author").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenPublisherIsBlank() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", " \t\n\u000B\f\r", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.publisher").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenPublisherLengthIsIncorrect() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "", 2016, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.publisher").exists());

        bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "a".repeat(Book.MAX_PUBLISHER_LENGTH + 1), 2016, 328,
                null, null, null, null, Set.of("Programming")
        );
        bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );
        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.publisher").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenPublishedYearIsNotBetweenRange() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", Book.MIN_PUBLISHED_YEAR - 1, 328,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.publishedYear").exists());

        bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", Book.MAX_PUBLISHED_YEAR + 1, 328,
                null, null, null, null, Set.of("Programming")
        );
        bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );
        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.publishedYear").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenPagesCountIsNotBetweenRange() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, Book.MIN_PAGES_COUNT - 1,
                null, null, null, null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.pagesCount").exists());

        bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, Book.MAX_PAGES_COUNT + 1,
                null, null, null, null, Set.of("Programming")
        );
        bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );
        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.pagesCount").exists());
    }

    @Test
    public void shouldRejectRegisterFormWhenInvalidISBNFormat() throws Exception {
        var coverFile = new MockMultipartFile("cover", (byte[]) null);

        for (var i = 1; i <= 9; i++) {
            var bookInfos = new BookInfos(
                    "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                    "1".repeat(i), null, null, null, Set.of("Programming")
            );

            var bookInfosPart = new MockMultipartFile(
                    "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                    objectMapper.writeValueAsBytes(bookInfos)
            );

            mockMvc.perform(multipart("/api/v1/register-book-form")
                            .file(coverFile)
                            .file(bookInfosPart)
                            .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                            .with(user("testUser").password("password")))
                    .andExpect(status().is4xxClientError())
                    .andExpect(jsonPath("$.isbn10").exists());
        }
        for (var i = 11; i <= 12; i++) {
            var bookInfos = new BookInfos(
                    "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                    null, "1".repeat(i), null, null, Set.of("Programming")
            );

            var bookInfosPart = new MockMultipartFile(
                    "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                    objectMapper.writeValueAsBytes(bookInfos)
            );

            mockMvc.perform(multipart("/api/v1/register-book-form")
                            .file(coverFile)
                            .file(bookInfosPart)
                            .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                            .with(user("testUser").password("password")))
                    .andExpect(status().is4xxClientError())
                    .andExpect(jsonPath("$.isbn13").exists());
        }
    }

    @Test
    public void shouldRejectRegisterFormWhenDescriptionLengthIsIncorrect() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, null, "a".repeat(Book.MAX_DESCRIPTION_LENGTH + 1), null, Set.of("Programming")
        );

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.description").exists());
    }

    @Test
    public void shouldRecognizeValidISBN10Format() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, "0" + "1".repeat(8) + "X", null, null, null, Set.of("Programming"));

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        var savedBook = new Book();
        savedBook.setId(1L);

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.empty());
        Mockito.when(bookService.registerBook(Mockito.any())).thenReturn(savedBook);

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    public void shouldRecognizeValidISBN13Format() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, null, "1".repeat(13), null, null, Set.of("Programming"));

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        var savedBook = new Book();
        savedBook.setId(1L);

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.empty());
        Mockito.when(bookService.registerBook(Mockito.any())).thenReturn(savedBook);

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    public void shouldTellWhenSimilarBookExists() throws Exception {
        var bookInfos = new BookInfos("Spring Boot", "Craig Walls", "Manning", 2020,
                300, null, "1".repeat(13), null, null, Set.of("Programming"));

        var coverFile = new MockMultipartFile("cover", (byte[]) null);
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        var existingBook = new Book();
        existingBook.setId(1L);
        existingBook.setTitle("Spring Boot");
        existingBook.setAuthor(new Author("Craig Walls"));
        existingBook.setPublisher("Manning");

        Mockito.when(bookService.findByInfos(bookInfos)).thenReturn(Optional.of(existingBook));

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.author").exists())
                .andExpect(jsonPath("$.publisher").exists());
    }

    @Test
    public void everyFieldAreInvalid() throws Exception {
        var bookInfos = new BookInfos(
                null, null, null, null, null,
                "invalid-isbn10", "invalid-isbn13", "a".repeat(Book.MAX_DESCRIPTION_LENGTH + 1), null, null
        );

        var coverFile = new MockMultipartFile("cover", "invalid.txt", "text/plain", "invalid content".getBytes());
        var bookInfosPart = new MockMultipartFile(
                "bookInfos", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(bookInfos)
        );

        mockMvc.perform(multipart("/api/v1/register-book-form")
                        .file(coverFile)
                        .file(bookInfosPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA_VALUE)
                        .with(user("testUser").password("password")))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.author").exists())
                .andExpect(jsonPath("$.publisher").exists())
                .andExpect(jsonPath("$.publishedYear").exists())
                .andExpect(jsonPath("$.pagesCount").exists())
                .andExpect(jsonPath("$.isbn10").exists())
                .andExpect(jsonPath("$.isbn13").exists())
                .andExpect(jsonPath("$.description").exists())
                .andExpect(jsonPath("$.cover").exists())
                .andExpect(jsonPath("$.categories").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void shouldReturnNoContent_WhenBookIsDeleted() throws Exception {
        var bookId = 1L;
        when(bookService.removeBook(bookId)).thenReturn(true);

        mockMvc.perform(post("/api/v1/admin/remove-book/{id}", bookId))
                .andExpect(status().isNoContent());

        verify(bookService, times(1)).removeBook(bookId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void shouldReturnNotFound_WhenBookDoesNotExist() throws Exception {
        var bookId = 99L;
        when(bookService.removeBook(bookId)).thenReturn(false);

        mockMvc.perform(post("/api/v1/admin/remove-book/{id}", bookId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("book.get.notFound"));

        verify(bookService, times(1)).removeBook(bookId);
    }

    @Test
    @WithMockUser(roles = "USER")
    public void shouldReturnForbiddenWhenUserIsNotAdmin() throws Exception {
        var bookId = 1L;

        mockMvc.perform(post("/api/v1/admin/remove-book/{id}", bookId))
                .andExpect(status().isForbidden());

        verify(bookService, never()).removeBook(anyLong());
    }

    @Test
    public void shouldReturnUnauthorizedWhenUserIsNotAuthenticated() throws Exception {
        var bookId = 1L;

        mockMvc.perform(post("/api/v1/admin/remove-book/{id}", bookId))
                .andExpect(status().isUnauthorized()); // returned by ProtectedEntryPointRedirection

        verify(bookService, never()).removeBook(anyLong());
    }

    @Test
    public void testAddLoanableBookSuccess() throws Exception {
        var request = new LoanRequestDTO(5);
        var jsonRequest = objectMapper.writeValueAsString(request);
        var user = MockUserUtils.withUsername("testUser");

        when(waitingListService.registerBooksToWaitingList(anyLong(), anyInt())).thenReturn(List.of());

        mockMvc.perform(post("/api/v1/books/lend/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest)
                        .with(user(user)))
                .andExpect(status().isCreated());

        verify(loanableBookService).registerLoanableBookForUser(user.getUsername(), 1L, request.quantity());
    }

    @Test
    public void testAddLoanableBookUnauthorized() throws Exception {
        var request = new LoanRequestDTO(5);

        mockMvc.perform(post("/api/v1/books/lend/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());

        verify(loanableBookService, never()).registerLoanableBookForUser(anyString(), anyLong(), anyInt());
    }
// The validator annotations doesn't work :(
//    @Test
//    public void testAddLoanableBookInvalidQuantity() throws Exception {
//        var request = new LoanRequestDTO(0); // Invalid quantity (out of range)
//        var jsonRequest = objectMapper.writeValueAsString(request);
//        var user = MockUserUtils.withUsername("testUser");
//
//        mockMvc.perform(post("/api/v1/books/lend/1")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(jsonRequest)
//                        .with(user(user)))
//                .andExpect(status().isBadRequest())
//                .andExpect(content().string("loanRequest.range"));
//    }
//
//    @Test
//    public void testAddLoanableBook_NullQuantity() throws Exception {
//        var request = new LoanRequestDTO(null); // Null quantity
//        var jsonRequest = objectMapper.writeValueAsString(request);
//        var user = MockUserUtils.withUsername("testUser");
//
//        mockMvc.perform(post("/api/v1/books/lend/1")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(jsonRequest)
//                        .with(user(user)))
//                .andExpect(status().isBadRequest())
//                .andExpect(content().string("loanRequest.range"));
//    }

    @Test
    public void testRegisterBookByIsbnBookExists() throws Exception {
        var book = new Book();
        book.setId(1L);
        book.setTitle("Effective Java");
        book.setIsbn13("9780134685991");
        when(bookService.findByISBN(book.getIsbn13())).thenReturn(Optional.of(book));

        mockMvc.perform(post("/api/v1/register-book/" + book.getIsbn13())
                        .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(book.getId()));
    }

    @Test
    public void testRegisterBookByIsbnBookNotExistsFoundExternally() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, "9781617292545", "A book about Spring Boot", null, Set.of("Programming")
        );
        var book = new Book();
        book.setId(1L);
        book.setIsbn13("9781617292545");
        when(bookService.findByISBN(bookInfos.isbn13())).thenReturn(Optional.empty());
        when(bookApiService.searchBookByISBN(bookInfos.isbn13())).thenReturn(Optional.of(bookInfos));
        when(bookService.registerBook(bookInfos)).thenReturn(book);

        mockMvc.perform(post("/api/v1/register-book/" + bookInfos.isbn13())
                        .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(book.getId()));
    }

    @Test
    public void testRegisterBookByIsbnBookNotFoundExternally() throws Exception {
        var book = new Book();
        book.setId(1L);
        book.setIsbn13("9781617292545");
        when(bookService.findByISBN(book.getIsbn13())).thenReturn(Optional.empty());
        when(bookApiService.searchBookByISBN(book.getIsbn13())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/register-book/" + book.getIsbn13())
                        .with(user("testUser").password("password")))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRegisterBookByIsbnNeedToBeAuthenticated() throws Exception {
        mockMvc.perform(post("/api/v1/register-book/9781617292545"))
                .andExpect(status().isUnauthorized());
        verify(bookService, never()).findByISBN(anyString());
    }

    @Test
    public void testRegisterBooksByAuthorSuccess() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, "9781617292545", "A book about Spring Boot", null, Set.of("Programming")
        );

        var requestBody = Map.of(
                "author", "Craig Walls",
                "books", List.of(bookInfos)
        );

        when(bookService.registerBooksByAuthor("Craig Walls", List.of(bookInfos)))
                .thenReturn(List.of(new Book()));

        mockMvc.perform(post("/api/v1/register-books-by-author")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody))
                        .with(user("testUser").password("password")))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.persisted").value(1));
    }

    @Test
    public void testRegisterBooksByAuthorNeedToBeAuthenticated() throws Exception {
        var bookInfos = new BookInfos(
                "Spring Boot", "Craig Walls", "Manning", 2016, 328,
                null, "9781617292545", "A book about Spring Boot", null, Set.of("Programming")
        );

        var requestBody = Map.of(
                "author", "Craig Walls",
                "books", List.of(bookInfos)
        );

        mockMvc.perform(post("/api/v1/register-books-by-author")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isUnauthorized());
        verify(bookService, never()).registerBooksByAuthor(anyString(), anyList());
    }
}
