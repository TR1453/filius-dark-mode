import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.JSidebarButton;
import filius.gui.anwendungssicht.*;
import filius.software.system.*;
import filius.software.clientserver.*;
import filius.software.dhcp.*;
import filius.software.email.*;
import filius.software.dateiaustausch.PeerToPeerAnwendung;
import filius.software.firewall.*;
import filius.software.lokal.FileExplorer;
import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import javax.swing.*;

public class ServiceEndToEndTest {
    static InternetKnotenBetriebssystem client,server;
    static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
    static void waitFor(BooleanSupplier condition,int seconds,String label)throws Exception {
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(seconds);
        while(!condition.getAsBoolean() && System.nanoTime()<end)Thread.sleep(25);
        check(condition.getAsBoolean(),"Timeout: "+label);
    }
    static void install(InternetKnotenBetriebssystem os,String app){check(os.installApp(app,true),"Install "+app);}
    static void mail() throws Exception {
        install(server,"filius.software.email.EmailServer");install(client,"filius.software.email.EmailAnwendung");
        EmailServer smtp=(EmailServer)server.holeSoftware("filius.software.email.EmailServer");
        EmailAnwendung app=(EmailAnwendung)client.holeSoftware("filius.software.email.EmailAnwendung");
        smtp.setMailDomain("schule.test");
        check(smtp.benutzerHinzufuegen("alice","testpass","Test","Alice"),"Create sender account");
        check(smtp.benutzerHinzufuegen("bob","testpass","Test","Bob"),"Create recipient account");smtp.setAktiv(true);
        waitFor(()->smtp.getSMTPServer().isStarted() && smtp.getPOP3Server().isStarted(),10,"SMTP/POP3 listening");
        Email message=new Email();message.setAbsender("alice@schule.test");message.getEmpfaenger().add(new AddressEntry("bob@schule.test"));
        message.setBetreff("Filius Test");message.setText("FILIUS_SMTP_POP3_OK");
        app.versendeEmail("192.168.10.3",message,"alice@schule.test");
        waitFor(()->!smtp.sucheKonto("bob").getNachrichten().isEmpty(),20,"SMTP delivery");
        check(smtp.sucheKonto("bob").getNachrichten().get(0).getText().contains("FILIUS_SMTP_POP3_OK"),"SMTP body");
        app.emailsAbholenEmails("bob","testpass","110","192.168.10.3");
        waitFor(()->!app.getEmpfangeneNachrichten().isEmpty(),20,"POP3 retrieval");
        check(app.getEmpfangeneNachrichten().get(0).getText().contains("FILIUS_SMTP_POP3_OK"),"POP3 body");
        System.out.println("PASS SMTP + POP3: message sent, stored in recipient mailbox and retrieved with matching body");
    }
    static void echo() throws Exception {
        install(server,"filius.software.clientserver.ServerBaustein");install(client,"filius.software.clientserver.ClientBaustein");
        ServerBaustein echo=(ServerBaustein)server.holeSoftware("filius.software.clientserver.ServerBaustein");echo.setPort(55555);echo.setAktiv(true);
        ClientBaustein app=(ClientBaustein)client.holeSoftware("filius.software.clientserver.ClientBaustein");
        CountDownLatch reply=new CountDownLatch(1);
        app.hinzuBeobachter((o,data)->{if(data instanceof String && ((String)data).startsWith(">>") && ((String)data).contains("FILIUS_ECHO_OK"))reply.countDown();});
        waitFor(echo::isStarted,10,"Echo listening");app.setZielIPAdresse("192.168.10.3");app.setZielPort(55555);app.verbinden();
        waitFor(app::istVerbunden,10,"Client connected");app.senden("FILIUS_ECHO_OK");
        check(reply.await(15,TimeUnit.SECONDS),"Echo response");app.trennen();
        System.out.println("PASS Echo server + simple client: TCP connect, send, matching echo and disconnect");
    }
    static void dhcp() throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            GUIContainer.getGUIContainer().getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);
            DHCPServer dhcp=server.getDHCPServer();dhcp.setUntergrenze("192.168.10.100");dhcp.setObergrenze("192.168.10.110");
            dhcp.setOwnSettings(true);dhcp.setDnsserverip("192.168.10.3");dhcp.setGatewayip("192.168.10.1");dhcp.setAktiv(true);
            client.setDHCPKonfiguration(true);
            GUIContainer.getGUIContainer().getMenu().selectMode(GUIMainMenu.MODUS_AKTION);
        });
        waitFor(()->client.primaryIPAdresse().startsWith("192.168.10.10"),35,"DHCP lease");
        check("255.255.255.0".equals(client.primarySubnetMask()),"DHCP subnet mask");
        check("192.168.10.3".equals(client.getDNSServer()),"DHCP DNS server");
        check("192.168.10.1".equals(client.getStandardGateway()),"DHCP gateway");
        check(client.holeICMP().startSinglePing("192.168.10.3",402,1).isEchoResponse(),"Ping after DHCP");
        System.out.println("PASS DHCP: network lease "+client.primaryIPAdresse()+", mask, gateway, DNS and ping with assigned address");
    }
    static void p2p() throws Exception {
        install(server,"filius.software.dateiaustausch.PeerToPeerAnwendung");install(client,"filius.software.dateiaustausch.PeerToPeerAnwendung");
        PeerToPeerAnwendung source=(PeerToPeerAnwendung)server.holeSoftware("filius.software.dateiaustausch.PeerToPeerAnwendung");
        PeerToPeerAnwendung target=(PeerToPeerAnwendung)client.holeSoftware("filius.software.dateiaustausch.PeerToPeerAnwendung");
        server.getDateisystem().speicherDatei(source.holeVerzeichnis(),new Datei("filius-qa.txt","text","FILIUS_P2P_TRANSFER_OK"));
        target.beitretenNetzwerk("192.168.10.3");
        waitFor(()->!target.holeBekanntePeerToPeerTeilnehmer().isEmpty(),15,"Peer discovery");
        target.sucheDatei("filius-qa.txt");waitFor(()->!target.holeErgebnisse().isEmpty(),15,"Peer search");
        target.herunterladenDatei(0);
        waitFor(()->client.getDateisystem().holeDatei(target.holeVerzeichnis(),"filius-qa.txt")!=null,15,"Peer download");
        check("FILIUS_P2P_TRANSFER_OK".equals(client.getDateisystem().holeDatei(target.holeVerzeichnis(),"filius-qa.txt").getDateiInhalt()),"P2P file contents");
        System.out.println("PASS Gnutella: peer discovery, file search, download and matching transferred contents");
    }
    static void firewall() throws Exception {
        check(server.holeICMP().startSinglePing("192.168.10.2",501,1).isEchoResponse(),"Baseline ping");
        install(client,"filius.software.firewall.Firewall");
        Firewall filter=(Firewall)client.holeSoftware("filius.software.firewall.Firewall");
        filter.setDefaultPolicy(FirewallRule.ACCEPT);filter.setDropICMP(true);filter.setActivated(true);
        boolean blocked=false;
        try{server.holeICMP().startSinglePing("192.168.10.2",502,2);}catch(java.util.concurrent.TimeoutException expected){blocked=true;}
        check(blocked,"Active firewall must block ICMP");filter.setDropICMP(false);
        check(server.holeICMP().startSinglePing("192.168.10.2",503,3).isEchoResponse(),"Ping after unblocking");
        System.out.println("PASS Firewall: ping succeeds, ICMP rule blocks it, clearing rule restores communication");
    }
    static void files() throws Exception {
        install(client,"filius.software.lokal.FileExplorer");install(client,"filius.software.lokal.TextEditor");install(client,"filius.software.lokal.ImageViewer");
        Dateisystem fs=client.getDateisystem();FileExplorer explorer=(FileExplorer)client.holeSoftware("filius.software.lokal.FileExplorer");
        Path home=Path.of(System.getProperty("user.home"));Path txt=home.resolve("import-test.txt");Files.writeString(txt,"FILIUS_FILE_IMPORT_OK");
        explorer.addFile(home.toString()+java.io.File.separator,txt.getFileName().toString(),fs.getRoot(),"import-test.txt");
        Datei imported=fs.holeDatei(fs.getRoot(),"import-test.txt");check(imported!=null && imported.getDateiInhalt().contains("FILIUS_FILE_IMPORT_OK"),"File import");
        SwingUtilities.invokeAndWait(()-> {
            try {
                GUIDesktopPanel desktop=new GUIDesktopPanel((Betriebssystem)client);
                GUIApplicationTextEditorWindow editor=(GUIApplicationTextEditorWindow)desktop.starteAnwendung("filius.software.lokal.TextEditor");
                editor.changeCurrentFile(imported);
                Field field=GUIApplicationTextEditorWindow.class.getDeclaredField("editorField");field.setAccessible(true);
                JTextArea text=(JTextArea)field.get(editor);text.setText("FILIUS_EDITOR_SAVE_OK");editor.speichern();
                check(imported.getDateiInhalt().equals("FILIUS_EDITOR_SAVE_OK"),"Text editor save");
            }catch(Exception e){throw new RuntimeException(e);}
        });
        java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(2,2,java.awt.image.BufferedImage.TYPE_INT_RGB);
        image.setRGB(0,0,Color.RED.getRGB());Path png=home.resolve("import-test.png");javax.imageio.ImageIO.write(image,"png",png.toFile());
        explorer.addFile(home.toString()+java.io.File.separator,png.getFileName().toString(),fs.getRoot(),"import-test.png");
        Datei picture=fs.holeDatei(fs.getRoot(),"import-test.png");
        byte[] binary=java.util.Base64.getMimeDecoder().decode(picture.getDateiInhalt());
        java.awt.image.BufferedImage decoded=javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(binary));
        check(decoded.getRGB(0,0)==Color.RED.getRGB(),"Imported image intact");
        check(fs.deleteFile(fs.holeRootPfad()+Dateisystem.FILE_SEPARATOR+"import-test.txt"),"Delete virtual test file");
        System.out.println("PASS File explorer + text editor + image import: import, edit/save, binary PNG integrity and virtual deletion");
    }
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            try {
                FullWorkflowTest.gui=GUIContainer.getGUIContainer();FullWorkflowTest.zoom=(ZoomView)FullWorkflowTest.gui.getScrollPane().getViewport().getView();
                FullWorkflowTest.create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);
                FullWorkflowTest.create.setAccessible(true);NetworkAndAppsTest.setup(false);
                client=NetworkAndAppsTest.client;server=NetworkAndAppsTest.server;
            }catch(Exception e){throw new RuntimeException(e);}
        });
        switch(args[0]){case "mail":mail();break;case "echo":echo();break;case "dhcp":dhcp();break;case "p2p":p2p();break;case "firewall":firewall();break;case "files":files();break;default:throw new AssertionError("Unknown group");}
        SwingUtilities.invokeAndWait(()->{GUIContainer.getGUIContainer().getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);for(Window w:Window.getWindows())w.dispose();});
        System.out.println("PASS SERVICE "+args[0]);System.exit(0);
    }
}
