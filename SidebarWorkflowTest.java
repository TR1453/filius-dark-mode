import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.Notebook;
import filius.rahmenprogramm.SzenarioVerwaltung;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.Path;
import javax.swing.*;

public class SidebarWorkflowTest {
    static void event(Component source,int id,Point point) {
        source.dispatchEvent(new MouseEvent(source,id,0,InputEvent.BUTTON1_DOWN_MASK,point.x,point.y,1,false,
                id==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));
    }
    public static void main(String[] args) throws Exception {
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        for(double scale:new double[]{1,.5,1.25,2,3}) SwingUtilities.invokeAndWait(()-> {
            GUIContainer gui=GUIContainer.getGUIContainer();
            gui.clearAllItems();SzenarioVerwaltung.getInstance().reset();
            ZoomView zoom=(ZoomView)gui.getScrollPane().getViewport().getView();
            zoom.setZoom(scale);JMainFrame.getJMainFrame().validate();
            JViewport viewport=gui.getScrollPane().getViewport();viewport.setViewPosition(new Point(120,80));
            JScrollPane sidebar=gui.getSidebarScrollpane();
            Component palette=null;
            for(Component c:gui.getSidebar().getLeistenpanel().getComponents())
                if(c instanceof JSidebarButton && Notebook.TYPE.equals(((JSidebarButton)c).getTyp())) palette=c;
            if(palette==null) throw new AssertionError("Notebook palette entry missing");
            Point start=SwingUtilities.convertPoint(palette,palette.getWidth()/2,palette.getHeight()/2,sidebar);
            event(sidebar,MouseEvent.MOUSE_PRESSED,start);
            Point dropInViewport=new Point(200,150);
            Point modelPixel=SwingUtilities.convertPoint(viewport,dropInViewport,zoom);
            int width=gui.getDragVorschau().getWidth(),height=gui.getDragVorschau().getHeight();
            Point drop=SwingUtilities.convertPoint(viewport,dropInViewport,sidebar);
            event(sidebar,MouseEvent.MOUSE_DRAGGED,drop);event(sidebar,MouseEvent.MOUSE_RELEASED,drop);
            if(gui.getKnotenItems().size()!=1) throw new AssertionError("Sidebar drop lost at " + scale);
            Point actual=gui.getKnotenItems().get(0).getImageLabel().getLocation();
            Point expected=new Point(Math.max(0,zoom.logical(modelPixel.x)-width/2),Math.max(0,zoom.logical(modelPixel.y)-height/2)+10);
            if(Math.abs(actual.x-expected.x)>1 || Math.abs(actual.y-expected.y)>1) throw new AssertionError("Sidebar drop position at "+scale+": expected "+expected+", got "+actual);
            System.out.println("PASS SIDEBAR scrolled zoom="+scale+" model="+actual);
        });
        SwingUtilities.invokeAndWait(()->{for(Window w:Window.getWindows())w.dispose();});System.exit(0);
    }
}
