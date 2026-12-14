package volodea.fruitful.image;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

@Component
public class ImageValidator {
    private static final long MAX_SIZE_BYTES = 5 * 1024 * 1024;
    private static final int MAX_DIMENSION = 8000;
    private static final byte[] JPEG_FORMAT = {
            (byte) 0xFF,
            (byte) 0xD8,
            (byte) 0xFF
    };
    private static final byte[] PNG_FORMAT = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    public ValidatedImage validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidImageException("Image is empty");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidImageException("Image is bigger than 5 MB");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new InvalidImageException("Cannot read image", e);
        }

        String format = detectFormat(bytes);
        checkDimensions(bytes);
        BufferedImage image = decode(bytes);
        return new ValidatedImage(encode(image, format), format);
    }

    private void checkDimensions(byte[] bytes) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                throw new InvalidImageException("Invalid image");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(in);
                if (reader.getWidth(0) > MAX_DIMENSION || reader.getHeight(0) > MAX_DIMENSION) {
                    throw new InvalidImageException("Image dimensions are too large");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new InvalidImageException("Invalid image", e);
        }
    }

    private String detectFormat(byte[] bytes) {
        if (startsWith(bytes, JPEG_FORMAT)) return "jpg";
        if (startsWith(bytes, PNG_FORMAT)) return "png";
        throw new InvalidImageException("Only JPEG and PNG images are allowed");
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) return false;
        }
        return true;
    }

    private BufferedImage decode(byte[] bytes) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            if (image == null) {
                throw new InvalidImageException("Invalid image");
            }
            return image;
        } catch (IOException e) {
            throw new InvalidImageException("Invalid image", e);
        }
    }

    private byte[] encode(BufferedImage image, String format) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (!ImageIO.write(image, format, out)) {
                throw new InvalidImageException("Cannot process image");
            }
            return out.toByteArray();
        } catch (IOException e) {
            throw new InvalidImageException("Cannot process image", e);
        }
    }
}
