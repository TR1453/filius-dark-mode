import filius.Main;
import filius.gui.GUIContainer;
import java.awt.Window;
import javax.swing.SwingUtilities;

/** Also runs against the unmodified Filius 2.14 JAR to check the file format. */
public class SaveCompatibilityTest {
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(args);
        SwingUtilities.invokeAndWait(()->{
            GUIContainer gui=GUIContainer.getGUIContainer();
            gui.updateViewport();
            if(gui.getKnotenItems().size()!=6||gui.getCableItems().size()!=1||gui.getDocuItems().size()!=2)
                throw new AssertionError("Saved network did not roundtrip into original Filius");
            for(var item:gui.getKnotenItems())if(item.getImageLabel().getIcon()==null)throw new AssertionError("Device icon missing after reload");
            if(gui.getCableItems().get(0).getKabelpanel().getZiel1()==null||gui.getCableItems().get(0).getKabelpanel().getZiel2()==null)
                throw new AssertionError("Cable endpoints missing");
            for(Window window:Window.getWindows())window.dispose();
            System.out.println("PASS: saved devices, cable, documentation and icons load in original Filius 2.14.0");
        });
        System.exit(0);
    }
}
