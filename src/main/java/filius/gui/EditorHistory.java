package filius.gui;

import filius.gui.netzwerksicht.*;
import filius.hardware.*;
import filius.hardware.knoten.*;
import filius.rahmenprogramm.SzenarioVerwaltung;
import java.awt.*;
import java.awt.event.*;
import java.beans.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import org.slf4j.LoggerFactory;

/** Bounded, in-memory edit history. No serialization or changes to the project format. */
@SuppressWarnings("deprecation")
public final class EditorHistory {
    private static EditorHistory instance;
    private final GUIContainer gui = GUIContainer.getGUIContainer();
    private final List<State> states = new ArrayList<>();
    private int index;
    private boolean restoring, queued, gesture;
    private final JMenuItem undo = new JMenuItem("Rückgängig"), redo = new JMenuItem("Wiederholen");
    private static final Map<Class<?>, List<PropertyDescriptor>> properties = new HashMap<>();

    public static void start() {
        if (!SwingUtilities.isEventDispatchThread()) { SwingUtilities.invokeLater(EditorHistory::start); return; }
        if (instance == null) instance = new EditorHistory();
    }
    public static EditorHistory getInstance() { return instance; }
    public static void refreshActionsIfStarted() { if(instance!=null)instance.updateActions(); }
    public static void resetIfStarted() {
        if (instance == null) return;
        if (!SwingUtilities.isEventDispatchThread()) { SwingUtilities.invokeLater(EditorHistory::resetIfStarted); return; }
        instance.states.clear(); instance.states.add(State.capture(instance.gui)); instance.index=0;
        instance.gesture=false; instance.updateActions();
    }
    private EditorHistory() {
        states.add(State.capture(gui));
        undo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        redo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        undo.addActionListener(e -> undo()); redo.addActionListener(e -> redo());
        JMenu edit = new JMenu("Bearbeiten"); edit.add(undo); edit.add(redo);
        JMenuBar bar = JMainFrame.getJMainFrame().getJMenuBar();
        if (bar == null) { bar=new JMenuBar(); JMainFrame.getJMainFrame().setJMenuBar(bar); }
        bar.add(edit); JMainFrame.getJMainFrame().revalidate();
        SzenarioVerwaltung.getInstance().addObserver((source,value) -> requestCapture());
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (restoring || !(event.getSource() instanceof Component)) return;
            Component source=(Component)event.getSource();
            Window window=source instanceof Window ? (Window)source : SwingUtilities.getWindowAncestor(source);
            while (window != null && window != JMainFrame.getJMainFrame()) window=window.getOwner();
            if (window == null) return;
            if (event.getID()==MouseEvent.MOUSE_PRESSED)
                gesture=source instanceof ZoomView || SwingUtilities.getAncestorOfClass(ZoomView.class,source)!=null;
            else if (event.getID()==MouseEvent.MOUSE_RELEASED) { gesture=false; requestCapture(); }
            else if (event.getID()==WindowEvent.WINDOW_DEACTIVATED) { gesture=false; requestCapture(); }
            else if (event.getID()==KeyEvent.KEY_RELEASED || event.getID()==FocusEvent.FOCUS_LOST) requestCapture();
        }, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK | AWTEvent.FOCUS_EVENT_MASK | AWTEvent.WINDOW_EVENT_MASK);
        updateActions();
    }
    private boolean editable() { return gui.getActiveSite()!=GUIMainMenu.MODUS_AKTION; }
    public void requestCapture() {
        if (!SwingUtilities.isEventDispatchThread()) { SwingUtilities.invokeLater(this::requestCapture); return; }
        if (restoring || queued || !editable()) return;
        queued=true;
        SwingUtilities.invokeLater(() -> { queued=false; if (!gesture && !restoring && editable()) capture(); });
    }
    /** Complete one edit transaction; also used by keyboard actions and regression tests. */
    public void capture() {
        if (restoring || !editable()) return;
        State current=State.capture(gui);
        if (!current.equals(states.get(index))) {
            while(states.size()>index+1)states.remove(states.size()-1);
            states.add(current); index++;
            if(states.size()>101){states.remove(0);index--;}
            SzenarioVerwaltung.getInstance().setzeGeaendert();
        }
        updateActions();
    }
    public boolean canUndo(){return editable() && index>0;}
    public boolean canRedo(){return editable() && index+1<states.size();}
    private void commitInput() {
        Component focus=KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if(focus instanceof JTextField field && SwingUtilities.getWindowAncestor(field)==JMainFrame.getJMainFrame())field.postActionEvent();
    }
    public void undo(){commitInput();capture();if(canUndo())restore(index-1);}
    public void redo(){commitInput();capture();if(canRedo())restore(index+1);}
    private void updateActions(){undo.setEnabled(canUndo());redo.setEnabled(canRedo());}
    private void restore(int destination) {
        restoring=true;
        try {
            State target=states.get(destination);
            Hardware selected=gui.getProperty() instanceof JKonfiguration config ? config.holeHardware() : null;
            gui.setProperty(null);
            GUIEvents.getGUIEvents().resetAndHideCablePreview();gui.hideMarker();
            for(GUIDocuItem doc:gui.getDocuItems())doc.asDocuElement().setLocalFocus(false);
            for(GUIKabelItem cable:new ArrayList<>(gui.getCableItems()))
                if(!target.cables.contains(cable))cable.getDasKabel().anschluesseTrennen();
            for(var entry:target.interfaces.entrySet())entry.getKey().setNetzwerkInterfaces(new LinkedList<>(entry.getValue()));
            for(var entry:target.localPorts.entrySet())entry.getKey().setAnschluesse(new LinkedList<>(entry.getValue()));
            for(var entry:target.values.entrySet()) {
                Slot slot=entry.getKey();Object value=entry.getValue();
                if(!Objects.equals(slot.property.getReadMethod().invoke(slot.bean),value))
                    slot.property.getWriteMethod().invoke(slot.bean,value);
            }
            for(GUIKabelItem cable:target.cables)if(!gui.getCableItems().contains(cable))
                cable.getDasKabel().setAnschluesse(target.ports.get(cable).toArray(new Port[0]));
            gui.getKnotenItems().clear();gui.getKnotenItems().addAll(target.nodes);
            gui.getCableItems().clear();gui.getCableItems().addAll(target.cables);
            gui.getDocuItems().clear();gui.getDocuItems().addAll(target.docs);
            for(var entry:target.positions.entrySet()){
                entry.getKey().getImageLabel().setLocation(entry.getValue());
                entry.getKey().getImageLabel().setVisible(true);
            }
            gui.updateViewport();
            for(var entry:target.positions.entrySet())entry.getKey().getImageLabel().setLocation(entry.getValue());
            gui.updateCables();
            if(selected!=null && target.nodes.stream().anyMatch(node->node.getKnoten()==selected))gui.setProperty(selected);
            index=destination;
            // UI refreshes can normalize equivalent values. Keep the actual restored baseline.
            states.set(index,State.capture(gui));
            SzenarioVerwaltung.getInstance().setzeGeaendert();
        } catch(Exception error) {
            LoggerFactory.getLogger(EditorHistory.class).error("Undo/redo failed",error);
            JOptionPane.showMessageDialog(JMainFrame.getJMainFrame(),"Änderung konnte nicht zurückgenommen werden: "+error.getMessage());
        } finally {restoring=false;updateActions();}
    }
    private record Slot(Object bean, PropertyDescriptor property) { }
    private record State(List<GUIKnotenItem> nodes,List<GUIKabelItem> cables,List<GUIDocuItem> docs,
            Map<GUIKnotenItem,Point> positions,Map<Slot,Object> values,
            Map<InternetKnoten,List<NetzwerkInterface>> interfaces,
            Map<LokalerKnoten,List<Port>> localPorts,Map<GUIKabelItem,List<Port>> ports) {
        static State capture(GUIContainer gui) {
            State state=new State(new ArrayList<>(gui.getKnotenItems()),new ArrayList<>(gui.getCableItems()),
                new ArrayList<>(gui.getDocuItems()),new HashMap<>(),new LinkedHashMap<>(),new HashMap<>(),new HashMap<>(),new HashMap<>());
            for(GUIKnotenItem item:state.nodes) {
                state.positions.put(item,new Point(item.getImageLabel().getLocation()));
                state.remember(item.getKnoten());state.remember(item.getKnoten().getSystemSoftware());
                if(item.getKnoten().getSystemSoftware() instanceof filius.software.system.InternetKnotenBetriebssystem os)
                    state.remember(os.getDHCPServer());
                if(item.getKnoten() instanceof InternetKnoten internet) {
                    state.interfaces.put(internet,new ArrayList<>(internet.getNetzwerkInterfaces()));
                    for(NetzwerkInterface nic:internet.getNetzwerkInterfaces())state.remember(nic);
                }
                if(item.getKnoten() instanceof LokalerKnoten local)
                    state.localPorts.put(local,new ArrayList<>(local.getAnschluesse()));
            }
            for(GUIKabelItem cable:state.cables) {
                state.remember(cable.getDasKabel());
                state.ports.put(cable,new ArrayList<>(Arrays.asList(cable.getDasKabel().getAnschluesse())));
            }
            for(GUIDocuItem doc:state.docs)state.remember(doc,doc.getClass()==GUIDocuItem.class?doc.copyForPersistence():doc);
            return state;
        }
        private void remember(Object bean) {
            remember(bean,bean);
        }
        private void remember(Object bean,Object source) {
            if(bean==null)return;
            try {
                List<PropertyDescriptor> descriptors=properties.get(bean.getClass());
                if(descriptors==null) {
                    descriptors=new ArrayList<>();
                    for(PropertyDescriptor p:Introspector.getBeanInfo(bean.getClass(),Object.class).getPropertyDescriptors()) {
                        Class<?> type=p.getPropertyType();
                        if(p.getReadMethod()!=null && p.getWriteMethod()!=null && type!=null &&
                           (type.isPrimitive() || type.isEnum() || type==String.class || type==Color.class || type==Font.class ||
                            Number.class.isAssignableFrom(type) || type==Boolean.class))descriptors.add(p);
                    }
                    properties.put(bean.getClass(),descriptors);
                }
                for(PropertyDescriptor p:descriptors)values.put(new Slot(bean,p),p.getReadMethod().invoke(source));
            } catch(Exception error){throw new IllegalStateException("Cannot capture editor configuration",error);}
        }
    }
}
