import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.gui.anwendungssicht.*;
import filius.gui.quelltextsicht.PanelCompiler;
import filius.hardware.knoten.*;
import filius.rahmenprogramm.*;
import filius.software.system.*;
import filius.software.lokal.*;
import filius.software.www.*;
import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;

public class AdvancedFunctionsTest extends ServiceEndToEndTest {
    static void terminal() throws Exception {
        install(client,"filius.software.lokal.Terminal");Terminal terminal=(Terminal)client.holeSoftware("filius.software.lokal.Terminal");
        check(terminal.ipconfig(new String[]{""}).contains("192.168.10.2"),"Terminal ipconfig");
        terminal.mkdir(new String[]{"qa-folder"});terminal.cd(new String[]{"qa-folder"});
        check(terminal.pwd(new String[]{""}).contains("qa-folder"),"Terminal mkdir/cd/pwd");
        terminal.touch(new String[]{"original.txt"});
        check(terminal.dir(new String[]{""}).contains("original.txt"),"Terminal touch/dir");
        terminal.cp(new String[]{"original.txt","copy.txt"});
        check(terminal.dir(new String[]{""}).contains("copy.txt"),"Terminal copy");
        terminal.mv(new String[]{"copy.txt","renamed.txt"});
        check(terminal.dir(new String[]{""}).contains("renamed.txt"),"Terminal rename");
        terminal.rm(new String[]{"renamed.txt"});
        check(!terminal.dir(new String[]{""}).contains("renamed.txt"),"Terminal remove");
        StringBuilder pingOutput=new StringBuilder();
        terminal.hinzuBeobachter((o,data)->{if(data instanceof String)pingOutput.append(data).append('\n');});
        terminal.ping(new String[]{"192.168.10.3"});
        check(pingOutput.toString().contains("192.168.10.3") && pingOutput.toString().contains("ttl="),"Terminal ping replies");
        check(terminal.arp(new String[]{""}).contains("192.168.10.3"),"Terminal ARP table");
        pingOutput.setLength(0);terminal.help(new String[]{"ping"});
        check(pingOutput.toString().contains("ping"),"Terminal help");
        System.out.println("PASS TERMINAL: ipconfig, mkdir, cd, pwd, touch, dir, copy, rename, delete, ping, ARP and help");
    }
    static void nat() throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            try {
                GUIContainer gui=FullWorkflowTest.gui;gui.getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);gui.clearAllItems();
                GUIKnotenItem a=FullWorkflowTest.add(Notebook.TYPE,150,180),b=FullWorkflowTest.add(Notebook.TYPE,550,180),g=FullWorkflowTest.add(Gateway.TYPE,350,380);
                Gateway router=(Gateway)g.getKnoten();
                router.holeLANInterface().setIp("192.168.10.1");router.holeLANInterface().setSubnetzMaske("255.255.255.0");
                router.holeWANInterface().setIp("42.0.0.10");router.holeWANInterface().setSubnetzMaske("255.0.0.0");
                client=(InternetKnotenBetriebssystem)a.getKnoten().getSystemSoftware();server=(InternetKnotenBetriebssystem)b.getKnoten().getSystemSoftware();
                client.setzeIPAdresse("192.168.10.2");client.setzeNetzmaske("255.255.255.0");client.setStandardGateway("192.168.10.1");
                server.setzeIPAdresse("42.0.0.2");server.setzeNetzmaske("255.0.0.0");
                FullWorkflowTest.zoom.setZoom(1.25);gui.updateViewport();
                GUIEvents.getGUIEvents().resetAndShowCablePreview(0,0);
                FullWorkflowTest.click(a);gatewayClick(g,false);FullWorkflowTest.click(b);gatewayClick(g,true);
                GUIEvents.getGUIEvents().resetAndHideCablePreview();
                check(gui.getCableItems().size()==2,"Gateway LAN/WAN cable selection");
                check(!router.holeLANInterface().getPort().isPortFrei()&&!router.holeWANInterface().getPort().isPortFrei(),"Both gateway interfaces connected");
                gui.getMenu().selectMode(GUIMainMenu.MODUS_AKTION);
            }catch(Exception e){throw new RuntimeException(e);}
        });
        check(client.holeICMP().startSinglePing("42.0.0.2",901,1).isEchoResponse(),"Outbound NAT ping and reply");
        GatewayFirmware gateway=(GatewayFirmware)FullWorkflowTest.gui.getKnotenItems().get(2).getKnoten().getSystemSoftware();
        check(!gateway.holeNAT().isEmpty(),"NAT table populated");
        install(client,"filius.software.www.WebBrowser");WebBrowser browser=(WebBrowser)client.holeSoftware("filius.software.www.WebBrowser");
        CountDownLatch reply=new CountDownLatch(1);AtomicReference<HTTPNachricht> html=new AtomicReference<>();
        browser.hinzuBeobachter((o,data)->{if(data instanceof HTTPNachricht){html.set((HTTPNachricht)data);reply.countDown();}});
        browser.holeWebseite(new java.net.URL("http://192.168.10.1/"));
        check(reply.await(15,TimeUnit.SECONDS)&&html.get().getStatusCode()==200,"Home router administration web page");
        System.out.println("PASS HOME ROUTER: LAN/WAN GUI connections, outbound NAT, returned ICMP, NAT table and HTTP administration page");
    }
    static void gatewayClick(GUIKnotenItem item,boolean wan)throws Exception {
        Component label=item.getImageLabel();int x=label.getX()+(wan?label.getWidth()/4:label.getWidth()*3/4),y=label.getY()+label.getHeight()/2;
        FullWorkflowTest.mouse(MouseEvent.MOUSE_MOVED,x,y,0,0);
        FullWorkflowTest.mouse(MouseEvent.MOUSE_PRESSED,x,y,MouseEvent.BUTTON1,1);
        FullWorkflowTest.mouse(MouseEvent.MOUSE_RELEASED,x,y,MouseEvent.BUTTON1,1);
    }
    static void wizard() throws Exception {
        Path base=Path.of(Information.getInformation().getAnwendungenPfad());
        Path app=base.resolve("filius/software/clientserver/QAClient.java"),gui=base.resolve("filius/gui/anwendungssicht/GUIApplicationQAClientWindow.java");
        Files.createDirectories(app.getParent());Files.createDirectories(gui.getParent());
        Files.writeString(app,"package filius.software.clientserver; public class QAClient extends ClientBaustein {}");
        Files.writeString(gui,"package filius.gui.anwendungssicht; public class GUIApplicationQAClientWindow extends GUIApplicationClientBausteinWindow { public GUIApplicationQAClientWindow(GUIDesktopPanel d,String n){super(d,n);} }");
        PanelCompiler compiler=new PanelCompiler(new String[]{app.toString(),gui.toString()},"QA Test Client","QAClient");compiler.run();compiler.speichern();
        check(Files.exists(app.resolveSibling("QAClient.class"))&&Files.exists(gui.resolveSibling("GUIApplicationQAClientWindow.class")),"Wizard compiled both classes");
        check(Information.getInformation().ladePersoenlicheProgrammListe().stream().anyMatch(row->"filius.software.clientserver.QAClient".equals(row.get("Klasse"))),"Wizard registered application");
        install(client,"filius.software.clientserver.QAClient");
        SwingUtilities.invokeAndWait(()-> {
            GUIDesktopPanel desktop=new GUIDesktopPanel((Betriebssystem)client);
            check(desktop.starteAnwendung("filius.software.clientserver.QAClient")!=null,"Open newly compiled app");
        });
        Path broken=base.resolve("Broken.java");Files.writeString(broken,"public class Broken { invalid source }");
        PanelCompiler invalid=new PanelCompiler(new String[]{broken.toString()},"Broken QA","Broken");invalid.run();invalid.speichern();
        check(!Files.exists(base.resolve("Broken.class")),"Invalid source must not compile");
        check(Information.getInformation().ladePersoenlicheProgrammListe().stream().noneMatch(row->"filius.software.clientserver.Broken".equals(row.get("Klasse"))),"Invalid app must not be registered");
        System.out.println("PASS SOFTWARE WIZARD: compiler phase, registration, installation and opening generated app; invalid source rejected");
    }
    static <T> T find(Container root,Class<T> type,java.util.function.Predicate<T> match) {
        for(Component child:root.getComponents()) {
            if(type.isInstance(child)&&match.test(type.cast(child)))return type.cast(child);
            if(child instanceof Container){T result=find((Container)child,type,match);if(result!=null)return result;}
        }return null;
    }
    static void image() throws Exception {
        install(client,"filius.software.lokal.ImageViewer");
        java.awt.image.BufferedImage sample=new java.awt.image.BufferedImage(2,2,java.awt.image.BufferedImage.TYPE_INT_RGB);
        sample.setRGB(0,0,Color.RED.getRGB());java.io.ByteArrayOutputStream data=new java.io.ByteArrayOutputStream();javax.imageio.ImageIO.write(sample,"png",data);
        client.getDateisystem().speicherDatei(client.getDateisystem().getRoot(),new Datei("qa-image.png","image/png",java.util.Base64.getEncoder().encodeToString(data.toByteArray())));
        SwingUtilities.invokeAndWait(()-> {
            GUIDesktopPanel desktop=new GUIDesktopPanel((Betriebssystem)client);
            GUIApplicationImageViewerWindow viewer=(GUIApplicationImageViewerWindow)desktop.starteAnwendung("filius.software.lokal.ImageViewer");
            Timer select=new Timer(80,e->{
                for(Window window:Window.getWindows())if(window instanceof JDialog&&window.isVisible()) {
                    JButton open=find((Container)window,JButton.class,b->"open".equals(b.getActionCommand()));
                    JTextField name=find((Container)window,JTextField.class,f->true);
                    if(open!=null&&name!=null){name.setText("qa-image.png");open.doClick();}
                }
            });select.start();viewer.oeffnen();select.stop();
            JLabel displayed=find(viewer,JLabel.class,label->label.getIcon()!=null&&label.getIcon().getIconWidth()==2&&label.getIcon().getIconHeight()==2);
            check(displayed!=null,"Image viewer displayed decoded PNG through its open dialog");
        });
        System.out.println("PASS IMAGE VIEWER: virtual PNG selected through open dialog and decoded image displayed");
    }
    public static void main(String[] args)throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()->{try{
            FullWorkflowTest.gui=GUIContainer.getGUIContainer();FullWorkflowTest.zoom=(ZoomView)FullWorkflowTest.gui.getScrollPane().getViewport().getView();
            FullWorkflowTest.create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);FullWorkflowTest.create.setAccessible(true);
            NetworkAndAppsTest.setup(false);client=NetworkAndAppsTest.client;server=NetworkAndAppsTest.server;
        }catch(Exception e){throw new RuntimeException(e);}});
        switch(args[0]){case "terminal":terminal();break;case "nat":nat();break;case "wizard":wizard();break;case "image":image();break;default:throw new AssertionError("Unknown group");}
        SwingUtilities.invokeAndWait(()->{GUIContainer.getGUIContainer().getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);for(Window w:Window.getWindows())w.dispose();});
        System.out.println("PASS ADVANCED "+args[0]);System.exit(0);
    }
}
