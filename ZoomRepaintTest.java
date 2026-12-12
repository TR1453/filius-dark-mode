import filius.gui.ZoomView;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Regresses stale pixels and unscaled child-buffer paints during zoom/scroll/partial repaints. */
public class ZoomRepaintTest {
    static int directPaints;
    static int transformedPaints;
    static void paint(ZoomView view, BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        view.paint(graphics);
        graphics.dispose();
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JPanel content = new JPanel(null);
            content.setOpaque(false);
            content.setPreferredSize(new Dimension(800,600));
            JComponent item = new JComponent() {
                protected void paintComponent(Graphics graphics) {
                    if (isPaintingForPrint()) transformedPaints++; else directPaints++;
                    graphics.setColor(Color.ORANGE);
                    graphics.fillRect(0,0,getWidth(),getHeight());
                }
            };
            item.setDoubleBuffered(true);
            item.setBounds(100,80,100,60);
            content.add(item);
            ZoomView view = new ZoomView(content);
            view.setSize(1200,900);
            view.doLayout();
            BufferedImage reused = new BufferedImage(1200,900,BufferedImage.TYPE_INT_RGB);
            view.setZoom(1.5);
            paint(view,reused);
            item.setLocation(140,100);
            view.setZoom(1);
            paint(view,reused);
            BufferedImage fresh = new BufferedImage(1200,900,BufferedImage.TYPE_INT_RGB);
            paint(view,fresh);
            for (int y=0;y<900;y++) for(int x=0;x<1200;x++)
                if (reused.getRGB(x,y)!=fresh.getRGB(x,y)) throw new AssertionError("Stale old-scale pixel at " + x + "," + y);
            JFrame window = new JFrame("Zoom repaint regression");
            JScrollPane scroll = new JScrollPane(view);
            window.add(scroll);
            window.setSize(640,480);
            window.setVisible(true);
            window.validate();
            for (double scale : new double[]{1.25,1.5,.75,2,1,.5,1.25}) {
                view.setZoom(scale);
                window.validate();
                scroll.getViewport().setViewPosition(new Point(20,30));
                item.repaint(0,0,10,10);
                RepaintManager.currentManager(item).paintDirtyRegions();
                item.paintImmediately(0,0,10,10);
                if (scroll.getViewport().getScrollMode()!=JViewport.SIMPLE_SCROLL_MODE)
                    throw new AssertionError("Unsafe viewport blitting is enabled");
            }
            window.dispose();
            if (directPaints!=0 || transformedPaints==0)
                throw new AssertionError("Child painting escaped scaled buffer-free path: " + directPaints + "/" + transformedPaints);
            System.out.println("PASS: no stale pixels after zoom/move, partial live Swing repaints stay transformed, viewport scroll redraws without blitting");
        });
        System.exit(0);
    }
}
