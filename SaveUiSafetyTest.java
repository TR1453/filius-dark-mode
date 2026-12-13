import filius.Main;
import filius.gui.*;
import filius.rahmenprogramm.*;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.nio.file.*;
import javax.swing.*;

/** Exercises the actual close listener with cancellation and per-session recovery. */
public class SaveUiSafetyTest {
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        if(args.length>0 && args[0].equals("timer")) {
            SwingUtilities.invokeAndWait(()->SzenarioVerwaltung.getInstance().setzeGeaendert());
            Path recovery=Path.of(Information.getInformation().getRecoveryPfad());
            long deadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(40);
            while(!Files.exists(recovery)&&System.nanoTime()<deadline)Thread.sleep(100);
            if(!Files.exists(recovery))throw new AssertionError("Automatic recovery timer did not write a snapshot");
            SwingUtilities.invokeAndWait(()->{for(Window window:Window.getWindows())window.dispose();});
            System.out.println("PASS: real 30-second recovery timer saved unsaved project");
            System.exit(0);
        }
        SwingUtilities.invokeAndWait(() -> {
            try {
                SzenarioVerwaltung scenario=SzenarioVerwaltung.getInstance();
                scenario.setzeGeaendert();
                JMainFrame frame=JMainFrame.getJMainFrame();
                Timer dismiss=new Timer(50, event -> {
                    for(Window window:Window.getWindows()) if(window instanceof JDialog && window.isShowing()) {
                        for(Component child:((JDialog)window).getContentPane().getComponents())
                            if(child instanceof JOptionPane) ((JOptionPane)child).setValue(JOptionPane.CANCEL_OPTION);
                    }
                });
                dismiss.start();
                try { frame.dispatchEvent(new WindowEvent(frame,WindowEvent.WINDOW_CLOSING)); }
                finally { dismiss.stop(); }
                if(!frame.isVisible() || !scenario.istGeaendert())throw new AssertionError("Cancelled close lost window or dirty state");
                if(!Files.exists(Path.of(Information.getInformation().getRecoveryPfad())))throw new AssertionError("Recovery file missing");
                if(!SessionRecovery.checkpoint())throw new AssertionError("Recovery retry failed");
                if(!Files.exists(Path.of(Information.getInformation().getRecoveryPfad()+".bak")))throw new AssertionError("Previous recovery missing");
                for(Window window:Window.getWindows())window.dispose();
                System.out.println("PASS: close cancellation preserves visible dirty project; unique recovery and backup written");
            } catch(Exception exception) {throw new RuntimeException(exception);}
        });
        System.exit(0);
    }
}
