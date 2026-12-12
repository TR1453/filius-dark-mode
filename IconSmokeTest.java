import filius.Main;
import filius.gui.JMainFrame;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

public class IconSmokeTest {
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});
        SwingUtilities.invokeAndWait(()-> {
            java.util.List<Image> icons=JMainFrame.getJMainFrame().getIconImages();
            if(icons.size()!=8)throw new AssertionError("Expected eight native window icon sizes");
            for(Image icon:icons) {
                int size=icon.getWidth(null);
                if(size<=0||icon.getHeight(null)!=size)throw new AssertionError("Window icon failed to load");
                BufferedImage image=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics=image.createGraphics();graphics.drawImage(icon,0,0,null);graphics.dispose();
                int visible=0,red=0;
                for(int y=0;y<size;y++)for(int x=0;x<size;x++) {
                    Color pixel=new Color(image.getRGB(x,y),true);
                    if(pixel.getAlpha()>32) {
                        visible++;
                        if(pixel.getRed()>90&&pixel.getRed()>pixel.getGreen()+40&&pixel.getRed()>pixel.getBlue()+40)red++;
                    }
                }
                if(visible==0||red!=0)throw new AssertionError("Icon is empty or still contains red cable pixels");
                if((image.getRGB(0,0)>>>24)!=0)throw new AssertionError("Icon lost its transparent background");
            }
            for(Window window:Window.getWindows())window.dispose();
            System.out.println("PASS: black cable logo loaded in eight window sizes, transparent background preserved, no red cable pixels");
        });
        System.exit(0);
    }
}
