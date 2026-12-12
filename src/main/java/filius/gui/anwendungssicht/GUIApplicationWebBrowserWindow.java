/*
 ** This file is part of Filius, a network construction and simulation software.
 ** 
 ** Originally created at the University of Siegen, Institute "Didactics of
 ** Informatics and E-Learning" by a students' project group:
 **     members (2006-2007): 
 **         André Asschoff, Johannes Bade, Carsten Dittich, Thomas Gerding,
 **         Nadja Haßler, Ernst Johannes Klebert, Michell Weyer
 **     supervisors:
 **         Stefan Freischlad (maintainer until 2009), Peer Stechert
 ** Project is maintained since 2010 by Christian Eibl <filius@c.fameibl.de>
 **         and Stefan Freischlad
 ** Filius is free software: you can redistribute it and/or modify
 ** it under the terms of the GNU General Public License as published by
 ** the Free Software Foundation, either version 2 of the License, or
 ** (at your option) version 3.
 ** 
 ** Filius is distributed in the hope that it will be useful,
 ** but WITHOUT ANY WARRANTY; without even the implied
 ** warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR
 ** PURPOSE. See the GNU General Public License for more details.
 ** 
 ** You should have received a copy of the GNU General Public License
 ** along with Filius.  If not, see <http://www.gnu.org/licenses/>.
 */
package filius.gui.anwendungssicht;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Observable;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;
import javax.swing.text.html.FormSubmitEvent;
import javax.swing.text.html.FormSubmitEvent.MethodType;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;

import org.htmlparser.Parser;
import org.htmlparser.Tag;
import org.htmlparser.filters.TagNameFilter;
import org.htmlparser.util.NodeList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import filius.rahmenprogramm.EingabenUeberpruefung;
import filius.rahmenprogramm.Information;
import filius.software.www.HTTPNachricht;
import filius.software.www.WebBrowser;

public class GUIApplicationWebBrowserWindow extends GUIApplicationWindow {
    private static Logger LOG = LoggerFactory.getLogger(GUIApplicationWebBrowserWindow.class);

    private static final long serialVersionUID = 1L;

    private WebBrowser webBrowser ;

    private JPanel browserPanel;

    private JTextField urlFeld;

    private JEditorPane anzeigeFeld;

    private JButton goButton;

    public GUIApplicationWebBrowserWindow(final GUIDesktopPanel desktop, String appName) {
        super(desktop, appName);

        webBrowser = (WebBrowser) holeAnwendung();

        browserPanel = new JPanel(new BorderLayout());
        add(browserPanel, BorderLayout.CENTER);

        Box topBox = Box.createHorizontalBox();

        urlFeld = new JTextField("http://");
        urlFeld.setVisible(true);

        topBox.add(urlFeld);
        topBox.add(Box.createHorizontalStrut(5)); // Platz zw. urlFeld und
        // senden

        goButton = new JButton(messages.getString("webbrowser_msg2"));
        topBox.add(goButton);
        topBox.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        browserPanel.add(topBox, BorderLayout.NORTH);

        Box middleBox = Box.createHorizontalBox();
        middleBox.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        /* ActionListener */
        ActionListener al = new ActionListener() {

            public void actionPerformed(ActionEvent arg0) {
                URL url;

                url = erzeugeURL(urlFeld.getText());
                abrufenWebseite(url, null);
            }
        };
        goButton.addActionListener(al);

        /* KeyListener */
        urlFeld.addKeyListener(new KeyListener() {
            public void keyPressed(KeyEvent e) {
                URL url;

                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    // LOG.debug("\t"+getClass()+": enter pressed");
                    url = erzeugeURL(urlFeld.getText());
                    abrufenWebseite(url, null);
                }
            }

            public void keyReleased(KeyEvent arg0) {}

            public void keyTyped(KeyEvent arg0) {}
        });

        HTMLEditorKit ek = new HTMLEditorKit(); // Braucht er für SubmitEvent!
        ek.setAutoFormSubmission(false); // muss!

        anzeigeFeld = new JEditorPane();
        anzeigeFeld.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        anzeigeFeld.setEditorKit(ek);
        anzeigeFeld.setContentType("text/html"); // text/html muss bleiben
        // wegen folgendem Quelltext:
        anzeigeFeld.setText("<html><head><base href=\"file:bilder\"></head><body margin=\"0\">"
                + "<center><img src=\"browser_waterwolf_logo.png\" align=\"top\"></center>" + "</font>"
                + "</body></html>");

        filius.rahmenprogramm.SzenarioVerwaltung.saveStream(
                getClass().getResourceAsStream("/gfx/desktop/browser_waterwolf_logo.png"),
                webBrowser.getBrowserCacheDirectory() + "browser_waterwolf_logo.png");
        try {
            ((HTMLDocument) anzeigeFeld.getDocument())
                    .setBase(new URL("file:" + webBrowser.getBrowserCacheDirectory()));
        } catch (MalformedURLException e1) {
            LOG.debug("", e1);
        }
        anzeigeFeld.setEditable(false);
        anzeigeFeld.setBorder(null);
        hyperLinkListener(anzeigeFeld);
        anzeigeFeld.setVisible(true);
        JScrollPane spAnzeige = new JScrollPane(anzeigeFeld);

        middleBox.add(spAnzeige);

        browserPanel.add(middleBox, BorderLayout.CENTER);
    }

    private URL erzeugeURL(String ressource) {
        URL url = null;
        String[] teilstrings;
        String host = null, pfad = "";

        teilstrings = ressource.split("/");
        // Fuer den Fall, dass URL-Eingabe mit Hostadresse beginnt
        if (teilstrings.length > 0 && !teilstrings[0].equalsIgnoreCase("http:")) {
            if (EingabenUeberpruefung.isGueltig(teilstrings[0], EingabenUeberpruefung.musterDomain)
                    || EingabenUeberpruefung.isGueltig(teilstrings[0], EingabenUeberpruefung.musterIpAdresse)) {
                host = teilstrings[0];

                for (int i = 1; i < teilstrings.length; i++) {
                    pfad = pfad + "/" + teilstrings[i];
                }
            }
        }
        // Fuer den Fall, dass URL-Eingabe mit http:// beginnt
        if (teilstrings.length > 2 && teilstrings[0].equalsIgnoreCase("http:")) {
            if (EingabenUeberpruefung.isGueltig(teilstrings[2], EingabenUeberpruefung.musterDomain)
                    || EingabenUeberpruefung.isGueltig(teilstrings[2], EingabenUeberpruefung.musterIpAdresse)) {
                host = teilstrings[2];
            }
            for (int i = 3; i < teilstrings.length; i++) {
                pfad = pfad + "/" + teilstrings[i];
            }
        }

        if (host != null) {
            if (pfad.equals(""))
                pfad = "/";

            try {
                url = new URL("http", host, pfad);
            } catch (MalformedURLException e) {
                LOG.debug("", e);
            }
        }

        return url;
    }

    private void abrufenWebseite(URL url, String postDaten) {
        String host;

        if (url != null) {
            if (postDaten == null) {
                webBrowser.holeWebseite(url);
            } else {
                webBrowser.holeWebseite(url, postDaten);
            }
            if (url.getHost() == null || url.getHost().equals("")) {
                host = webBrowser.holeHost();
            } else {
                host = url.getHost();
            }
            urlFeld.setText(url.getProtocol() + "://" + host + url.getPath());
            setTitle(url.getProtocol() + "://" + host + url.getPath());

        } else {
            urlFeld.setText("http://");
        }
    }

    private void initialisiereWebseite(String quelltext) {
        Parser parser;
        NodeList liste;
        Tag tag;

        anzeigeFeld.setContentType("text/html");
        anzeigeFeld.setText(quelltext);
        applyPageContrast();

        parser = Parser.createParser(quelltext, null);

        try {
            liste = parser.parse(new TagNameFilter("title"));
            if (liste.size() > 0) {
                tag = (Tag) liste.elementAt(0);
                if (tag.getChildren() != null && tag.getChildren().size() > 0)
                    setTitle(tag.getChildren().elementAt(0).toHtml());
            }
        } catch (Exception e) {
            LOG.debug("", e);
        }
    }

    private void hyperLinkListener(JEditorPane editorPane) {
        editorPane.addHyperlinkListener(new HyperlinkListener() {
            public void hyperlinkUpdate(HyperlinkEvent e) {
                URL url = null, tmp;
                String pfad;

                // Hier wird auf einen Klick reagiert
                if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                    tmp = ((HTMLDocument) anzeigeFeld.getDocument()).getBase();

                    if (e.getURL().getProtocol().equals(tmp.getProtocol())) {
                        try {
                            pfad = e.getURL().getFile().replace(tmp.getFile(), "/");
                            url = new URL("http", "", pfad);
                        } catch (MalformedURLException e1) {
                            LOG.debug("", e);
                        }
                    } else {
                        url = e.getURL();
                    }

                    // in diesem Fall kam das Event vom Submit-Button:
                    if (e instanceof FormSubmitEvent) {
                        // Zerlegen erfolgt erst im Server
                        String postDatenteil = "";
                        FormSubmitEvent formSubmitEvent = (FormSubmitEvent) e;
                        if (formSubmitEvent.getMethod() == MethodType.POST) {
                            postDatenteil = formSubmitEvent.getData();
                        }
                        abrufenWebseite(url, postDatenteil);
                    } else {
                        abrufenWebseite(url, null);
                    }

                }

            }
        });
    }

    public void update(Observable arg0, Object arg1) {
        if (!javax.swing.SwingUtilities.isEventDispatchThread()) {
            javax.swing.SwingUtilities.invokeLater(() -> update(arg0, arg1));
            return;
        }
        LOG.trace("INVOKED (" + this.hashCode() + ") " + getClass() + " (GUIApplicationWebBrowserWindow), update("
                + arg0 + "," + arg1 + ")");
        if (arg1 == null) {
            anzeigeFeld.updateUI();
        } else if (arg1 instanceof HTTPNachricht) {
            if (((HTTPNachricht) arg1).getDaten() == null) {
                anzeigeFeld.updateUI();
            } else {
                initialisiereWebseite(((HTTPNachricht) arg1).getDaten());
            }
        } else {
            // LOG.debug(arg1);
        }
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (anzeigeFeld != null) javax.swing.SwingUtilities.invokeLater(this::applyPageContrast);
    }

    private static double luminance(java.awt.Color color) {
        double result = 0;
        double[] weights = {.2126, .7152, .0722};
        int[] values = {color.getRed(), color.getGreen(), color.getBlue()};
        for (int i = 0; i < values.length; i++) {
            double value = values[i] / 255.0;
            result += weights[i] * (value <= .04045 ? value / 12.92 : Math.pow((value + .055) / 1.055, 2.4));
        }
        return result;
    }

    private static double contrast(java.awt.Color first, java.awt.Color second) {
        return (Math.max(luminance(first), luminance(second)) + .05)
                / (Math.min(luminance(first), luminance(second)) + .05);
    }

    private static String css(java.awt.Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static java.awt.Color readable(java.awt.Color background, java.awt.Color preferred) {
        if (contrast(preferred, background) >= 4.5) return preferred;
        return contrast(java.awt.Color.BLACK, background) >= 4.5 ? java.awt.Color.BLACK : java.awt.Color.WHITE;
    }

    private void applyPageContrast() {
        if (anzeigeFeld == null || !(anzeigeFeld.getDocument() instanceof HTMLDocument)) return;
        javax.swing.text.html.StyleSheet styles = ((HTMLDocument) anzeigeFeld.getDocument()).getStyleSheet();
        javax.swing.text.AttributeSet body = styles.getRule("body");
        java.awt.Color background = styles.getBackground(body);
        if (background == null) background = anzeigeFeld.getBackground();
        javax.swing.text.ElementIterator elements = new javax.swing.text.ElementIterator(anzeigeFeld.getDocument());
        for (javax.swing.text.Element element = elements.first(); element != null; element = elements.next()) {
            if (element.getAttributes().getAttribute(javax.swing.text.StyleConstants.NameAttribute)
                    == javax.swing.text.html.HTML.Tag.BODY) {
                javax.swing.text.AttributeSet inline = styles.translateHTMLToCSS(element.getAttributes());
                java.awt.Color declaredBackground = styles.getBackground(inline);
                if (declaredBackground != null) background = declaredBackground;
                break;
            }
        }
        java.awt.Color foreground = styles.getForeground(body);
        if (contrast(foreground, background) < 4.5) {
            java.awt.Color readable = luminance(background) > .18 ? java.awt.Color.BLACK : new java.awt.Color(232, 237, 245);
            styles.addRule("body { color: " + css(readable(background, readable)) + "; }");
        }
        java.awt.Color link = styles.getForeground(styles.getRule("a"));
        if (contrast(link, background) < 4.5) {
            java.awt.Color readable = luminance(background) > .18 ? new java.awt.Color(0, 60, 160) : new java.awt.Color(117, 181, 255);
            styles.addRule("a { color: " + css(readable(background, readable)) + "; }");
        }
        anzeigeFeld.revalidate();
        anzeigeFeld.repaint();
    }
}
