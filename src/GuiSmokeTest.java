package test;

import core.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.*;
public class GuiSmokeTest {
 static JButton find(Container c,String label){for(Component x:c.getComponents()){if(x instanceof JButton b && b.getText().equals(label))return b; if(x instanceof Container d){JButton b=find(d,label); if(b!=null)return b;}}return null;}
 static Object field(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
 static void check(boolean yes,String msg){if(!yes)throw new AssertionError(msg);System.out.println("PASS GUI "+msg);}
 public static void main(String[] args)throws Exception{
 SwingUtilities.invokeAndWait(()->{GameFrame frame=new GameFrame();try{
 GamePanel panel=(GamePanel)frame.getContentPane().getComponent(0);((Timer)field(panel,"timer")).stop();GameManager m=(GameManager)field(panel,"gameManager");
 find(panel,"Play").doClick();check(m.getState()==GameState.PLAYING,"Play button");
 panel.dispatchEvent(new MouseEvent(panel,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,390,110,1,false,MouseEvent.BUTTON1));
 JPopupMenu menu=(JPopupMenu)field(panel,"towerMenu");check(menu!=null && menu.isVisible(),"build popup visible");((JMenuItem)menu.getComponent(0)).doClick();check(m.getPlayer().getGold()==195,"build through menu");
 panel.dispatchEvent(new MouseEvent(panel,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,780,91,1,false,MouseEvent.BUTTON1));check(m.getCurrentWave()==1 && m.isWaveRunning(),"Start Wave click");
 panel.getActionMap().get("pause").actionPerformed(new ActionEvent(panel,0,"pause"));check(m.getState()==GameState.PAUSED,"pause action");find(panel,"Resume").doClick();check(m.getState()==GameState.PLAYING,"Resume button");
 panel.getActionMap().get("restart").actionPerformed(new ActionEvent(panel,0,"restart"));check(m.getCurrentWave()==0 && m.getPlayer().getGold()==265,"restart action");
 }catch(Exception e){throw new RuntimeException(e);}finally{frame.dispose();}});System.out.println("GUI SMOKE PASSED");System.exit(0);}
}
