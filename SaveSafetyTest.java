import filius.gui.netzwerksicht.GUIDocuItem;
import filius.rahmenprogramm.Information;
import filius.rahmenprogramm.SzenarioVerwaltung;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/** Tests failure preservation using a real XMLEncoder constructor failure. */
public class SaveSafetyTest {
    public static class BrokenItem extends GUIDocuItem {
        static boolean fail;
        public BrokenItem() {
            if (fail) throw new IllegalStateException("Synthetic encoder failure");
        }
    }
    public static void main(String[] args) throws Exception {
        Information.getInformation();
        Path root=Path.of(System.getProperty("user.home"));
        SzenarioVerwaltung manager=SzenarioVerwaltung.getInstance();
        if(args.length>0 && args[0].equals("session")) {
            String id=args[1];
            Path marker=Path.of(Information.getInformation().getTempPfad(),"marker-"+id);
            Path app=Path.of(Information.getInformation().getAnwendungenPfad(),"app-"+id);
            Files.writeString(marker,id);Files.writeString(app,id);
            Files.writeString(root.resolve("ready-"+id),"ready");
            long deadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(20);
            while(!Files.exists(root.resolve("check")) && System.nanoTime()<deadline) Thread.sleep(25);
            if(!Files.exists(root.resolve("check")))throw new AssertionError("Coordinator timed out");
            if(!Files.readString(marker).equals(id)||!Files.readString(app).equals(id))throw new AssertionError("Other session destroyed working files");
            if(!manager.speichern(root.resolve(id+".fls").toString(),new LinkedList<>(),new LinkedList<>(),new LinkedList<>()))throw new AssertionError("Concurrent save failed");
            System.out.println("PASS: isolated session "+id);System.exit(0);
        }
        Path target=root.resolve("Original mit Leerzeichen ä.fls");
        if(!manager.speichern(target.toString(),new LinkedList<>(),new LinkedList<>(),new LinkedList<>()))throw new AssertionError("Initial save failed");
        byte[] before=Files.readAllBytes(target);
        List<GUIDocuItem> broken=new LinkedList<>();broken.add(new BrokenItem());BrokenItem.fail=true;
        boolean reported=manager.speichern(target.toString(),new LinkedList<>(),new LinkedList<>(),broken);
        if(reported)throw new AssertionError("Encoder failure incorrectly reported as success");
        if(!Arrays.equals(before,Files.readAllBytes(target)))throw new AssertionError("Original overwritten after failed serialization");
        BrokenItem.fail=false;
        Path locked=root.resolve("locked.fls");Files.write(locked,before);
        try(var lock=java.nio.channels.FileChannel.open(locked,StandardOpenOption.READ).lock(0,Long.MAX_VALUE,true)) {
            if(manager.speichern(locked.toString(),new LinkedList<>(),new LinkedList<>(),new LinkedList<>()))throw new AssertionError("Locked target reported success");
            if(!Arrays.equals(before,Files.readAllBytes(locked)))throw new AssertionError("Locked original changed");
        }
        Path parent=root.resolve("not-a-directory");Files.writeString(parent,"sentinel");
        if(manager.speichern(parent.resolve("test.fls").toString(),new LinkedList<>(),new LinkedList<>(),new LinkedList<>()))throw new AssertionError("Invalid target reported success");
        if(!Files.readString(parent).equals("sentinel"))throw new AssertionError("Unrelated file changed");
        if(!manager.speichern(target.toString(),new LinkedList<>(),new LinkedList<>(),new LinkedList<>()))throw new AssertionError("Retry failed");
        try(ZipFile zip=new ZipFile(target.toFile())) {if(zip.getEntry("projekt/konfiguration.xml")==null)throw new AssertionError("Invalid ZIP structure");}
        if(!Files.exists(Path.of(target+".bak")))throw new AssertionError("Previous version backup missing");
        manager.setCurrentFile(target.toString(),true);
        byte[] external="changed by another instance".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(target,external);
        if(manager.speichern(target.toString(),new LinkedList<>(),new LinkedList<>(),new LinkedList<>()))throw new AssertionError("External change overwritten");
        if(!manager.istGeaendert()||!Arrays.equals(external,Files.readAllBytes(target)))throw new AssertionError("Conflict lost dirty state or disk state");
        Path copy=root.resolve("Conflict saved as copy.fls");
        if(!manager.speichern(copy.toString(),new LinkedList<>(),new LinkedList<>(),new LinkedList<>()))throw new AssertionError("Save-as after conflict failed");
        System.out.println("PASS: encoding/locked target/invalid destination preserve original; retry, ZIP, backup and external-change conflict verified");
        System.exit(0);
    }
}
