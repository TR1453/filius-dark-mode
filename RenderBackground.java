import filius.gui.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import javax.swing.SwingUtilities;

public class RenderBackground {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                ThemeManager.initialize();
                JBackgroundPanel panel = new JBackgroundPanel();
                panel.setBackgroundImage("gfx/allgemein/entwurfshg.png");
                panel.setSize(800, 360);
                BufferedImage image = new BufferedImage(800, 360, BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D graphics = image.createGraphics();
                panel.paint(graphics);
                graphics.dispose();
                ImageIO.write(image, "png", new File("target/dark-background-preview.png"));
                System.out.println("Rendered original Filius dot pattern with dark palette");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        System.exit(0);
    }
}
