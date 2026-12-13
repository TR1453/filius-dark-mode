import filius.Main;
import filius.gui.GUIContainer;
import java.awt.Window;
import javax.swing.SwingUtilities;

/** Also runs against the unmodified Filius 2.14 JAR to check the file format. */
public class SaveCompatibilityTest {
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        int nodes=args.length>1?Integer.parseInt(args[1]):6;
        int cables=args.length>2?Integer.parseInt(args[2]):1;
        int docs=args.length>3?Integer.parseInt(args[3]):2;
        Main.main(new String[]{args[0]});
        SwingUtilities.invokeAndWait(()->{
            GUIContainer gui=GUIContainer.getGUIContainer();
            gui.updateViewport();
            if(gui.getKnotenItems().size()!=nodes||gui.getCableItems().size()!=cables||gui.getDocuItems().size()!=docs)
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
