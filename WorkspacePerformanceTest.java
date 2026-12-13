import filius.gui.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;

/** Measures rendering and checks that opening a nested UI does not repeatedly recolor every subtree. */
public class WorkspacePerformanceTest {
    static int paletteWrites;
    static class CountedPanel extends JPanel {
        public void setBackground(Color color) { paletteWrites++; super.setBackground(color); }
    }
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        SwingUtilities.invokeAndWait(()-> {
            ThemeManager.initialize();
            CountedPanel root=new CountedPanel(), parent=root;
            for(int i=0;i<80;i++) {
                CountedPanel child=new CountedPanel(); child.setBackground(Color.WHITE);
                parent.add(child); parent=child;
            }
            paletteWrites=0;
        });
        SwingUtilities.invokeAndWait(()-> {
            System.out.println("PALETTE_WRITES="+paletteWrites+" for 81 nested components");
            if(args.length==0 && paletteWrites>81) throw new AssertionError("Repeated subtree theme application: "+paletteWrites);
            JLayeredPane content=new JLayeredPane();content.setPreferredSize(new Dimension(2000,1500));
            JBackgroundPanel background=new JBackgroundPanel();background.setBounds(0,0,2000,1500);
            background.setBackgroundImage("gfx/allgemein/entwurfshg.png");content.add(background,Integer.valueOf(0));
            for(int i=0;i<160;i++) {
                JLabel device=new JLabel("PC "+i);device.setForeground(Color.WHITE);
                device.setBounds((i%16)*120,(i/16)*130,100,40);content.add(device,Integer.valueOf(1));
            }
            content.addMouseMotionListener(new MouseMotionAdapter(){});
            ZoomView view=new ZoomView(content);view.setSize(6000,4500);view.doLayout();
            BufferedImage image=new BufferedImage(1200,800,BufferedImage.TYPE_INT_RGB);
            for(double scale:new double[]{.5,1,1.25,2,3}) {
                view.setZoom(scale);
                for(int i=0;i<5;i++)draw(view,image);
                long started=System.nanoTime();for(int i=0;i<25;i++)draw(view,image);
                System.out.printf(java.util.Locale.ROOT,"PAINT zoom=%.2f %.2f ms/frame%n",scale,(System.nanoTime()-started)/25e6);
            }
            RepaintManager original=RepaintManager.currentManager(view);
            AtomicInteger dirty=new AtomicInteger();
            RepaintManager.setCurrentManager(new RepaintManager(){
                public void addDirtyRegion(JComponent c,int x,int y,int w,int h){if(c==view)dirty.incrementAndGet();}
            });
            try {
                Component input=view.getComponent(0);
                for(int i=0;i<100;i++)input.dispatchEvent(new MouseEvent(input,MouseEvent.MOUSE_MOVED,0,0,20+i,20,0,false));
                System.out.println("IDLE_HOVER_REPAINTS="+dirty.get());
                if(args.length==0 && dirty.get()!=0)throw new AssertionError("Unchanged hover causes full workspace redraw");
            }finally{RepaintManager.setCurrentManager(original);}
            image.flush();
        });
        System.out.println("PASS: workspace performance checks");System.exit(0);
    }
    static void draw(ZoomView view,BufferedImage image){Graphics2D g=image.createGraphics();g.setClip(0,0,image.getWidth(),image.getHeight());view.paint(g);g.dispose();}
}
