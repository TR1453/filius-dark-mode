import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;

public class EditorResponsivenessTest {
    public static void main(String[] args)throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            GUIContainer gui=GUIContainer.getGUIContainer();gui.clearAllItems();
            for(int i=0;i<30;i++) {
                GUIKnotenItem item=new GUIKnotenItem();item.setKnoten(new Notebook());
                JSidebarButton label=new JSidebarButton();label.setLocation(100+(i%6)*180,100+(i/6)*150);
                item.setImageLabel(label);gui.getKnotenItems().add(item);
            }
            gui.updateViewport();
            Container panel=gui.getKnotenItems().get(0).getImageLabel().getParent();
            AtomicInteger added=new AtomicInteger();panel.addContainerListener(new ContainerAdapter(){
                public void componentAdded(ContainerEvent e){added.incrementAndGet();}
            });
            Icon first=gui.getKnotenItems().get(0).getImageLabel().getIcon();
            long start=System.nanoTime();for(int i=0;i<15;i++)gui.updateViewport();
            System.out.printf(java.util.Locale.ROOT,"VIEWPORT_REFRESH=%.2f ms; re-added components=%d; icon reused=%s%n",
                (System.nanoTime()-start)/15e6,added.get(),first==gui.getKnotenItems().get(0).getImageLabel().getIcon());
            start=System.nanoTime();
            for(int i=0;i<15;i++)gui.setProperty(gui.getKnotenItems().get(i%2).getKnoten());
            System.out.printf(java.util.Locale.ROOT,"OPEN_CONFIGURATION=%.2f ms%n",(System.nanoTime()-start)/15e6);
            if(args.length==0 && (added.get()!=0 || first!=gui.getKnotenItems().get(0).getImageLabel().getIcon()))
                throw new AssertionError("Unchanged workspace rebuilds components or device images");
            for(Window w:Window.getWindows())w.dispose();
        });
        System.out.println("PASS: editor reuses device components and icons");System.exit(0);
    }
}
