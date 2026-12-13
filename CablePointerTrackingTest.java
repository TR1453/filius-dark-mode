import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import javax.swing.*;

public class CablePointerTrackingTest {
    static int checks;
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
    public static void main(String[] args)throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            try {
                GUIContainer gui=FullWorkflowTest.gui=GUIContainer.getGUIContainer();
                ZoomView view=FullWorkflowTest.zoom=(ZoomView)gui.getScrollPane().getViewport().getView();
                FullWorkflowTest.create=GUIContainer.class.getDeclaredMethod("neuerKnoten",int.class,int.class,JSidebarButton.class);
                FullWorkflowTest.create.setAccessible(true);
                gui.clearAllItems();GUIKnotenItem node=FullWorkflowTest.add(Notebook.TYPE,160,160);
                for(double scale:new double[]{.5,1,1.25,2,3}) {
                    view.setZoom(scale);gui.getScrollPane().getViewport().setViewPosition(new Point());
                    GUIEvents.getGUIEvents().resetAndShowCablePreview(200,200);FullWorkflowTest.click(node);
                    check(gui.getZiel2Label()!=null,"Temporary cable endpoint exists");
                    JViewport viewport=gui.getScrollPane().getViewport();viewport.setViewPosition(new Point(120,90));
                    Point previousPointer=null,previousPreview=null;
                    for(Point at:new Point[]{new Point(100,90),new Point(180,140),new Point(260,180)}) {
                        Point pixel=SwingUtilities.convertPoint(viewport,at,view);
                        Point logical=new Point(view.logical(pixel.x),view.logical(pixel.y));
                        Point screen=new Point(pixel);SwingUtilities.convertPointToScreen(screen,view);
                        check(gui.workspacePointFromScreen(screen).equals(logical),"Screen/scroll/menu/zoom conversion");
                        Component input=view.getComponent(0);
                        if(scale==1){var field=GUIContainer.class.getDeclaredField("designListenerPanel");field.setAccessible(true);input=(Component)field.get(gui);}
                        int eventId=at.x==180?MouseEvent.MOUSE_DRAGGED:MouseEvent.MOUSE_MOVED;
                        input.dispatchEvent(new MouseEvent(input,eventId,0,eventId==MouseEvent.MOUSE_DRAGGED?InputEvent.BUTTON1_DOWN_MASK:0,pixel.x,pixel.y,0,false));
                        JSidebarButton end=gui.getZiel2Label();
                        check(new Point(end.getX()+end.getWidth()/2,end.getY()+end.getHeight()/2).equals(logical),"Cable endpoint tracks pointer at "+scale);
                        Point preview=gui.getKabelvorschau().getLocation();
                        if(previousPointer!=null)check(preview.x-previousPreview.x==logical.x-previousPointer.x && preview.y-previousPreview.y==logical.y-previousPointer.y,"Preview tracks exact pointer delta");
                        check(preview.x<logical.x && preview.y<logical.y,"Plug tip anchored rather than preview top-left");
                        previousPointer=logical;previousPreview=preview;
                    }
                    var cursorField=GUIDesignSidebar.class.getDeclaredField("newCableCursor");cursorField.setAccessible(true);
                    Component palette=(Component)cursorField.get(gui.getSidebar());
                    Point palettePoint=SwingUtilities.convertPoint(viewport,210,120,palette);
                    Point expected=gui.workspacePoint(new MouseEvent(palette,MouseEvent.MOUSE_DRAGGED,0,InputEvent.BUTTON1_DOWN_MASK,palettePoint.x,palettePoint.y,0,false));
                    palette.dispatchEvent(new MouseEvent(palette,MouseEvent.MOUSE_DRAGGED,0,InputEvent.BUTTON1_DOWN_MASK,palettePoint.x,palettePoint.y,0,false));
                    JSidebarButton end=gui.getZiel2Label();
                    check(new Point(end.getX()+end.getWidth()/2,end.getY()+end.getHeight()/2).equals(expected),"Palette drag tracks pointer at "+scale);
                    GUIEvents.getGUIEvents().resetAndHideCablePreview();
                }
                for(Window window:Window.getWindows())window.dispose();
            }catch(Exception error){throw new RuntimeException(error);}
        });
        System.out.println("PASS: "+checks+" cable pointer checks at 50/100/125/200/300 percent including scroll and menu offsets");System.exit(0);
    }
}
