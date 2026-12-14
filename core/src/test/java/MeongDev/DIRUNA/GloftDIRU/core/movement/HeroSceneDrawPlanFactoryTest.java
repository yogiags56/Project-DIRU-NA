package MeongDev.DIRUNA.GloftDIRU.core.movement;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleDataReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpritePaletteReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.stage.StageGrid;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class HeroSceneDrawPlanFactoryTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static void u32(ByteArrayOutputStream o,long v){u16(o,(int)v);u16(o,(int)(v>>>16));}

    private static DemoSpriteResource resource(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0); // source header
        u16(o,1);u8(o,8);u8(o,1); // one 8x1 module
        u16(o,1);u8(o,0);u8(o,0);u8(o,0);u8(o,0); // one frame-module record
        u16(o,1);u8(o,1);u8(o,0);u16(o,0); // one frame, one module
        u8(o,0);u8(o,0);u8(o,8);u8(o,1); // frame bounds
        u16(o,1);u8(o,0);u8(o,2);u8(o,0);u8(o,0);u8(o,0); // one animation-frame record
        u16(o,1);u8(o,1);u8(o,0);u16(o,0); // one animation
        u16(o,DemoSpritePaletteReader.PIXEL_FORMAT_8888);u8(o,1);u8(o,255);
        for(int i=0;i<255;i++)u32(o,0xff000000L|i);
        u16(o,DemoSpriteModuleDataReader.ENCODE_FORMAT_I256);u16(o,8);
        for(int i=0;i<8;i++)u8(o,i);
        return DemoSpriteResource.decode(o.toByteArray(),0);
    }

    private static GameplayRenderSnapshot gameplay(int tileX,int tileY,int direction,int progress){
        return new GameplayRenderSnapshot(new StageGrid(8,8,new int[64],new int[64],new int[64]),
                new PlayerMotionState(tileX,tileY,0,direction,progress),12);
    }

    @Test public void stationaryHeroUsesConfiguredGridOriginAndScale(){
        DemoSpriteResource resource=resource();
        HeroAnimationSession session=new HeroAnimationSession(resource.metadata(),0);
        DemoSpriteAnimatorDrawPlan plan=HeroSceneDrawPlanFactory.resolve(
                gameplay(2,3,0,0),session.snapshot(),resource,5,7,16,20,-1,-1,
                new int[0],new int[0],0);
        assertEquals(37,plan.x());
        assertEquals(67,plan.y());
    }

    @Test public void rightMovementUsesOneThirdTileAtProgressTwelve(){
        DemoSpriteResource resource=resource();
        HeroAnimationSession session=new HeroAnimationSession(resource.metadata(),0);
        DemoSpriteAnimatorDrawPlan plan=HeroSceneDrawPlanFactory.resolve(
                gameplay(2,3,2,12),session.snapshot(),resource,5,7,16,20,-1,-1,
                new int[0],new int[0],0);
        assertEquals(42,plan.x());
        assertEquals(67,plan.y());
    }

    @Test public void upMovementUsesTwoThirdsTileAtProgressSix(){
        DemoSpriteResource resource=resource();
        HeroAnimationSession session=new HeroAnimationSession(resource.metadata(),0);
        DemoSpriteAnimatorDrawPlan plan=HeroSceneDrawPlanFactory.resolve(
                gameplay(2,3,1,6),session.snapshot(),resource,5,7,16,20,-1,-1,
                new int[0],new int[0],0);
        assertEquals(37,plan.x());
        assertEquals(54,plan.y());
    }

    @Test public void hierarchyCoordinatesAreAddedByAnimatorResolver(){
        DemoSpriteResource resource=resource();
        HeroAnimationSession session=new HeroAnimationSession(resource.metadata(),0);
        DemoSpriteAnimatorDrawPlan plan=HeroSceneDrawPlanFactory.resolve(
                gameplay(1,1,0,0),session.snapshot(),resource,0,0,16,16,-1,-1,
                new int[]{100,-5},new int[]{200,7},0);
        assertEquals(111,plan.x());
        assertEquals(223,plan.y());
    }

    @Test public void rejectsInvalidTileScaleAndMissingSnapshots(){
        DemoSpriteResource resource=resource();
        HeroAnimationSession session=new HeroAnimationSession(resource.metadata(),0);
        try { HeroSceneDrawPlanFactory.resolve(gameplay(1,1,0,0),session.snapshot(),resource,
                0,0,0,16,-1,-1,new int[0],new int[0],0); fail("positive scale required"); }
        catch(IllegalArgumentException expected){}
        try { HeroSceneDrawPlanFactory.resolve(null,session.snapshot(),resource,
                0,0,16,16,-1,-1,new int[0],new int[0],0); fail("gameplay required"); }
        catch(IllegalArgumentException expected){}
    }
}
