import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.*;
import filius.rahmenprogramm.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import javax.swing.*;

/** Exercises automatic transaction boundaries across real Swing event-loop turns. */
public class UndoGestureTest {
    static GUIKnotenItem a,b;
    static Point origin;
    static void turn(Runnable action)throws Exception{SwingUtilities.invokeAndWait(action);}
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        turn(()-> {
            try {
                FullWorkflowTest.gui=GUIContainer.getGUIContainer();
                FullWorkflowTest.zoom=(ZoomView)FullWorkflowTest.gui.getScrollPane().getViewport().getView();
                FullWorkflowTest.create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);
                FullWorkflowTest.create.setAccessible(true);
                FullWorkflowTest.gui.clearAllItems();SzenarioVerwaltung.getInstance().reset();
                FullWorkflowTest.zoom.setZoom(1.25);
                a=FullWorkflowTest.add(Notebook.TYPE,160,160);
            }catch(Exception e){throw new RuntimeException(e);}
        });
        turn(()->{check(EditorHistory.getInstance().canUndo(),"Automatic add captured");UndoRedoTest.key(KeyEvent.VK_Z);check(FullWorkflowTest.gui.getKnotenItems().isEmpty(),"Automatic add undone");UndoRedoTest.key(KeyEvent.VK_Y);});
        turn(()->{try{b=FullWorkflowTest.add(Notebook.TYPE,500,160);}catch(Exception e){throw new RuntimeException(e);}});
        turn(()->{try{GUIEvents.getGUIEvents().resetAndShowCablePreview(0,0);FullWorkflowTest.click(a);FullWorkflowTest.click(b);GUIEvents.getGUIEvents().resetAndHideCablePreview();}catch(Exception e){throw new RuntimeException(e);}});
        turn(()->{check(FullWorkflowTest.gui.getCableItems().size()==1,"Mouse connection");UndoRedoTest.key(KeyEvent.VK_Z);check(FullWorkflowTest.gui.getCableItems().isEmpty(),"Automatic cable edit undone");UndoRedoTest.key(KeyEvent.VK_Y);origin=new Point(a.getImageLabel().getLocation());});
        int[] center=new int[2];
        turn(()->{center[0]=a.getImageLabel().getX()+a.getImageLabel().getWidth()/2;center[1]=a.getImageLabel().getY()+a.getImageLabel().getHeight()/2;mouse(MouseEvent.MOUSE_PRESSED,center[0],center[1],MouseEvent.BUTTON1);});
        for(int i=1;i<=20;i++){final int step=i;turn(()->mouse(MouseEvent.MOUSE_DRAGGED,center[0]+step,center[1]+step,MouseEvent.NOBUTTON));}
        turn(()->mouse(MouseEvent.MOUSE_RELEASED,center[0]+20,center[1]+20,MouseEvent.BUTTON1));
        turn(()->{
            check(!a.getImageLabel().getLocation().equals(origin),"Device moved");
            UndoRedoTest.key(KeyEvent.VK_Z);check(a.getImageLabel().getLocation().equals(origin),"One undo covers entire multi-event drag");
            UndoRedoTest.key(KeyEvent.VK_Y);check(a.getImageLabel().getLocation().equals(new Point(origin.x+20,origin.y+20)),"Redo whole drag");
            for(Window w:Window.getWindows())w.dispose();
        });
        System.out.println("PASS: automatic add/cable history and whole-gesture undo/redo across EDT turns");System.exit(0);
    }
    static void mouse(int id,int x,int y,int button){try{FullWorkflowTest.mouse(id,x,y,button,1);}catch(Exception e){throw new RuntimeException(e);}}
}
