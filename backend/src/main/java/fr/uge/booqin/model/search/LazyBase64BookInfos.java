package fr.uge.booqin.model.search;

import fr.uge.booqin.hibernate.entity.book.Book;
import lombok.Getter;

import java.util.Base64;

public class LazyBase64BookInfos {
    @Getter
    private final Long bookId;
    @Getter
    private final String title;
    private String base64Image;
    private final byte[] image;

    public LazyBase64BookInfos(Book book) {
        bookId = book.getId();
        title = book.getTitle();
        image = book.getCover();
    }

    /**
     * Transform lazily book image byte array to base64 encoded string
     * @return base64 encoded image string if image from book is not null else returns null
     */
    public String getBase64Image() {
        if (base64Image == null && image != null) {
            base64Image = Base64.getEncoder().encodeToString(image);
        }
        return base64Image;
    }
}