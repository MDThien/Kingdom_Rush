package test;

import core.*;
import enemy.*;
import manager.*;
import map.BuildSpot;
import model.Player;
import projectile.*;
import tower.*;
import image.ImageLoader;
import java.awt.Point;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.swing.SwingUtilities;

/** Self-contained regression tests; no JUnit dependency. */
public class GameTests {
    private static int checks;
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        checks++;
        System.out.println("PASS " + name);
    }
    private static List<Point2D.Float> path(float end) {
        return List.of(new Point2D.Float(0,0), new Point2D.Float(end,0));
    }
    private static BuildSpot spot(GameManager m, int x, int y) {
        return m.getGameMap().findBuildSpot(x,y);
    }
    public static void main(String[] args) throws Exception {
        Enemy a = new Goblin(path(1000)), b = new Goblin(path(1000));
        for (int i=0;i<30;i++) a.update(1.0/30);
        for (int i=0;i<120;i++) b.update(1.0/120);
        check(Math.abs(a.getX()-108)<1e-6 && Math.abs(a.getX()-b.getX())<1e-6,"delta-time movement at 30/120 Hz");
        Enemy corner = new Goblin(List.of(new Point2D.Float(0,0),new Point2D.Float(10,0),new Point2D.Float(10,200)));
        corner.update(1);
        check(Math.abs(corner.getX()-10)<1e-6 && Math.abs(corner.getY()-98)<1e-6,"movement crosses waypoint without losing distance");
        Orc orc = new Orc(path(1000));
        orc.takeDamage(20);
        check(orc.getHp()==86,"physical armor");
        orc.takeDamage(20,DamageType.MAGIC);
        check(orc.getHp()==66,"magic bypasses physical armor");
        Enemy target = new Goblin(path(1000));
        Arrow arrow = new Arrow(48,0,target,20);
        check(!arrow.update(.05) && arrow.update(.05) && target.getHp()==30,"projectile delta-time hit");
        arrow.update(.1);
        check(target.getHp()==30,"projectile cannot apply twice");
        Enemy nearby = new Goblin(path(1000)), far = new Goblin(path(1000));
        far.update(1);
        Enemy also = new Goblin(path(1000));
        CannonBall ball = new CannonBall(0,0,nearby,30,List.of(nearby,also,far));
        check(ball.update(.016) && nearby.getHp()==20 && also.getHp()==20 && far.getHp()==50,"area effect only within radius");
        EnemyManager em = new EnemyManager();
        em.reset(new Point[]{new Point(0,0),new Point(10,0)});
        Player p = new Player();
        Enemy dead = em.spawn("GOBLIN"); dead.takeDamage(999);
        em.settle(p); em.settle(p);
        check(p.getGold()==275 && em.isEmpty(),"reward once");
        Enemy exited = em.spawn("OGRE"); em.update(1); em.settle(p); em.settle(p);
        check(p.getLives()==18 && !exited.isAlive() && p.getGold()==275,"exit costs lives once, no reward");
        GameManager m = new GameManager(); BuildSpot s = spot(m,390,110), s2 = spot(m,340,165);
        check(m.getState()==GameState.MENU && !m.buildTower(TowerType.ARCHER,s),"menu rejects build");
        m.startGame();
        check(m.buildTower(TowerType.ARCHER,s) && m.getPlayer().getGold()==195,"build uses enum price");
        check(!m.buildTower(TowerType.MAGE,s) && m.getPlayer().getGold()==195,"duplicate rejected");
        check(m.upgradeTower(s) && m.getTower(s).getLevel()==2 && m.getPlayer().getGold()==142,"upgrade cost and level");
        check(m.upgradeTower(s) && m.getTower(s).getLevel()==3 && m.getPlayer().getGold()==72,"second upgrade");
        check(!m.upgradeTower(s) && !m.buildTower(TowerType.ARTILLERY,s2),"max level and insufficient funds");
        check(m.sellTower(s) && m.getPlayer().getGold()==207 && m.getTower(s)==null,"sell returns 70% invested, frees spot");
        check(m.buildTower(TowerType.MAGE,s) && m.getPlayer().getGold()==107,"rebuild freed spot");
        check(m.startNextWave() && !m.startNextWave() && m.getCurrentWave()==1,"start wave and prevent overlapping wave");
        m.pauseGame(); m.update(1000);
        check(m.getState()==GameState.PAUSED && m.getPlayer().getLives()==20 && !m.startNextWave(),"pause freezes game and blocks wave");
        m.resumeGame(); m.restartGame();
        check(m.getCurrentWave()==0 && !m.isWaveRunning() && m.getTower(s)==null && m.getPlayer().getGold()==265,"restart clears all systems");
        m.getPlayer().loseLife(20); m.update(.016);
        check(m.getState()==GameState.LOSE,"defeat");
        m.returnToMenu();
        check(m.getState()==GameState.MENU && m.getPlayer().getLives()==20,"return to menu resets player");
        check(ImageLoader.loadImage("png/tower/archer_tower.png")!=null && ImageLoader.loadImage("png/tower/mage_tower.png")!=null && ImageLoader.loadImage("png/tower/artillery_tower.png")!=null,"all three provided tower images load");
        check(ImageLoader.loadImage("png/nonexistent.png")==null,"missing image fallback");
        // Full seven-wave simulation using legal purchases and earned gold only.
        GameManager campaign = new GameManager(); campaign.startGame();
        int[][] coords={{390,110},{340,165},{330,325},{145,350},{350,520},{500,335},{620,525},{790,435}};
        TowerType[] plan={TowerType.ARTILLERY,TowerType.MAGE,TowerType.ARTILLERY,TowerType.ARCHER,TowerType.MAGE,TowerType.ARTILLERY,TowerType.MAGE,TowerType.ARCHER};
        // First two purchases: 225 gold. Between waves, use earnings for further towers/upgrades.
        for(int wave=1;wave<=7 && campaign.getState()==GameState.PLAYING;wave++) {
            for(int i=0;i<coords.length;i++) {
                BuildSpot bs=spot(campaign,coords[i][0],coords[i][1]);
                if(campaign.getTower(bs)==null) campaign.buildTower(plan[i],bs);
            }
            for(int i=0;i<coords.length;i++) {
                BuildSpot bs=spot(campaign,coords[i][0],coords[i][1]);
                if(campaign.getTower(bs)!=null) campaign.upgradeTower(bs);
            }
            check(campaign.startNextWave(),"campaign wave "+wave+" start");
            for(int i=0;i<20000 && campaign.isWaveRunning() && campaign.getState()==GameState.PLAYING;i++) campaign.update(.016);
            System.out.println("Wave "+wave+": gold="+campaign.getPlayer().getGold()+", lives="+campaign.getPlayer().getLives());
            check(!campaign.isWaveRunning() && campaign.getPlayer().getLives()>0,"campaign wave "+wave+" complete");
        }
        check(campaign.getState()==GameState.WIN,"victory after seven waves without extra gold");
        SwingUtilities.invokeAndWait(()->{
            GamePanel panel=new GamePanel(); panel.setSize(900,600); panel.doLayout();
            BufferedImage img=new BufferedImage(900,600,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=img.createGraphics(); panel.paint(g); g.dispose();
            check(true,"Swing panel renders headlessly");
        });
        System.out.println("ALL "+checks+" CHECKS PASSED");
    }
}
