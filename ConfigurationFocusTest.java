import filius.Main;
import filius.gui.*;
import filius.gui.netzwerksicht.*;
import filius.hardware.knoten.*;
import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.*;
import java.nio.file.*;
import javax.swing.*;

/** Focus must survive automatic history capture and character-by-character editing. */
public class ConfigurationFocusTest {
    static int checks;
    static JTextField input;
    static Knoten node;
    static GUIContainer gui;
    static void turn(Runnable action)throws Exception{SwingUtilities.invokeAndWait(action);}
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
    static Object field(Object target,String name){try{Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);}catch(Exception e){throw new RuntimeException(e);}}
    static void focus()throws Exception{
        for(int i=0;i<40;i++) {
            turn(()->input.requestFocusInWindow());Thread.sleep(25);
            boolean[] focused={false};turn(()->focused[0]=KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()==input);
            if(focused[0]){Thread.sleep(30);turn(()->focused[0]=KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()==input);if(focused[0])return;}
        }
        throw new AssertionError("Configuration field cannot retain keyboard focus: "+node.getClass().getSimpleName());
    }
    static void type(String value)throws Exception{
        focus();turn(()->input.selectAll());StringBuilder expected=new StringBuilder();
        for(char character:value.toCharArray()){
            expected.append(character);String partial=expected.toString();
            turn(()->{
                check(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()==input,"Input retains focus");
                KeyboardFocusManager manager=KeyboardFocusManager.getCurrentKeyboardFocusManager();
                manager.dispatchEvent(new KeyEvent(input,KeyEvent.KEY_TYPED,System.currentTimeMillis(),0,KeyEvent.VK_UNDEFINED,character));
                manager.dispatchEvent(new KeyEvent(input,KeyEvent.KEY_RELEASED,System.currentTimeMillis(),0,KeyEvent.getExtendedKeyCodeForChar(character),character));
            });
            turn(()->{
                // Reading project data and history must not move focus or clear a selection.
                gui.getDocuItems();EditorHistory.getInstance().capture();
            });
            turn(()->{check(input.getText().equals(partial),"Typed characters retained: "+partial);check(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()==input,"History keeps input focus");});
        }
        turn(()->input.postActionEvent());
    }
    public static void main(String[] args)throws Exception{
        Thread.setDefaultUncaughtExceptionHandler((t,e)->{e.printStackTrace();System.exit(1);});
        Main.main(new String[]{Path.of("src/test/resources/empty.fls").toAbsolutePath().toString()});Thread.sleep(300);
        for(double scale:new double[]{.5,1,1.25,2,3}){
            for(String kind:new String[]{"router","gateway","host","switch","modem"}){
                turn(()->{
                    gui=GUIContainer.getGUIContainer();gui.clearAllItems();
                    node=switch(kind){case "router"->new Vermittlungsrechner();case "gateway"->new Gateway();case "host"->new Notebook();case "switch"->new Switch();default->new Modem();};
                    if(node instanceof Host host)host.setUseIPAsName(false);
                    GUIKnotenItem item=new GUIKnotenItem();item.setKnoten(node);item.setImageLabel(new JSidebarButton());item.getImageLabel().setLocation(200,150);gui.getKnotenItems().add(item);
                    gui.updateViewport();gui.setProperty(node);((ZoomView)gui.getScrollPane().getViewport().getView()).setZoom(scale);JMainFrame.getJMainFrame().validate();
                    input=(JTextField)field(gui.getProperty(),"name");check(input.isEnabled()&&input.isEditable(),"Name editable");
                });
                String name="Test-"+kind;type(name);turn(()->check(node.getName().equals(name),"Name committed"));
                if(kind.equals("router")){
                    turn(()->{((JTabbedPane)field(gui.getProperty(),"tpNetzwerkKarten")).setSelectedIndex(1);input=((JTextField[])field(gui.getProperty(),"ipAdressen"))[0];});
                    type("192.168.10.1");turn(()->check(((InternetKnoten)node).getNetzwerkInterfaces().get(0).getIp().equals("192.168.10.1"),"Router IP committed"));
                    turn(()->input=((JTextField[])field(gui.getProperty(),"netzmasken"))[0]);type("255.255.255.0");
                    turn(()->check(((InternetKnoten)node).getNetzwerkInterfaces().get(0).getSubnetzMaske().equals("255.255.255.0"),"Router mask committed"));
                }
            }
        }
        turn(()->{for(Window window:Window.getWindows())window.dispose();});
        System.out.println("PASS: "+checks+" focus/typing checks for router, gateway, host, switch and modem at 50-300 percent");System.exit(0);
    }
}
