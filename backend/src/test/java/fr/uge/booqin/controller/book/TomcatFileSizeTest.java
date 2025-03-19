package fr.uge.booqin.controller.book;

//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.core.io.ByteArrayResource;
//import org.springframework.test.web.reactive.server.WebTestClient;
//import org.springframework.http.MediaType;
//import org.springframework.http.client.MultipartBodyBuilder;
//
//import javax.imageio.ImageIO;
//import java.awt.image.BufferedImage;
//import java.io.ByteArrayOutputStream;
//import java.io.IOException;
//import java.util.regex.Pattern;
//
//import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
//
//@SpringBootTest(webEnvironment = RANDOM_PORT) // Launch a real Tomcat server
//@AutoConfigureMockMvc(addFilters = false)
//public class TomcatFileSizeTest {
//
//    @Autowired
//    private WebTestClient webTestClient;
//    // TODO: need to remove the book, author, category inserted during the test (else the test don't work a second time since the book is already present in the database)
//    @Test
//    public void shouldRedirectWithErrorMessageWhenFileTooLarge() throws IOException {
//        var largeFile = createValidJpegImage(1000, 1000); // TODO: 2MB image
//
//        var fileResource = new ByteArrayResource(largeFile) {
//            @Override
//            public String getFilename() {
//                return "test.jpg";
//            }
//        };
//
//        var bodyBuilder = new MultipartBodyBuilder();
//        bodyBuilder.part("file", fileResource).contentType(MediaType.IMAGE_JPEG);
//        bodyBuilder.part("title", "Spring Boot");
//        bodyBuilder.part("author", "Craig Walls");
//        bodyBuilder.part("publisher", "Manning");
//        bodyBuilder.part("publishedYear", 2020);
//        bodyBuilder.part("pagesCount", 300);
//        bodyBuilder.part("categories", "Programming");
//
//        webTestClient.post()
//                .uri("/register-book-form")
//                .contentType(MediaType.MULTIPART_FORM_DATA)
//                .bodyValue(bodyBuilder.build())
//                .exchange()
//                .expectStatus().is3xxRedirection()
//                .expectHeader().value("Location", location -> {
//                    Assertions.assertTrue(location.endsWith("/register-book-form"));
//                });
//    }
//
//    private byte[] createValidJpegImage(int width, int height) throws IOException {
//        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
//        var baos = new ByteArrayOutputStream();
//        ImageIO.write(image, "jpeg", baos);
//        return baos.toByteArray();
//    }
//
//    @Test
//    public void shouldAcceptFileWhenWithinSizeLimit() throws IOException {
//       var validImage = createValidJpegImage();
//
//        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
//        bodyBuilder.part("file", validImage)
//                .header("Content-Disposition", "form-data; name=file; filename=valid-image.jpg")
//                .contentType(MediaType.IMAGE_JPEG);
//        bodyBuilder.part("title", "Spring Booat");
//        bodyBuilder.part("author", "Craig Walls");
//        bodyBuilder.part("publisher", "Manning");
//        bodyBuilder.part("publishedYear", 2020);
//        bodyBuilder.part("pagesCount", 300);
//        bodyBuilder.part("categories", "Programming");
//        bodyBuilder.part("isbn", "9781617292545");
//        bodyBuilder.part("description", "A book");
//
//        webTestClient.post()
//                .uri("/register-book-form")
//                .contentType(MediaType.MULTIPART_FORM_DATA)
//                .bodyValue(bodyBuilder.build())
//                .exchange()
//                .expectStatus().is3xxRedirection()
//                .expectHeader().value("Location", location -> {
//                    var pattern = Pattern.compile(".*?/books/\\d+$");
//                    Assertions.assertTrue(pattern.matcher(location).matches());
//                });
//    }
//
//}
