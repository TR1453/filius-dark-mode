import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.JSidebarButton;
import filius.hardware.knoten.Notebook;
import filius.rahmenprogramm.SzenarioVerwaltung;
import java.awt.Point;
import java.lang.reflect.Method;
import javax.swing.*;

/** Isolated fixture for real pointer/keyboard checks; never opens the user's working network. */
public class ManualSmokeSession {
    public static void main(String[] args) throws Exception {
        Main.main(args);
        SwingUtilities.invokeAndWait(()-> {
            try {
                GUIContainer gui=GUIContainer.getGUIContainer();
                gui.clearAllItems();SzenarioVerwaltung.getInstance().reset();
                Method create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);
                create.setAccessible(true);
                for(int x:new int[]{130,410}) {
                    JSidebarButton entry=new JSidebarButton();entry.setTyp(Notebook.TYPE);create.invoke(gui,x,170,entry);
                }
                gui.updateViewport();
                ZoomView zoom=(ZoomView)gui.getScrollPane().getViewport().getView();zoom.setZoom(1.25);
                gui.getScrollPane().getViewport().setViewPosition(new Point());
                JMainFrame.getJMainFrame().setTitle("FILIUS Funktionstest - separate Testkopie");
            } catch(Exception e) { throw new RuntimeException(e); }
        });
    }
}
