import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.*;
import filius.rahmenprogramm.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import javax.swing.*;

public class UndoRedoTest {
    static int checks;
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
    static void key(int code){
        GUIContainer gui=GUIContainer.getGUIContainer();
        KeyboardFocusManager.getCurrentKeyboardFocusManager().dispatchEvent(new KeyEvent(gui.getDesignpanel(),KeyEvent.KEY_PRESSED,0,InputEvent.CTRL_DOWN_MASK,code,(char)code));
    }
    static GUIKnotenItem add(int x){
        GUIContainer gui=GUIContainer.getGUIContainer();GUIKnotenItem item=new GUIKnotenItem();item.setKnoten(new Notebook());
        JSidebarButton label=new JSidebarButton();label.setLocation(x,180);item.setImageLabel(label);gui.getKnotenItems().add(item);
        gui.updateViewport();return item;
    }
    public static void main(String[] args)throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            GUIContainer gui=GUIContainer.getGUIContainer();EditorHistory history=EditorHistory.getInstance();
            check(history!=null,"History initialized");
            for(double scale:new double[]{.5,1,1.25,2,3}) {
                gui.clearAllItems();SzenarioVerwaltung.getInstance().reset();
                ((ZoomView)gui.getScrollPane().getViewport().getView()).setZoom(scale);
                GUIKnotenItem a=add(180);history.capture();GUIKnotenItem b=add(500);history.capture();
                key(KeyEvent.VK_Z);check(gui.getKnotenItems().size()==1,"Ctrl+Z add at "+scale);
                key(KeyEvent.VK_Y);check(gui.getKnotenItems().size()==2,"Ctrl+Y add at "+scale);
                GUIEvents.getGUIEvents().createConnection(a,b);history.capture();
                check(gui.getCableItems().size()==1 && a.getKnoten().checkConnected(b.getKnoten()),"Connected");
                key(KeyEvent.VK_Z);check(gui.getCableItems().isEmpty() && !a.getKnoten().checkConnected(b.getKnoten()),"Undo disconnects hardware");
                key(KeyEvent.VK_Y);check(gui.getCableItems().size()==1 && a.getKnoten().checkConnected(b.getKnoten()),"Redo reconnects hardware");
                Point start=new Point(a.getImageLabel().getLocation());
                for(int i=1;i<=30;i++)a.getImageLabel().setLocation(start.x+i,start.y+i);
                gui.updateCables();history.capture();key(KeyEvent.VK_Z);
                check(a.getImageLabel().getLocation().equals(start),"Undo complete drag");
                key(KeyEvent.VK_Y);check(a.getImageLabel().getLocation().equals(new Point(start.x+30,start.y+30)),"Redo drag");
                var nic=((InternetKnoten)a.getKnoten()).getNetzwerkInterfaces().get(0);String oldIP=nic.getIp();String oldName=a.getKnoten().getName();
                nic.setIp("10.77.0.2");nic.setSubnetzMaske("255.255.255.0");nic.setGateway("10.77.0.1");a.getKnoten().setName("Edited client");
                gui.updateViewport();history.capture();key(KeyEvent.VK_Z);
                check(nic.getIp().equals(oldIP)&&a.getKnoten().getName().equals(oldName),"Undo IP and name");
                key(KeyEvent.VK_Y);check(nic.getIp().equals("10.77.0.2")&&a.getKnoten().getName().equals("Edited client"),"Redo IP and name");
                GUIEvents.getGUIEvents().itemLoeschen(a.getImageLabel(),a);history.capture();
                check(gui.getKnotenItems().size()==1&&gui.getCableItems().isEmpty(),"Delete node with cable");
                key(KeyEvent.VK_Z);check(gui.getKnotenItems().size()==2&&a.getImageLabel().isVisible()&&a.getKnoten().checkConnected(b.getKnoten()),"Undo delete restores cable and node");
                key(KeyEvent.VK_Y);check(gui.getKnotenItems().size()==1&&gui.getCableItems().isEmpty(),"Redo delete");
                key(KeyEvent.VK_Z);key(KeyEvent.VK_Z);a.getImageLabel().setLocation(330,330);history.capture();
                check(!history.canRedo(),"New edit discards redo");
                Path saved=Path.of(System.getProperty("user.home"),"undo-"+scale+".fls");
                check(SzenarioVerwaltung.getInstance().speichern(saved.toString(),gui.getKnotenItems(),gui.getCableItems(),gui.getDocuItems()),"Save after undo/redo");
                System.out.println("PASS undo/redo add/cable/move/config/delete/branch at zoom "+scale);
            }
            gui.clearAllItems();SzenarioVerwaltung.getInstance().reset();
            GUIKnotenItem router=new GUIKnotenItem();router.setKnoten(new Vermittlungsrechner());router.setImageLabel(new JSidebarButton());
            gui.getKnotenItems().add(router);gui.updateViewport();history.capture();
            InternetKnoten hardware=(InternetKnoten)router.getKnoten();int ports=hardware.getNetzwerkInterfaces().size();
            hardware.hinzuAnschluss();history.capture();key(KeyEvent.VK_Z);check(hardware.getNetzwerkInterfaces().size()==ports,"Undo router port addition");
            key(KeyEvent.VK_Y);check(hardware.getNetzwerkInterfaces().size()==ports+1,"Redo router port addition");
            var dhcp=((filius.software.system.InternetKnotenBetriebssystem)hardware.getSystemSoftware()).getDHCPServer();
            String range=dhcp.getUntergrenze();dhcp.setUntergrenze("10.77.0.10");history.capture();key(KeyEvent.VK_Z);
            check(java.util.Objects.equals(dhcp.getUntergrenze(),range),"Undo DHCP configuration");key(KeyEvent.VK_Y);
            check(dhcp.getUntergrenze().equals("10.77.0.10"),"Redo DHCP configuration");
            gui.clearAllItems();SzenarioVerwaltung.getInstance().reset();
            check(!history.canUndo()&&!history.canRedo(),"New project clears history");
            for(Window w:Window.getWindows())w.dispose();
        });
        System.out.println("PASS: "+checks+" undo/redo assertions");System.exit(0);
    }
}
