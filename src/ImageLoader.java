import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class ImageLoader {

    public static BufferedImage loadImage(String path) {

        try {
            BufferedImage image = ImageIO.read(new File(path));

            if (image == null) {
                throw new IOException("Invalid image: " + path);
            }

            return image;

        } catch (IOException e) {

            throw new RuntimeException(
                "Cannot load image: " + path, e);
        }
    }
}
