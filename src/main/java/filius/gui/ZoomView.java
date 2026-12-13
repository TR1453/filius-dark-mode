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
    private boolean panEnabled;
    private Point panStart;
    private Point panPosition;
    private JScrollPane wheelPane;
    private MouseWheelListener[] normalWheel = new MouseWheelListener[0];
    private double wheelRemainder;
    private final MouseWheelListener wheelHandler = this::wheelMoved;
    private final java.beans.PropertyChangeListener wheelUiListener = event -> {
        if (event.getSource() == wheelPane) wrapWheelListeners();
    };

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
            public void mousePressed(MouseEvent e) {
                if (panEnabled && SwingUtilities.isLeftMouseButton(e)) {
                    panStart = e.getLocationOnScreen();
                    panPosition = viewport().getViewPosition();
                    e.consume();
                } else forward(e);
            }
            public void mouseReleased(MouseEvent e) {
                if (panStart != null || panEnabled) { panStart = null; e.consume(); }
                else forward(e);
            }
            public void mouseClicked(MouseEvent e) { if (panEnabled) e.consume(); else forward(e); }
            public void mouseMoved(MouseEvent e) { if (panEnabled) e.consume(); else forward(e); }
            public void mouseDragged(MouseEvent e) {
                if (panStart != null) {
                    Point current = e.getLocationOnScreen();
                    moveViewport(new Point(panPosition.x + panStart.x-current.x, panPosition.y + panStart.y-current.y));
                    e.consume();
                } else if (!panEnabled) forward(e);
            }
            public void mouseExited(MouseEvent e) { if (hovered != null) send(hovered, e, MouseEvent.MOUSE_EXITED); hovered = null; }
        };
        input.addMouseListener(adapter);
        input.addMouseMotionListener(adapter);
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.PARENT_CHANGED) != 0) configureViewport();
        });
    }

    public double getZoom() { return zoom; }
    public boolean navigationKey(KeyEvent event) {
        if (event.getKeyCode() != KeyEvent.VK_SPACE) return false;
        if (event.getID() == KeyEvent.KEY_RELEASED && panEnabled) { setPanning(false); return true; }
        Component source = event.getSource() instanceof Component ? (Component)event.getSource() : null;
        if (source == null || source instanceof javax.swing.text.JTextComponent || !isShowing()
                || SwingUtilities.getWindowAncestor(source) != SwingUtilities.getWindowAncestor(this)) return false;
        if (event.getID() == KeyEvent.KEY_PRESSED && !event.isControlDown() && !event.isAltDown()) {
            setPanning(true); return true;
        }
        return panEnabled;
    }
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
            JScrollPane pane = (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
            if (pane != null && pane != wheelPane) {
                if (wheelPane != null) {
                    wheelPane.removePropertyChangeListener("UI", wheelUiListener);
                    wheelPane.removeMouseWheelListener(wheelHandler);
                    for (MouseWheelListener listener : normalWheel) wheelPane.addMouseWheelListener(listener);
                }
                wheelPane = pane;
                wheelRemainder = 0;
                wrapWheelListeners();
                pane.addPropertyChangeListener("UI", wheelUiListener);
            }
        }
    }

    private JViewport viewport() { return getParent() instanceof JViewport ? (JViewport)getParent() : null; }

    private void wrapWheelListeners() {
        wheelPane.removeMouseWheelListener(wheelHandler);
        normalWheel = wheelPane.getMouseWheelListeners();
        for (MouseWheelListener listener : normalWheel) wheelPane.removeMouseWheelListener(listener);
        wheelPane.addMouseWheelListener(wheelHandler);
    }

    private void wheelMoved(MouseWheelEvent event) {
        if (!event.isControlDown()) {
            for (MouseWheelListener listener : normalWheel) listener.mouseWheelMoved(event);
            return;
        }
        wheelRemainder += event.getPreciseWheelRotation();
        int steps = (int)wheelRemainder;
        wheelRemainder -= steps;
        JViewport viewport = viewport();
        if (viewport != null && steps != 0) {
            Point anchor = SwingUtilities.convertPoint(event.getComponent(), event.getPoint(), viewport);
            Point oldPosition = viewport.getViewPosition();
            double logicalX = (oldPosition.x+anchor.x)/zoom;
            double logicalY = (oldPosition.y+anchor.y)/zoom;
            setZoom(zoom-steps*.25);
            moveViewport(new Point((int)Math.round(logicalX*zoom-anchor.x), (int)Math.round(logicalY*zoom-anchor.y)));
        }
        event.consume();
    }

    private void moveViewport(Point point) {
        JViewport viewport = viewport();
        if (viewport == null) return;
        Dimension size = viewport.getViewSize(), extent = viewport.getExtentSize();
        viewport.setViewPosition(new Point(Math.max(0,Math.min(point.x,Math.max(0,size.width-extent.width))),
                Math.max(0,Math.min(point.y,Math.max(0,size.height-extent.height)))));
    }

    public void setPanning(boolean enabled) {
        panEnabled = enabled;
        if (!enabled) panStart = null;
        pressed = null;
        input.setVisible(zoom != 1 || enabled);
        input.setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR) : Cursor.getDefaultCursor());
    }
    protected void paintComponent(Graphics graphics) {
        graphics.setColor(ThemeManager.canvas());
        graphics.fillRect(0, 0, getWidth(), getHeight());
    }
    public void paintImmediately(int x, int y, int width, int height) {
        // Child dirty regions are expressed in logical coordinates, so redraw the physical view.
        Rectangle visible = getVisibleRect();
        super.paintImmediately(visible.x, visible.y, visible.width, visible.height);
    }
    public void repaint(long delay, int x, int y, int width, int height) {
        Rectangle visible = getVisibleRect();
        super.repaint(delay, visible.x, visible.y, visible.width, visible.height);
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
        input.setVisible(zoom != 1 || panEnabled);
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
        setToolTipText("Zoom: " + Math.round(zoom * 100) + "% (Strg + Mausrad / Plus / Minus, Strg + 0; Leertaste + Ziehen: verschieben)");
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
        // Selection, cable previews and device movement already invalidate their changed
        // components. A passive mouse move must not redraw the entire workspace.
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
