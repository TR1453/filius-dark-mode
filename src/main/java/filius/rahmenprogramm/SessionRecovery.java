package filius.rahmenprogramm;

import filius.gui.GUIContainer;
import javax.swing.Timer;
import org.slf4j.LoggerFactory;

/** Each process keeps its own recovery file; other windows never overwrite it. */
public final class SessionRecovery {
    private static Timer timer;
    private SessionRecovery() { }

    public static void start() {
        if (timer != null) return;
        timer = new Timer(30000, event -> checkpoint());
        timer.setCoalesce(true);
        timer.start();
    }

    public static boolean checkpoint() {
        SzenarioVerwaltung scenario = SzenarioVerwaltung.getInstance();
        if (!scenario.istGeaendert()) return true;
        GUIContainer gui = GUIContainer.getGUIContainer();
        boolean saved = scenario.speichern(Information.getInformation().getRecoveryPfad(),
                gui.getKnotenItems(), gui.getCableItems(), gui.getDocuItems());
        if (!saved) LoggerFactory.getLogger(SessionRecovery.class).error("Recovery failed: " + scenario.getLastSaveError());
        return saved;
    }
}
