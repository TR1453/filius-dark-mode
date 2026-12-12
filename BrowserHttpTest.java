import filius.Main;
import filius.gui.*;
import filius.gui.anwendungssicht.*;
import filius.gui.netzwerksicht.JSidebarButton;
import filius.software.system.*;
import filius.software.www.*;
import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;
import javax.swing.event.*;

public class BrowserHttpTest {
    static GUIApplicationWebBrowserWindow window;
    static WebBrowser browser;
    static CountDownLatch response;
    static AtomicReference<HTTPNachricht> message=new AtomicReference<>();
    static final String TOKEN="FILIUS_HTTP_BROWSER_OK";
    static void pageContrast()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            try {
                JEditorPane page=(JEditorPane)field("anzeigeFeld").get(window);
                javax.swing.text.html.StyleSheet styles=((javax.swing.text.html.HTMLDocument)page.getDocument()).getStyleSheet();
                java.awt.Color bg=styles.getBackground(styles.getRule("body"));if(bg==null)bg=page.getBackground();
                java.awt.Color fg=styles.getForeground(styles.getRule("body"));
                javax.swing.text.ElementIterator elements=new javax.swing.text.ElementIterator(page.getDocument());
                for(javax.swing.text.Element element=elements.first();element!=null;element=elements.next())
                    if(element.getAttributes().getAttribute(javax.swing.text.StyleConstants.NameAttribute)==javax.swing.text.html.HTML.Tag.BODY) {
                        javax.swing.text.AttributeSet inline=styles.translateHTMLToCSS(element.getAttributes());
                        java.awt.Color inlineBg=styles.getBackground(inline);if(inlineBg!=null)bg=inlineBg;
                        if(inline.isDefined(javax.swing.text.html.CSS.Attribute.COLOR))fg=styles.getForeground(inline);
                    }
                ThemeSmokeTest.contrast(fg,bg);
                ThemeSmokeTest.contrast(styles.getForeground(styles.getRule("a")),bg);
            }catch(Exception e){throw new RuntimeException(e);}
        });
    }
    static Field field(String name) throws Exception {
        Field f=GUIApplicationWebBrowserWindow.class.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static void awaitPage(int status,String text) throws Exception {
        if(!response.await(20,TimeUnit.SECONDS))throw new AssertionError("HTTP response timeout");
        HTTPNachricht reply=message.get();
        if(reply.getStatusCode()!=status || !reply.getDaten().contains(text))throw new AssertionError("HTTP result "+reply.getStatusCode()+" "+reply.getDaten());
        AtomicReference<String> rendered=new AtomicReference<>("");
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        do {
            SwingUtilities.invokeAndWait(()-> {
                try { rendered.set(((JEditorPane)field("anzeigeFeld").get(window)).getText()); }
                catch(Exception e){throw new RuntimeException(e);}
            });
            if(rendered.get().contains(text))return;
            Thread.sleep(20);
        }while(System.nanoTime()<deadline);
        throw new AssertionError("Browser did not render response body: "+rendered.get());
    }
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            try {
                FullWorkflowTest.gui=GUIContainer.getGUIContainer();
                FullWorkflowTest.zoom=(ZoomView)FullWorkflowTest.gui.getScrollPane().getViewport().getView();
                FullWorkflowTest.create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);
                FullWorkflowTest.create.setAccessible(true);NetworkAndAppsTest.setup(false);
                if(!NetworkAndAppsTest.server.installApp("filius.software.www.WebServer",true)
                        || !NetworkAndAppsTest.client.installApp("filius.software.www.WebBrowser",true))throw new AssertionError("Install browser/server");
                WebServer web=(WebServer)NetworkAndAppsTest.server.holeSoftware("filius.software.www.WebServer");
                Dateisystem fs=NetworkAndAppsTest.server.getDateisystem();
                javax.swing.tree.DefaultMutableTreeNode folder=fs.verzeichnisKnoten(fs.holeRootPfad()+Dateisystem.FILE_SEPARATOR+"webserver");
                java.awt.image.BufferedImage sample=new java.awt.image.BufferedImage(8,8,java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D sampleGraphics=sample.createGraphics();sampleGraphics.setColor(java.awt.Color.RED);sampleGraphics.fillRect(0,0,8,8);sampleGraphics.dispose();
                java.io.ByteArrayOutputStream imageBytes=new java.io.ByteArrayOutputStream();javax.imageio.ImageIO.write(sample,"png",imageBytes);
                fs.speicherDatei(folder,new Datei("qa.png","png",java.util.Base64.getEncoder().encodeToString(imageBytes.toByteArray())));
                fs.speicherDatei(folder,new Datei("index.html","html","<html><head><title>Filius Test</title></head><body><h1>"+TOKEN+"</h1><img src='qa.png'><a href=\"/second.html\">Weiter</a></body></html>"));
                fs.speicherDatei(folder,new Datei("second.html","html","<html><body>"+TOKEN+"_SECOND</body></html>"));
                fs.speicherDatei(folder,new Datei("light.html","html","<html><head><style>body { background-color: white; color: black; }</style></head><body>"+TOKEN+"_LIGHT<a href='/index.html'>Zurück</a></body></html>"));
                fs.speicherDatei(folder,new Datei("attribute.html","html","<html><body bgcolor='#ffffff'>"+TOKEN+"_ATTRIBUTE<a href='/index.html'>Zurück</a></body></html>"));
                fs.speicherDatei(folder,new Datei("gray.html","html","<html><head><style>body{background-color:#737373}</style></head><body>"+TOKEN+"_GRAY<a href='/index.html'>Zurück</a></body></html>"));
                web.setAktiv(true);
                GUIDesktopPanel desktop=new GUIDesktopPanel((Betriebssystem)NetworkAndAppsTest.client);
                window=(GUIApplicationWebBrowserWindow)desktop.starteAnwendung("filius.software.www.WebBrowser");
                browser=(WebBrowser)NetworkAndAppsTest.client.holeSoftware("filius.software.www.WebBrowser");
                browser.hinzuBeobachter((observable,value)-> {
                    if(value instanceof HTTPNachricht) { message.set((HTTPNachricht)value);response.countDown(); }
                });
                response=new CountDownLatch(1);
                ((JTextField)field("urlFeld").get(window)).setText("http://192.168.10.3/index.html");
                ((JButton)field("goButton").get(window)).doClick();
            }catch(Exception e){throw new RuntimeException(e);}
        });
        awaitPage(200,TOKEN);
        pageContrast();
        ServiceEndToEndTest.waitFor(()->Files.exists(Path.of(browser.getBrowserCacheDirectory(),"qa.png")),10,"Embedded HTTP image cached");
        java.awt.image.BufferedImage cached=javax.imageio.ImageIO.read(Path.of(browser.getBrowserCacheDirectory(),"qa.png").toFile());
        if(cached==null || cached.getRGB(0,0)!=java.awt.Color.RED.getRGB())throw new AssertionError("HTTP image content did not survive transfer");
        System.out.println("PASS HTTP IMAGE: embedded PNG retrieved over simulated connection with matching pixel data");
        System.out.println("PASS HTTP: browser address field + Go button -> simulated TCP/HTTP server -> rendered HTML");
        response=new CountDownLatch(1);
        SwingUtilities.invokeAndWait(()-> {
            try {
                JEditorPane page=(JEditorPane)field("anzeigeFeld").get(window);
                HyperlinkEvent link=new HyperlinkEvent(page,HyperlinkEvent.EventType.ACTIVATED,new java.net.URL("http://192.168.10.3/second.html"));
                for(HyperlinkListener listener:page.getHyperlinkListeners())listener.hyperlinkUpdate(link);
            }catch(Exception e){throw new RuntimeException(e);}
        });
        awaitPage(200,TOKEN+"_SECOND");
        System.out.println("PASS HTTP: activated HTML hyperlink retrieves and displays second page");
        NetworkAndAppsTest.server.installApp("filius.software.dns.DNSServer",true);
        filius.software.dns.DNSServer dns=(filius.software.dns.DNSServer)NetworkAndAppsTest.server.holeSoftware("filius.software.dns.DNSServer");
        dns.hinzuRecord("www.schule.test","A","192.168.10.3");dns.setAktiv(true);
        ServiceEndToEndTest.waitFor(dns::isStarted,10,"DNS listener ready before first query");
        NetworkAndAppsTest.client.setDNSServer("192.168.10.3");
        if(!"192.168.10.3".equals(NetworkAndAppsTest.client.holeDNSClient().holeIPAdresse("www.schule.test")))
            throw new AssertionError("DNS did not resolve through simulated network");
        response=new CountDownLatch(1);
        SwingUtilities.invokeAndWait(()-> {
            try {
                ((JTextField)field("urlFeld").get(window)).setText("http://www.schule.test/index.html");
                ((JButton)field("goButton").get(window)).doClick();
            }catch(Exception e){throw new RuntimeException(e);}
        });
        awaitPage(200,TOKEN);
        System.out.println("PASS DNS + HTTP: name resolved over network and named website rendered in browser");
        pageContrast();
        ServiceEndToEndTest.waitFor(()->Files.exists(Path.of(browser.getBrowserCacheDirectory(),"qa.png")),10,"Embedded image ready for rendering");
        SwingUtilities.invokeAndWait(()-> {
            try {
                window.setSize(800,600);layout(window);
                java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(800,600,java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D graphics=image.createGraphics();window.printAll(graphics);graphics.dispose();
                int red=0;for(int y=0;y<600;y++)for(int x=0;x<800;x++)if((image.getRGB(x,y)&0xffffff)==0xff0000)red++;
                if(red<32)throw new AssertionError("Browser did not visually display embedded PNG: "+red);
                javax.imageio.ImageIO.write(image,"png",new java.io.File("target/full-qa/browser-rendered.png"));
            }catch(Exception e){throw new RuntimeException(e);}
        });
        response=new CountDownLatch(1);
        SwingUtilities.invokeAndWait(()-> {try {
            ((JTextField)field("urlFeld").get(window)).setText("http://www.schule.test/attribute.html");
            ((JButton)field("goButton").get(window)).doClick();
        }catch(Exception e){throw new RuntimeException(e);}});
        awaitPage(200,TOKEN+"_ATTRIBUTE");pageContrast();
        response=new CountDownLatch(1);
        SwingUtilities.invokeAndWait(()-> {try {
            ((JTextField)field("urlFeld").get(window)).setText("http://www.schule.test/light.html");
            ((JButton)field("goButton").get(window)).doClick();
        }catch(Exception e){throw new RuntimeException(e);}});
        awaitPage(200,TOKEN+"_LIGHT");pageContrast();
        response=new CountDownLatch(1);
        SwingUtilities.invokeAndWait(()-> {try {
            ((JTextField)field("urlFeld").get(window)).setText("http://www.schule.test/gray.html");
            ((JButton)field("goButton").get(window)).doClick();
        }catch(Exception e){throw new RuntimeException(e);}});
        awaitPage(200,TOKEN+"_GRAY");pageContrast();
        SwingUtilities.invokeAndWait(ThemeManager::toggle);pageContrast();
        SwingUtilities.invokeAndWait(ThemeManager::toggle);pageContrast();
        System.out.println("PASS HTML contrast: dark default pages, authored white page, links and both appearance modes");
        SwingUtilities.invokeAndWait(()-> {
            ThemeManager.toggle();ThemeManager.toggle();
            GUIContainer.getGUIContainer().getMenu().selectMode(GUIMainMenu.MODUS_ENTWURF);
            for(Window w:Window.getWindows())w.dispose();
        });
        System.out.println("PASS BROWSER END TO END");System.exit(0);
    }
    static void layout(Container c) { c.doLayout();for(Component child:c.getComponents())if(child instanceof Container)layout((Container)child); }
}
