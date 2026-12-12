import filius.gui.ZoomView;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class ZoomCableHitTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for(double scale : new double[]{.5,1.25,1.5,2,3}) {
                JLayeredPane content = new JLayeredPane();
                content.setPreferredSize(new Dimension(800,600));
                JPanel canvas = new JPanel();
                canvas.setBounds(0,0,800,600);
                int[] clicks = {0};
                canvas.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { clicks[0]++; } });
                content.add(canvas,Integer.valueOf(1));
                JLabel cablePreview = new JLabel("Cable preview");
                cablePreview.setBounds(100,100,150,80);
                content.add(cablePreview,Integer.valueOf(400));
                ZoomView view = new ZoomView(content);
                view.setZoom(scale);
                view.setSize(view.getPreferredSize());
                view.doLayout();
                Component overlay = view.getComponent(0);
                overlay.dispatchEvent(new MouseEvent(overlay,MouseEvent.MOUSE_PRESSED,0,InputEvent.BUTTON1_DOWN_MASK,
                        (int)(120*scale),(int)(120*scale),1,false,MouseEvent.BUTTON1));
                if(clicks[0]!=1) throw new AssertionError("Cable preview swallowed canvas click at zoom " + scale);
            }
            System.out.println("PASS: passive cable preview does not intercept clicks at 50/125/150/200/300 percent");
        });
        System.exit(0);
    }
}
