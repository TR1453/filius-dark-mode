import filius.gui.ThemeManager;
import filius.gui.netzwerksicht.JDocuElement;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Render real documentation panels, including their inactive and translucent states. */
public class DocumentColorTest {
    static final Color[] COLORS = {
        new Color(.8f,.8f,.8f), new Color(.99f,.79f,.64f), new Color(.75f,1f,.86f),
        new Color(.82f,.91f,1f), new Color(1f,.79f,.79f), new Color(1f,1f,.89f)
    };
    static BufferedImage render(boolean dark) throws Exception {
        BufferedImage image = new BufferedImage(860, 720, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(ThemeManager.canvas());
        graphics.fillRect(0, 0, 860, 720);
        for (int i=0; i<COLORS.length; i++) {
            for (int state=0; state<2; state++) {
                JDocuElement box = new JDocuElement(false);
                box.setSize(400, 100);
                box.setColor(COLORS[i]);
                box.setEnabled(state == 1);
                Graphics2D cell = (Graphics2D) graphics.create(20 + state * 420, 20 + i * 115, 400, 100);
                box.paint(cell);
                cell.dispose();
                Color actual = new Color(image.getRGB(50 + state * 420, 50 + i * 115));
                if (dark) {
                    ThemeSmokeTest.contrast(ThemeManager.foreground(Color.BLACK), actual);
                    ThemeSmokeTest.contrast(ThemeManager.foreground(Color.WHITE), actual);
                    if (Math.max(actual.getRed(),Math.max(actual.getGreen(),actual.getBlue())) > 110)
                        throw new AssertionError("Documentation background is too bright: " + actual);
                }
                if (!box.getColor().equals(COLORS[i])) throw new AssertionError("Saved color was modified");
                JDocuElement text = new JDocuElement(true);
                text.setSize(380, 80);
                text.setFont(new Font("Dialog", Font.PLAIN, 14));
                text.setColor(Color.BLACK);
                text.setText("Aufgabe " + (i+1) + ": Netzwerk konfigurieren\nIP-Adresse und Subnetzmaske einstellen.\nVerbindung mit ping überprüfen.");
                text.setEnabled(false);
                // Complete the text area's deferred resize before this offscreen render.
                for (Component child : text.getComponents()) child.setBounds(0, 0, 380, 80);
                Graphics2D words = (Graphics2D) graphics.create(28 + state * 420, 28 + i * 115, 380, 80);
                text.paint(words);
                words.dispose();
                if (!text.getColor().equals(Color.BLACK)) throw new AssertionError("Saved text color changed");
            }
        }
        graphics.dispose();
        ImageIO.write(image, "png", new File("target/document-colors-" + (dark ? "dark" : "light") + ".png"));
        return image;
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                ThemeManager.initialize();
                render(true);
                ThemeManager.toggle();
                render(false);
                ThemeManager.toggle();
                render(true);
                System.out.println("PASS: actual documentation fills, six colors, both states, text contrast, mode switching and original model colors");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        System.exit(0);
    }
}
