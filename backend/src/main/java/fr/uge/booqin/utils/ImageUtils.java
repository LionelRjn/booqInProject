package fr.uge.booqin.utils;

import org.springframework.context.annotation.Bean;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ImageUtils {
    private static final int IMAGE_WIDTH = 310;
    private static final int IMAGE_HEIGHT = 500;

    /// Checks if an uploaded file is an image.
    ///
    /// @param file The file to check.
    /// @return `true` if the file is an image, otherwise `false`.
    public static boolean isImage(MultipartFile file) {
        try {
            return ImageIO.read(file.getInputStream()) != null;
        } catch (IOException e) {
            return false;
        }
    }

    /// Resizes an uploaded image to `IMAGE_WIDTH x IMAGE_HEIGHT` pixels.
    ///
    /// @param originalImageData The byte array of the original image.
    /// @return A resized byte array of the image.
    /// @throws IOException If an error occurs while processing the image.
    public static byte[] resizeImage(byte[] originalImageData) throws IOException {
        var bais = new ByteArrayInputStream(originalImageData);
        var originalImage = ImageIO.read(bais);

        var scaledImage = originalImage.getScaledInstance(IMAGE_WIDTH, IMAGE_HEIGHT, Image.SCALE_SMOOTH);
        var resizedImage = new BufferedImage(IMAGE_WIDTH, IMAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);

        var g2d = resizedImage.createGraphics();
        g2d.drawImage(scaledImage, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT, null);
        g2d.dispose();

        var baos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, "jpg", baos);
        return baos.toByteArray();
    }
}
