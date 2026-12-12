package filius.gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/** Scales the workspace without changing any saved device or documentation coordinates. */
public final class ZoomView extends JComponent {
    private final JComponent content;
    private final JComponent input = new JComponent() { };
    private double zoom = 1;
    private Component pressed;
    private Component hovered;

    public ZoomView(JComponent content) {
        this.content = content;
        setOpaque(true);
        setDoubleBuffered(false);
        content.setDoubleBuffered(false);
        setLayout(null);
        add(content);
        add(input);
        setComponentZOrder(input, 0);
        input.setVisible(false);
        MouseAdapter adapter = new MouseAdapter() {
            public void mousePressed(MouseEvent e) { forward(e); }
            public void mouseReleased(MouseEvent e) { forward(e); }
            public void mouseClicked(MouseEvent e) { forward(e); }
            public void mouseMoved(MouseEvent e) { forward(e); }
            public void mouseDragged(MouseEvent e) { forward(e); }
            public void mouseExited(MouseEvent e) { if (hovered != null) send(hovered, e, MouseEvent.MOUSE_EXITED); hovered = null; }
        };
        input.addMouseListener(adapter);
        input.addMouseMotionListener(adapter);
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.PARENT_CHANGED) != 0) configureViewport();
        });
    }

    public double getZoom() { return zoom; }
    public int logical(int physical) { return (int)Math.round(physical / zoom); }
    public Dimension getPreferredSize() {
        Dimension size = content.getPreferredSize();
        return new Dimension((int)Math.ceil(size.width * zoom), (int)Math.ceil(size.height * zoom));
    }
    public void doLayout() {
        Dimension size = content.getPreferredSize();
        content.setBounds(0, 0, size.width, size.height);
        input.setBounds(0, 0, getWidth(), getHeight());
    }
    protected boolean isPaintingOrigin() { return true; }
    public boolean isOptimizedDrawingEnabled() { return false; }
    private void configureViewport() {
        if (getParent() instanceof JViewport) {
            // Blitting copies old physical pixels and is invalid after changing the transform.
            ((JViewport)getParent()).setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        }
    }
    protected void paintComponent(Graphics graphics) {
        graphics.setColor(ThemeManager.canvas());
        graphics.fillRect(0, 0, getWidth(), getHeight());
    }
    public void paintImmediately(int x, int y, int width, int height) {
        // Child dirty regions are expressed in logical coordinates, so redraw the physical view.
        super.paintImmediately(0, 0, getWidth(), getHeight());
    }
    public void repaint(long delay, int x, int y, int width, int height) {
        super.repaint(delay, 0, 0, getWidth(), getHeight());
    }
    protected void paintChildren(Graphics graphics) {
        Graphics2D scaled = (Graphics2D) graphics.create();
        scaled.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        scaled.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        scaled.scale(zoom, zoom);
        // Swing's shared double buffer is in screen coordinates and cannot be reused under a scale.
        content.printAll(scaled);
        scaled.dispose();
    }

    public void setZoom(double requested) {
        double next = Math.max(.5, Math.min(3, requested));
        if (Math.abs(next - zoom) < .0001) return;
        JViewport viewport = getParent() instanceof JViewport ? (JViewport)getParent() : null;
        configureViewport();
        Dimension extent = viewport == null ? new Dimension() : viewport.getExtentSize();
        Point position = viewport == null ? new Point() : viewport.getViewPosition();
        double centerX = (position.x + extent.width / 2.0) / zoom;
        double centerY = (position.y + extent.height / 2.0) / zoom;
        zoom = next;
        input.setVisible(zoom != 1);
        pressed = null;
        hovered = null;
        revalidate();
        if (viewport != null) {
            Dimension size = getPreferredSize();
            viewport.setViewSize(size);
            doLayout();
            viewport.setViewPosition(new Point(
                    Math.max(0, Math.min(Math.max(0,size.width-extent.width), (int)Math.round(centerX*zoom-extent.width/2.0))),
                    Math.max(0, Math.min(Math.max(0,size.height-extent.height), (int)Math.round(centerY*zoom-extent.height/2.0)))));
        }
        setToolTipText("Zoom: " + Math.round(zoom * 100) + "% (Strg + Plus / Minus, Strg + 0)");
        repaint();
    }

    /** 1: zoom in, -1: zoom out, 2: reset, 0: unrelated shortcut. */
    public static int shortcut(KeyEvent event) {
        if (event.getID() != KeyEvent.KEY_PRESSED || !event.isControlDown() || event.isAltDown()) return 0;
        int key = event.getKeyCode();
        if (key == KeyEvent.VK_ADD || key == KeyEvent.VK_PLUS || key == KeyEvent.VK_EQUALS || event.getKeyChar() == '+') return 1;
        if (key == KeyEvent.VK_SUBTRACT || key == KeyEvent.VK_MINUS || event.getKeyChar() == '-') return -1;
        if (key == KeyEvent.VK_0 || key == KeyEvent.VK_NUMPAD0) return 2;
        return 0;
    }

    private void forward(MouseEvent event) {
        Component target = mouseTarget(content, logical(event.getX()), logical(event.getY()));
        if (event.getID() == MouseEvent.MOUSE_MOVED && target != hovered) {
            if (hovered != null) send(hovered, event, MouseEvent.MOUSE_EXITED);
            hovered = target;
            if (hovered != null) send(hovered, event, MouseEvent.MOUSE_ENTERED);
        }
        if (event.getID() == MouseEvent.MOUSE_PRESSED) pressed = target;
        if (pressed != null && (event.getID() == MouseEvent.MOUSE_DRAGGED || event.getID() == MouseEvent.MOUSE_RELEASED)) target = pressed;
        if (target != null) {
            send(target, event, event.getID());
            input.setCursor(target.getCursor());
        }
        if (event.getID() == MouseEvent.MOUSE_RELEASED) pressed = null;
        event.consume();
        repaint();
    }
    private static Component mouseTarget(Component component, int x, int y) {
        if (!component.isVisible() || !component.contains(x, y)) return null;
        if (component instanceof Container) {
            // Match Swing's input targeting: decorative drag/cable previews must not
            // hide an interactive sibling underneath them in the layered workspace.
            for (Component child : ((Container)component).getComponents()) {
                Component target = mouseTarget(child, x-child.getX(), y-child.getY());
                if (target != null) return target;
            }
        }
        return component.getMouseListeners().length > 0 || component.getMouseMotionListeners().length > 0
                ? component : null;
    }
    private void send(Component target, MouseEvent original, int id) {
        Point point = SwingUtilities.convertPoint(content, logical(original.getX()), logical(original.getY()), target);
        target.dispatchEvent(new MouseEvent(target, id, original.getWhen(), original.getModifiersEx(),
                point.x, point.y, original.getXOnScreen(), original.getYOnScreen(),
                original.getClickCount(), original.isPopupTrigger(),
                id == MouseEvent.MOUSE_ENTERED || id == MouseEvent.MOUSE_EXITED ? MouseEvent.NOBUTTON : original.getButton()));
    }

    public MouseEvent fromSidebar(MouseEvent event, int sidebarWidth) {
        return new MouseEvent(event.getComponent(), event.getID(), event.getWhen(), event.getModifiersEx(),
                sidebarWidth + logical(event.getX()-sidebarWidth), logical(event.getY()),
                event.getXOnScreen(), event.getYOnScreen(), event.getClickCount(), event.isPopupTrigger(), event.getButton());
    }

    public static void showPopup(JPopupMenu popup, Component invoker, int x, int y) {
        Container ancestor = SwingUtilities.getAncestorOfClass(ZoomView.class, invoker);
        if (ancestor instanceof ZoomView) {
            ZoomView view = (ZoomView)ancestor;
            Point point = SwingUtilities.convertPoint(invoker, x, y, view.content);
            popup.show(view, (int)Math.round(point.x * view.zoom), (int)Math.round(point.y * view.zoom));
        } else popup.show(invoker, x, y);
    }
}
