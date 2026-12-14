import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.rahmenprogramm.*;
import java.awt.*;
import java.nio.file.*;
import javax.swing.*;

public class DocumentationFocusSaveTest {
    public static void main(String[] args)throws Exception{
        Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();System.exit(1);});
        Path fixture=Path.of("target/full-qa/final/FullWorkflowTest-home/Netzwerk Test ä 1.25.fls").toAbsolutePath();
        Main.main(new String[]{fixture.toString()});
        SwingUtilities.invokeAndWait(()->{
            try {
                GUIContainer gui=GUIContainer.getGUIContainer();gui.getMenu().selectMode(GUIMainMenu.MODUS_DOKUMENTATION);
                GUIDocuItem item=gui.getDocuItems().stream().filter(doc->doc.getType()==GUIDocuItem.TEXT).findFirst().orElseThrow();
                JDocuElement element=item.asDocuElement();Rectangle original=element.modelBounds();
                element.setLocalFocus(true);Rectangle editing=element.getBounds();
                if(editing.equals(original))throw new AssertionError("Expected editing handles");
                EditorHistory.getInstance().capture();
                if(!element.getBounds().equals(editing))throw new AssertionError("History changed live editing bounds");
                GUIDocuItem detached=item.copyForPersistence();
                if(!new Rectangle(detached.getX(),detached.getY(),detached.getWidth(),detached.getHeight()).equals(original))throw new AssertionError("Persistence bounds include editing handles");
                Path saved=Path.of(System.getProperty("user.home"),"Focused Documentation.fls");
                if(!SzenarioVerwaltung.getInstance().speichern(saved.toString(),gui.getKnotenItems(),gui.getCableItems(),gui.getDocuItems()))throw new AssertionError("Save failed");
                if(!element.getBounds().equals(editing))throw new AssertionError("Save disturbed documentation editing");
                SzenarioVerwaltung.getInstance().laden(saved.toString(),gui.getKnotenItems(),gui.getCableItems(),gui.getDocuItems());
                GUIDocuItem loaded=gui.getDocuItems().stream().filter(doc->doc.getType()==GUIDocuItem.TEXT).findFirst().orElseThrow();
                if(!new Rectangle(loaded.getX(),loaded.getY(),loaded.getWidth(),loaded.getHeight()).equals(original))throw new AssertionError("Saved coordinates changed");
                for(Window window:Window.getWindows())window.dispose();
            }catch(Exception e){throw new RuntimeException(e);}
        });
        System.out.println("PASS: history and save preserve editing handles while .fls stores normal documentation bounds");System.exit(0);
    }
}
