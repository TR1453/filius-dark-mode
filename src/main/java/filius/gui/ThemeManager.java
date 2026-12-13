package filius.gui;

import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.*;
import javax.swing.text.JTextComponent;

/** Application palette, including legacy components with explicitly assigned colors. */
public final class ThemeManager {
    private static final Path SETTING = Paths.get(System.getProperty("user.home"), ".filius", "appearance.txt");
    private static boolean dark = true;
    private static final Color SURFACE = new Color(39, 44, 54);
    private static final Color CANVAS = new Color(27, 31, 39);
    private static final Color TEXT = new Color(232, 237, 245);
    private static final Color ACCENT = new Color(117, 181, 255);
    private static final Color SELECTION = new Color(57, 91, 134);
    private static final java.util.Set<Component> pending = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private static boolean themeUpdateQueued;
    private ThemeManager() { }

    public static void initialize() {
        try { dark = !Files.readString(SETTING).trim().equals("light"); }
        catch (IOException ignored) { }
        install();
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            Component component = null;
            if (event instanceof WindowEvent && event.getID() == WindowEvent.WINDOW_OPENED)
                component = ((WindowEvent) event).getWindow();
            else if (event instanceof ContainerEvent && event.getID() == ContainerEvent.COMPONENT_ADDED)
                component = ((ContainerEvent) event).getChild();
            if (component != null) {
                queueThemeUpdate(component);
            }
        }, AWTEvent.WINDOW_EVENT_MASK | AWTEvent.CONTAINER_EVENT_MASK);
    }

    private static void queueThemeUpdate(Component component) {
        synchronized (pending) {
            pending.add(component);
            if (themeUpdateQueued) return;
            themeUpdateQueued = true;
        }
        SwingUtilities.invokeLater(() -> {
            java.util.Set<Component> batch = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            synchronized (pending) {
                batch.addAll(pending);
                pending.clear();
                themeUpdateQueued = false;
            }
            // Construction emits an event for every child. Apply the finished tree once,
            // rather than recursively recoloring its subtree again for every event.
            for (Component target : batch) {
                boolean covered = false;
                for (Container parent = target.getParent(); parent != null; parent = parent.getParent()) {
                    if (batch.contains(parent)) { covered = true; break; }
                }
                if (!covered) apply(target);
            }
        });
    }

    public static boolean isDark() { return dark; }
    public static Color surface() { return dark ? SURFACE : UIManager.getColor("Panel.background"); }
    public static Color canvas() { return dark ? CANVAS : Color.WHITE; }

    private static class PaletteColor extends Color {
        final Color original;
        PaletteColor(Color original, Color mapped) {
            super(mapped.getRGB(), true);
            this.original = original;
        }
    }

    private static Color original(Color c) {
        return c instanceof PaletteColor ? ((PaletteColor) c).original : c;
    }

    public static Color background(Color value) {
        if (value == null) return null;
        if (value instanceof ColorUIResource) return value;
        Color c = original(value);
        if (!dark) return c;
        int max = Math.max(c.getRed(), Math.max(c.getGreen(), c.getBlue()));
        int min = Math.min(c.getRed(), Math.min(c.getGreen(), c.getBlue()));
        Color mapped;
        if (max - min < 12) mapped = max < 80 ? CANVAS : (max > 235 ? new Color(32, 37, 46) : SURFACE);
        else {
            float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
            mapped = Color.getHSBColor(hsb[0], Math.max(.28f, Math.min(hsb[1], .5f)), Math.min(hsb[2], .36f));
        }
        return new PaletteColor(c, new Color(mapped.getRed(), mapped.getGreen(), mapped.getBlue(), c.getAlpha()));
    }

    public static Color foreground(Color value) {
        if (value == null) return null;
        if (value instanceof ColorUIResource) return value;
        Color c = original(value);
        if (!dark) return c;
        int max = Math.max(c.getRed(), Math.max(c.getGreen(), c.getBlue()));
        int min = Math.min(c.getRed(), Math.min(c.getGreen(), c.getBlue()));
        Color mapped;
        if (max - min < 45) mapped = max < 100 || max > 220 ? TEXT : new Color(180, 190, 205);
        else {
            float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
            mapped = Color.getHSBColor(hsb[0], Math.min(hsb[1], .55f), Math.max(hsb[2], .92f));
        }
        return new PaletteColor(c, new Color(mapped.getRed(), mapped.getGreen(), mapped.getBlue(), c.getAlpha()));
    }

    private static void install() {
        MetalLookAndFeel.setCurrentTheme(dark ? new DefaultMetalTheme() {
            protected ColorUIResource getPrimary1() { return new ColorUIResource(65, 101, 145); }
            protected ColorUIResource getPrimary2() { return new ColorUIResource(63, 91, 126); }
            protected ColorUIResource getPrimary3() { return new ColorUIResource(51, 77, 110); }
            protected ColorUIResource getSecondary1() { return new ColorUIResource(100, 112, 131); }
            protected ColorUIResource getSecondary2() { return new ColorUIResource(66, 75, 90); }
            protected ColorUIResource getSecondary3() { return new ColorUIResource(SURFACE); }
            protected ColorUIResource getBlack() { return new ColorUIResource(TEXT); }
            protected ColorUIResource getWhite() { return new ColorUIResource(32, 37, 46); }
        } : new OceanTheme());
        try { UIManager.setLookAndFeel(new MetalLookAndFeel()); }
        catch (UnsupportedLookAndFeelException e) { throw new IllegalStateException(e); }
        if (dark) {
            String[] fields = {"TextField", "PasswordField", "FormattedTextField", "TextArea", "TextPane", "EditorPane", "List", "Table", "Tree"};
            for (String field : fields) {
                UIManager.getLookAndFeelDefaults().put(field + ".background", new ColorUIResource(CANVAS));
                UIManager.getLookAndFeelDefaults().put(field + ".foreground", new ColorUIResource(TEXT));
                UIManager.getLookAndFeelDefaults().put(field + ".selectionBackground", new ColorUIResource(57, 91, 134));
                UIManager.getLookAndFeelDefaults().put(field + ".selectionForeground", new ColorUIResource(Color.WHITE));
                UIManager.getLookAndFeelDefaults().put(field + ".caretForeground", new ColorUIResource(TEXT));
            }
            UIManager.getLookAndFeelDefaults().put("ToolTip.background", new ColorUIResource(SURFACE));
            UIManager.getLookAndFeelDefaults().put("ToolTip.foreground", new ColorUIResource(TEXT));
            UIManager.getLookAndFeelDefaults().put("TitledBorder.titleColor", new ColorUIResource(TEXT));
            UIManager.getLookAndFeelDefaults().put("Button.select", new ColorUIResource(57, 91, 134));
            UIManager.getLookAndFeelDefaults().put("Button.disabledText", new ColorUIResource(148, 159, 177));
        }
    }

    private static void apply(Component c) {
        if (!(c.getBackground() instanceof ColorUIResource)) c.setBackground(background(c.getBackground()));
        if (!(c.getForeground() instanceof ColorUIResource)) c.setForeground(foreground(c.getForeground()));
        if (c instanceof JTextComponent) {
            JTextComponent text = (JTextComponent) c;
            if (!java.util.Objects.equals(text.getCaretColor(), text.getForeground())) text.setCaretColor(text.getForeground());
            Color selection = dark ? SELECTION : UIManager.getColor("TextField.selectionBackground");
            Color selectedText = dark ? Color.WHITE : UIManager.getColor("TextField.selectionForeground");
            if (!java.util.Objects.equals(text.getSelectionColor(), selection)) text.setSelectionColor(selection);
            if (!java.util.Objects.equals(text.getSelectedTextColor(), selectedText)) text.setSelectedTextColor(selectedText);
        }
        if (c instanceof JComponent && ((JComponent)c).getBorder() instanceof TitledBorder) {
            TitledBorder border = (TitledBorder)((JComponent)c).getBorder();
            border.setTitleColor(foreground(border.getTitleColor()));
        }
        if (c instanceof Container) for (Component child : ((Container)c).getComponents()) apply(child);
    }

    public static void toggle() {
        dark = !dark;
        try { Files.createDirectories(SETTING.getParent()); Files.writeString(SETTING, dark ? "dark" : "light"); }
        catch (IOException e) { JOptionPane.showMessageDialog(null, "Darstellung konnte nicht gespeichert werden: " + e.getMessage()); }
        install();
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
            apply(window);
            window.repaint();
        }
    }
}
