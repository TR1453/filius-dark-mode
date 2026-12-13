import filius.gui.ZoomView;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class WorkspaceNavigationTest {
    static int modelClicks;
    static void check(boolean value,String label) { if(!value)throw new AssertionError(label); }
    static MouseEvent mouse(Component c,int id,int mods,int x,int y,int sx,int sy,int button) {
        return new MouseEvent(c,id,System.currentTimeMillis(),mods,x,y,sx,sy,1,false,button);
    }
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace();System.exit(1);});
        SwingUtilities.invokeAndWait(()->{
            JPanel content=new JPanel(null);content.setPreferredSize(new Dimension(6000,4000));
            JLabel node=new JLabel("device");node.setBounds(400,300,90,60);content.add(node);
            node.addMouseListener(new MouseAdapter(){public void mousePressed(MouseEvent e){modelClicks++;}});
            ZoomView view=new ZoomView(content);JScrollPane pane=new JScrollPane(view);
            JFrame frame=new JFrame();frame.setContentPane(pane);frame.setSize(520,360);frame.setVisible(true);
            for(double scale:new double[]{.5,1,1.25,2,3}){
                view.setZoom(scale);pane.doLayout();view.doLayout();
                JViewport vp=pane.getViewport();vp.setViewPosition(new Point(300,200));
                Point anchor=SwingUtilities.convertPoint(pane,140,110,vp);Point old=vp.getViewPosition();
                double lx=(old.x+anchor.x)/scale,ly=(old.y+anchor.y)/scale;
                MouseWheelEvent wheel=new MouseWheelEvent(pane,MouseEvent.MOUSE_WHEEL,0,InputEvent.CTRL_DOWN_MASK,140,110,0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,3,-1);
                pane.dispatchEvent(wheel);
                check(wheel.isConsumed(),"Ctrl-wheel consumed");
                check(Math.abs(view.getZoom()-Math.min(3,scale+.25))<.001,"Wheel changes zoom at "+scale);
                check(Math.abs((vp.getViewPosition().x+anchor.x)/view.getZoom()-lx)<2,"Horizontal pointer anchor");
                check(Math.abs((vp.getViewPosition().y+anchor.y)/view.getZoom()-ly)<2,"Vertical pointer anchor");
                old=vp.getViewPosition();
                pane.dispatchEvent(new MouseWheelEvent(pane,MouseEvent.MOUSE_WHEEL,0,0,140,110,0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,3,1));
                check(vp.getViewPosition().y>old.y,"Ordinary wheel still scrolls");
                view.setZoom(scale);vp.setViewPosition(new Point(300,200));old=vp.getViewPosition();
                Point nodePosition=node.getLocation();view.setPanning(true);Component input=view.getComponent(0);
                int x=(int)(410*scale),y=(int)(310*scale);
                input.dispatchEvent(mouse(input,MouseEvent.MOUSE_PRESSED,InputEvent.BUTTON1_DOWN_MASK,x,y,1000,1000,MouseEvent.BUTTON1));
                input.dispatchEvent(mouse(input,MouseEvent.MOUSE_DRAGGED,InputEvent.BUTTON1_DOWN_MASK,x-40,y-20,960,980,MouseEvent.NOBUTTON));
                input.dispatchEvent(mouse(input,MouseEvent.MOUSE_RELEASED,0,x-40,y-20,960,980,MouseEvent.BUTTON1));
                input.dispatchEvent(mouse(input,MouseEvent.MOUSE_CLICKED,0,x-40,y-20,960,980,MouseEvent.BUTTON1));
                check(vp.getViewPosition().equals(new Point(old.x+40,old.y+20)),"Pan uses screen pixels at "+scale);
                check(node.getLocation().equals(nodePosition)&&modelClicks==0,"Panning does not move or click model");
                view.setPanning(false);
            }
            view.setZoom(1);check(!view.getComponent(0).isVisible(),"Native input restored at 100 percent");
            JScrollPane other=new JScrollPane();
            for(int cycle=0;cycle<6;cycle++) {
                JScrollPane active=cycle%2==0?other:pane, inactive=cycle%2==0?pane:other;
                active.setViewportView(view);frame.setContentPane(active);frame.validate();
                inactive.updateUI();active.updateUI();view.setZoom(1.25);
                active.getViewport().setViewPosition(new Point(200,100));
                active.dispatchEvent(new MouseWheelEvent(active,MouseEvent.MOUSE_WHEEL,0,InputEvent.CTRL_DOWN_MASK,140,110,0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,3,-1));
                check(Math.abs(view.getZoom()-1.5)<.001,"One zoom step after workspace reparent/UI update");
                int before=active.getViewport().getViewPosition().y;
                active.dispatchEvent(new MouseWheelEvent(active,MouseEvent.MOUSE_WHEEL,0,0,140,110,0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,3,1));
                check(active.getViewport().getViewPosition().y>before,"Normal wheel survives mode changes");
            }
            frame.dispose();
            System.out.println("PASS: pointer-anchored Ctrl-wheel, normal scrolling and model-safe panning at 50/100/125/200/300 percent");
        });System.exit(0);
    }
}
