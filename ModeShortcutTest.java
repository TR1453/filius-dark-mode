import filius.Main;
import filius.gui.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import javax.swing.*;

public class ModeShortcutTest {
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()->{
            GUIContainer gui=GUIContainer.getGUIContainer();
            int[] modes={GUIMainMenu.MODUS_ENTWURF,GUIMainMenu.MODUS_AKTION,GUIMainMenu.MODUS_DOKUMENTATION};
            for(int key:new int[]{3,1,2,1}){
                KeyEvent event=new KeyEvent(gui.getDesignpanel(),KeyEvent.KEY_PRESSED,0,InputEvent.CTRL_DOWN_MASK,KeyEvent.VK_0+key,(char)('0'+key));
                KeyboardFocusManager.getCurrentKeyboardFocusManager().dispatchEvent(event);
                if(gui.getActiveSite()!=modes[key-1])throw new AssertionError("Mode shortcut failed: "+key);
            }
            ZoomView view=(ZoomView)gui.getScrollPane().getViewport().getView();
            JTextField field=new JTextField();JMainFrame.getJMainFrame().add(field,BorderLayout.SOUTH);
            if(view.navigationKey(new KeyEvent(field,KeyEvent.KEY_PRESSED,0,0,KeyEvent.VK_SPACE,' ')))throw new AssertionError("Space swallowed in text field");
            JButton button=new JButton();JMainFrame.getJMainFrame().add(button,BorderLayout.NORTH);
            if(!view.navigationKey(new KeyEvent(button,KeyEvent.KEY_PRESSED,0,0,KeyEvent.VK_SPACE,' ')))throw new AssertionError("Space pan unavailable after toolbar focus");
            view.setPanning(false);
            for(Window window:Window.getWindows())window.dispose();
            System.out.println("PASS: Ctrl+1/2/3 switch actual editor modes; text fields keep spaces and toolbar focus supports panning");
        });System.exit(0);
    }
}
