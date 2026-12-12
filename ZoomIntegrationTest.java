import filius.Main;
import filius.gui.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class ZoomIntegrationTest {
    public static void main(String[] args) throws Exception {
        Main.main(new String[0]);
        SwingUtilities.invokeAndWait(() -> {
            try {
                GUIContainer gui = GUIContainer.getGUIContainer();
                JFrame frame = JMainFrame.getJMainFrame();
                ZoomView zoom = (ZoomView)gui.getScrollPane().getViewport().getView();
                if (gui.getKnotenItems().isEmpty()) throw new AssertionError("Existing network did not load");
                Point device = gui.getKnotenItems().get(0).getImageLabel().getLocation();
                Component source = frame.getContentPane();
                KeyEvent plus = new KeyEvent(source, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), InputEvent.CTRL_DOWN_MASK, KeyEvent.VK_PLUS, '+');
                KeyboardFocusManager.getCurrentKeyboardFocusManager().dispatchEvent(plus);
                if (zoom.getZoom() != 1.25) throw new AssertionError("Main app Ctrl+Plus did not zoom");
                frame.validate();
                BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = image.createGraphics();
                source.paint(graphics);
                graphics.dispose();
                ImageIO.write(image, "png", new File("target/zoom-integration.png"));
                gui.getMenu().selectMode(GUIMainMenu.MODUS_DOKUMENTATION);
                if (zoom.getZoom() != 1.25 || !(zoom.getParent() instanceof JViewport)) throw new AssertionError("Documentation mode zoom");
                gui.getMenu().selectMode(GUIMainMenu.MODUS_AKTION);
                if (zoom.getZoom() != 1.25 || !(zoom.getParent() instanceof JViewport)) throw new AssertionError("Simulation mode zoom");
                gui.getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);
                KeyEvent reset = new KeyEvent(source, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), InputEvent.CTRL_DOWN_MASK, KeyEvent.VK_0, '0');
                KeyboardFocusManager.getCurrentKeyboardFocusManager().dispatchEvent(reset);
                if (zoom.getZoom() != 1) throw new AssertionError("Main app Ctrl+0 reset");
                if (!device.equals(gui.getKnotenItems().get(0).getImageLabel().getLocation())) throw new AssertionError("Device model coordinates changed");
                gui.changeZoom(1);
                Component label = gui.getKnotenItems().get(0).getImageLabel();
                int px = (int)Math.round((label.getX() + label.getWidth()/2.0) * zoom.getZoom());
                int py = (int)Math.round((label.getY() + label.getHeight()/2.0) * zoom.getZoom());
                Component overlay = zoom.getComponent(0);
                overlay.dispatchEvent(new MouseEvent(overlay, MouseEvent.MOUSE_PRESSED, 0, InputEvent.BUTTON1_DOWN_MASK, px, py, 1, false, MouseEvent.BUTTON1));
                overlay.dispatchEvent(new MouseEvent(overlay, MouseEvent.MOUSE_DRAGGED, 0, InputEvent.BUTTON1_DOWN_MASK, px+50, py+25, 0, false, MouseEvent.NOBUTTON));
                overlay.dispatchEvent(new MouseEvent(overlay, MouseEvent.MOUSE_RELEASED, 0, 0, px+50, py+25, 1, false, MouseEvent.BUTTON1));
                Point moved = label.getLocation();
                if (!moved.equals(new Point(device.x+40, device.y+20))) throw new AssertionError("Real device drag at 125%: " + device + " -> " + moved);
                for (Window window : Window.getWindows()) window.dispose();
                System.out.println("PASS: existing network loads, actual app Ctrl+Plus/Ctrl+0 dispatcher, design/documentation/simulation modes and unchanged device coordinates");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        System.exit(0);
    }
}
