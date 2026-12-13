import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.*;
import filius.rahmenprogramm.SzenarioVerwaltung;
import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.*;
import java.nio.file.*;
import javax.swing.*;

public class FullWorkflowTest {
    static GUIContainer gui;
    static ZoomView zoom;
    static Method create;
    static int checks;
    static void check(boolean ok,String label) { if(!ok) throw new AssertionError(label); checks++; }
    static GUIKnotenItem add(String type,int x,int y) throws Exception {
        JSidebarButton palette = new JSidebarButton(); palette.setTyp(type);
        check((Boolean)create.invoke(gui,x,y,palette),"Create " + type);
        return gui.getKnotenItems().get(gui.getKnotenItems().size()-1);
    }
    static void mouse(int id,int x,int y,int button,int clicks) throws Exception {
        Component surface;
        if(zoom.getZoom()==1) {
            Field f=GUIContainer.class.getDeclaredField("designListenerPanel"); f.setAccessible(true);
            surface=(Component)f.get(gui);
        } else surface=zoom.getComponent(0);
        double scale=zoom.getZoom();
        int modifiers=(id==MouseEvent.MOUSE_PRESSED || id==MouseEvent.MOUSE_DRAGGED)?InputEvent.BUTTON1_DOWN_MASK:0;
        surface.dispatchEvent(new MouseEvent(surface,id,0,modifiers,(int)Math.round(x*scale),(int)Math.round(y*scale),clicks,false,button));
    }
    static void click(GUIKnotenItem item) throws Exception {
        Component label=item.getImageLabel(); int x=label.getX()+label.getWidth()/2,y=label.getY()+label.getHeight()/2;
        mouse(MouseEvent.MOUSE_MOVED,x,y,MouseEvent.NOBUTTON,0);
        mouse(MouseEvent.MOUSE_PRESSED,x,y,MouseEvent.BUTTON1,1);
        mouse(MouseEvent.MOUSE_RELEASED,x,y,MouseEvent.BUTTON1,1);
    }
    static void run(double scale) throws Exception {
        gui.getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);
        GUIEvents events=GUIEvents.getGUIEvents(); events.resetAndHideCablePreview();
        gui.clearAllItems(); SzenarioVerwaltung.getInstance().reset();
        zoom.setZoom(scale);
        gui.getScrollPane().getViewport().setViewPosition(new Point());
        GUIKnotenItem a=add(Notebook.TYPE,160,160),b=add(Notebook.TYPE,400,160);
        gui.updateViewport();
        events.resetAndShowCablePreview(180,180);
        click(a); click(b);
        check(gui.getCableItems().size()==1,"Cable tool must connect two devices at " + scale);
        check(a.getKnoten().checkConnected(b.getKnoten()),"Hardware ports connected at " + scale);
        events.resetAndHideCablePreview();
        Point start=a.getImageLabel().getLocation();
        click(a);
        int x=a.getImageLabel().getX()+a.getImageLabel().getWidth()/2;
        int y=a.getImageLabel().getY()+a.getImageLabel().getHeight()/2;
        mouse(MouseEvent.MOUSE_PRESSED,x,y,MouseEvent.BUTTON1,1);
        mouse(MouseEvent.MOUSE_DRAGGED,x+40,y+20,MouseEvent.NOBUTTON,0);
        mouse(MouseEvent.MOUSE_RELEASED,x+40,y+20,MouseEvent.BUTTON1,1);
        check(a.getImageLabel().getLocation().equals(new Point(start.x+40,start.y+20)),"Move device with connected cable at " + scale);
        GUIKnotenItem computer=add(Rechner.TYPE,650,160),sw=add(Switch.TYPE,650,320),modem=add(Modem.TYPE,650,450),gateway=add(Gateway.TYPE,900,450);
        check(gui.getKnotenItems().size()==6,"Create laptop/PC/switch/modem/gateway");
        JDocuElement block=new JDocuElement(false);block.setBounds(120,450,280,130);block.setColor(new Color(252,201,163));
        JDocuElement text=new JDocuElement(true);text.setBounds(130,460,250,100);text.setText("Aufgabe: Geräte verbinden");text.setColor(Color.BLACK);
        gui.getDocuItems().add(GUIDocuItem.createDocuItem(block));
        gui.getDocuItems().add(GUIDocuItem.createDocuItem(text));
        gui.getMenu().selectMode(GUIMainMenu.MODUS_DOKUMENTATION);
        check(block.getParent()!=null && text.getParent()!=null,"Documentation rendered at " + scale);
        Color original=block.getColor(); ThemeManager.toggle();ThemeManager.toggle();
        check(block.getColor().equals(original),"Theme switch preserves document colors");
        gui.getMenu().selectMode(GUIMainMenu.MODUS_AKTION);
        gui.showDesktop(a);
        check(java.util.Arrays.stream(Window.getWindows()).anyMatch(w->w instanceof filius.gui.anwendungssicht.GUIDesktopWindow && w.isVisible()),"Device desktop opens in simulation");
        gui.getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);
        Path saved=Path.of(System.getProperty("user.home"),"Netzwerk Test ä "+scale+".fls");
        check(SzenarioVerwaltung.getInstance().speichern(saved.toString(),gui.getKnotenItems(),gui.getCableItems(),gui.getDocuItems()),"Save scenario at " + scale);
        gui.clearAllItems();
        check(SzenarioVerwaltung.getInstance().laden(saved.toString(),gui.getKnotenItems(),gui.getCableItems(),gui.getDocuItems()),"Reload scenario at " + scale);
        gui.updateViewport();
        check(gui.getKnotenItems().size()==6 && gui.getCableItems().size()==1 && gui.getDocuItems().size()==2,"Roundtrip contents at " + scale);
        check(gui.getKnotenItems().get(0).getImageLabel().getLocation().equals(new Point(start.x+40,start.y+20)),"Saved model coordinates independent of zoom");
        events.removeConnection(gui.getCableItems().get(0));
        check(gui.getCableItems().isEmpty(),"Remove connection");
        GUIKnotenItem remove=gui.getKnotenItems().get(0);events.itemLoeschen(remove.getImageLabel(),remove);
        check(gui.getKnotenItems().size()==5,"Delete device");
        System.out.println("PASS WORKFLOW zoom="+scale+": create/connect/move/documentation/theme/simulation/desktop/save/reload/remove");
    }
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            try {
                gui=GUIContainer.getGUIContainer();
                zoom=(ZoomView)gui.getScrollPane().getViewport().getView();
                create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);create.setAccessible(true);
            } catch(Exception e) { throw new RuntimeException(e); }
        });
        for(double scale:new double[]{1,.5,1.25,2,3}) SwingUtilities.invokeAndWait(()-> {try{run(scale);}catch(Exception e){throw new RuntimeException(e);}});
        SwingUtilities.invokeAndWait(()->{for(Window w:Window.getWindows())w.dispose();});
        System.out.println("PASS ALL WORKFLOWS: "+checks+" assertions");
        System.exit(0);
    }
}
