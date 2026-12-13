import filius.Main;
import filius.gui.*;
import filius.gui.anwendungssicht.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.*;
import filius.rahmenprogramm.*;
import filius.software.system.*;
import filius.software.vermittlungsschicht.IcmpPaket;
import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;

public class NetworkAndAppsTest {
    static InternetKnotenBetriebssystem client,server;
    static void setup(boolean routed) throws Exception {
        GUIContainer gui=FullWorkflowTest.gui;
        gui.getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);
        gui.clearAllItems();SzenarioVerwaltung.getInstance().reset();
        GUIKnotenItem a=FullWorkflowTest.add(Notebook.TYPE,150,180),b=FullWorkflowTest.add(Notebook.TYPE,550,180),middle;
        if(routed) {
            Vermittlungsrechner router=new Vermittlungsrechner();router.setzeAnzahlAnschluesse(2);
            router.getNetzwerkInterfaces().get(0).setIp("192.168.10.1");
            router.getNetzwerkInterfaces().get(1).setIp("192.168.20.1");
            ((InternetKnotenBetriebssystem)router.getSystemSoftware()).setIpForwardingEnabled(true);
            middle=new GUIKnotenItem();middle.setKnoten(router);
            middle.setImageLabel(new JSidebarButton());middle.getImageLabel().setLocation(350,380);
            gui.getKnotenItems().add(middle);
        } else middle=FullWorkflowTest.add(Switch.TYPE,350,380);
        gui.updateViewport();
        client=(InternetKnotenBetriebssystem)a.getKnoten().getSystemSoftware();
        server=(InternetKnotenBetriebssystem)b.getKnoten().getSystemSoftware();
        client.setzeIPAdresse("192.168.10.2");client.setzeNetzmaske("255.255.255.0");
        server.setzeIPAdresse(routed?"192.168.20.2":"192.168.10.3");server.setzeNetzmaske("255.255.255.0");
        if(routed) {client.setStandardGateway("192.168.10.1");server.setStandardGateway("192.168.20.1");}
        FullWorkflowTest.zoom.setZoom(1.25);
        GUIEvents.getGUIEvents().resetAndShowCablePreview(0,0);
        FullWorkflowTest.click(a);FullWorkflowTest.click(middle);
        FullWorkflowTest.click(b);FullWorkflowTest.click(middle);
        GUIEvents.getGUIEvents().resetAndHideCablePreview();
        if(gui.getCableItems().size()!=2)throw new AssertionError("Two cables not created through GUI tool");
        EditorHistory.getInstance().capture();
        GUIEvents.getGUIEvents().removeConnection(gui.getCableItems().get(0));
        EditorHistory.getInstance().capture();EditorHistory.getInstance().undo();
        if(gui.getCableItems().size()!=2)throw new AssertionError("Undo did not restore cable before ICMP test");
        gui.getMenu().selectMode(GUIMainMenu.MODUS_AKTION);
    }
    static void ping(String label,String dest) throws Exception {
        for(int i=1;i<=3;i++) {
            IcmpPaket reply=client.holeICMP().startSinglePing(dest,1234,i);
            if(!reply.isEchoResponse() || !dest.equals(reply.getSender())) throw new AssertionError("Wrong ICMP reply");
        }
        System.out.println("PASS NETWORK "+label+": 3/3 ICMP replies over GUI-created cables");
    }
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            try {
                FullWorkflowTest.gui=GUIContainer.getGUIContainer();
                FullWorkflowTest.zoom=(ZoomView)FullWorkflowTest.gui.getScrollPane().getViewport().getView();
                FullWorkflowTest.create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);
                FullWorkflowTest.create.setAccessible(true);
                setup(false);
            }catch(Exception e){throw new RuntimeException(e);}
        });
        ping("same subnet via switch","192.168.10.3");
        SwingUtilities.invokeAndWait(()-> {
            try {
                GUIDesktopPanel desktop;
                Set<String> builtIn = new HashSet<>();
                for(String line:Files.readAllLines(Path.of("C:/Program Files/Filius/config/Desktop_de_DE.txt")))
                    if(!line.isBlank()) builtIn.add(line.split(";")[1]);
                for(Map<String,String> entry:Information.getInformation().ladeProgrammListe()) {
                    String app=entry.get("Klasse");
                    if(app==null)throw new AssertionError("Missing app class "+entry);
                    if(!builtIn.contains(app))continue;
                    if(!server.installApp(app,true))throw new AssertionError("App installation failed "+app);
                }
                desktop=new GUIDesktopPanel((Betriebssystem)server);
                int opened=0;
                for(String app:new ArrayList<>(server.getInstallierteAnwendungen().keySet())) {
                    GUIApplicationWindow window=desktop.starteAnwendung(app);
                    if(window==null)throw new AssertionError("App window failed "+app);
                    ThemeManager.toggle();ThemeManager.toggle();window.close();opened++;
                    System.out.println("PASS APP WINDOW "+app);
                }
                if(opened!=13)throw new AssertionError("Expected 13 built-in applications, got "+opened);
                // The bundled empty fixture contains an old custom app compiled against JFrame.
                // It must not prevent the entire desktop from opening if it cannot be loaded.
                for(Map<String,String> custom:Information.getInformation().ladePersoenlicheProgrammListe()) {
                    if(server.installApp(custom.get("Klasse"),true)) {
                        new GUIDesktopPanel((Betriebssystem)server);
                        server.entferneSoftware(custom.get("Klasse"));
                        System.out.println("PASS incompatible custom application cannot crash desktop");
                        break;
                    }
                }
                setup(true);
            }catch(Exception e){throw new RuntimeException(e);}
        });
        ping("two subnets via router and gateways","192.168.20.2");
        SwingUtilities.invokeAndWait(()->{
            GUIContainer.getGUIContainer().getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);
            for(Window w:Window.getWindows())w.dispose();
        });
        System.out.println("PASS NETWORK AND APPS");System.exit(0);
    }
}
