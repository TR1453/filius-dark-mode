import filius.gui.ThemeManager;
import java.awt.Color;
import java.nio.file.*;
import javax.swing.*;

/** Exercises live switching, original-color recovery, contrast and persistence. */
public class ThemeSmokeTest {
    static double channel(int c) { double v = c / 255.0; return v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4); }
    static double lum(Color c) { return .2126 * channel(c.getRed()) + .7152 * channel(c.getGreen()) + .0722 * channel(c.getBlue()); }
    static void contrast(Color fg, Color bg) {
        double ratio = (Math.max(lum(fg), lum(bg)) + .05) / (Math.min(lum(fg), lum(bg)) + .05);
        if (ratio < 4.5) throw new AssertionError("Insufficient contrast: " + ratio + " " + fg + " " + bg);
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ThemeManager.initialize();
            if (args.length > 0) {
                if (ThemeManager.isDark()) throw new AssertionError("Saved light preference was not restored");
                System.out.println("PASS: preference restored after restart");
                return;
            }
            JFrame frame = new JFrame();
            JTextField input = new JTextField("192.168.0.1");
            input.setBackground(ThemeManager.background(Color.WHITE));
            input.setForeground(ThemeManager.foreground(Color.BLACK));
            frame.add(input);
            JTextArea terminal = new JTextArea("Terminal");
            terminal.setBackground(ThemeManager.background(Color.BLACK));
            terminal.setForeground(ThemeManager.foreground(Color.WHITE));
            frame.add(terminal, java.awt.BorderLayout.SOUTH);
            contrast(input.getForeground(), input.getBackground());
            contrast(UIManager.getColor("Label.foreground"), UIManager.getColor("Panel.background"));
            contrast(UIManager.getColor("TextField.selectionForeground"), UIManager.getColor("TextField.selectionBackground"));
            ThemeManager.toggle();
            JTextField freshLightField = new JTextField("Light mode");
            if (lum(freshLightField.getBackground()) < .5 || lum(freshLightField.getForeground()) > .3)
                throw new AssertionError("New text fields retained the dark palette after switching to light mode");
            if (ThemeManager.isDark() || !input.getForeground().equals(Color.BLACK) || !input.getBackground().equals(Color.WHITE))
                throw new AssertionError("Light mode did not restore original field colors");
            contrast(terminal.getCaretColor(), terminal.getBackground());
            ThemeManager.toggle();
            contrast(input.getForeground(), input.getBackground());
            ThemeManager.toggle();
            frame.dispose();
            System.out.println("PASS: dark contrast, selection contrast, dark/light/dark switching and original colors");
        });
        System.exit(0);
    }
}
