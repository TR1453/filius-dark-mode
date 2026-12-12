import filius.gui.ZoomView;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class ZoomTest {
    static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    static int key(JComponent source, int code, char ch, int modifiers) {
        return ZoomView.shortcut(new KeyEvent(source, KeyEvent.KEY_PRESSED, 0, modifiers, code, ch));
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JPanel content = new JPanel(null);
            content.setBackground(Color.BLACK);
            content.setPreferredSize(new Dimension(1000,800));
            JPanel target = new JPanel();
            target.setBackground(Color.RED);
            target.setBounds(100,80,100,60);
            content.add(target);
            Point[] points = new Point[3];
            target.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) { points[0] = e.getPoint(); }
                public void mouseReleased(MouseEvent e) { points[2] = e.getPoint(); }
            });
            target.addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) { points[1] = e.getPoint(); }
            });
            ZoomView view = new ZoomView(content);
            JViewport viewport = new JViewport();
            viewport.setSize(400,300);
            viewport.setView(view);
            viewport.setViewSize(view.getPreferredSize());
            viewport.setViewPosition(new Point(200,100));
            view.doLayout();
            view.setZoom(1.5);
            check(view.getPreferredSize().equals(new Dimension(1500,1200)), "Scaled scrollable bounds");
            check(viewport.getViewPosition().equals(new Point(400,225)), "Viewport center must remain at same model point");
            BufferedImage image = new BufferedImage(1500,1200,BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            view.paint(graphics);
            graphics.dispose();
            check(new Color(image.getRGB(155,125)).equals(Color.RED), "Scaled rendering at expected device position");
            check(new Color(image.getRGB(120,90)).equals(Color.BLACK), "Unscaled position must be empty");
            Component overlay = view.getComponent(0);
            overlay.dispatchEvent(new MouseEvent(overlay,MouseEvent.MOUSE_PRESSED,0,InputEvent.BUTTON1_DOWN_MASK,180,150,1,false,MouseEvent.BUTTON1));
            overlay.dispatchEvent(new MouseEvent(overlay,MouseEvent.MOUSE_DRAGGED,0,InputEvent.BUTTON1_DOWN_MASK,360,300,0,false,MouseEvent.NOBUTTON));
            overlay.dispatchEvent(new MouseEvent(overlay,MouseEvent.MOUSE_RELEASED,0,0,360,300,1,false,MouseEvent.BUTTON1));
            check(new Point(20,20).equals(points[0]), "Clicks must map to logical device coordinates");
            check(new Point(140,120).equals(points[1]) && points[1].equals(points[2]), "Drag/release must stay captured outside device bounds");
            check(target.getBounds().equals(new Rectangle(100,80,100,60)), "Zoom must preserve saved device geometry");
            int ctrl = InputEvent.CTRL_DOWN_MASK;
            check(key(target,KeyEvent.VK_PLUS,'+',ctrl)==1, "German plus key");
            check(key(target,KeyEvent.VK_EQUALS,'+',ctrl|InputEvent.SHIFT_DOWN_MASK)==1, "US plus key");
            check(key(target,KeyEvent.VK_ADD,'+',ctrl)==1, "Numpad plus");
            check(key(target,KeyEvent.VK_SUBTRACT,'-',ctrl)==-1, "Numpad minus");
            check(key(target,KeyEvent.VK_MINUS,'-',ctrl)==-1, "Main minus key");
            check(key(target,KeyEvent.VK_0,'0',ctrl)==2, "Reset shortcut");
            check(key(target,KeyEvent.VK_PLUS,'+',0)==0, "Plain plus must remain normal text input");
            view.setZoom(100);
            check(view.getZoom()==3, "Maximum zoom");
            view.setZoom(0);
            check(view.getZoom()==.5, "Minimum zoom");
            view.setZoom(1);
            check(!overlay.isVisible(), "100 percent uses original native input");
            check(view.getPreferredSize().equals(new Dimension(1000,800)), "Reset geometry");
            System.out.println("PASS: zoom rendering, scroll bounds and center, click/drag coordinates, unchanged document geometry, shortcuts and limits");
        });
        System.exit(0);
    }
}
