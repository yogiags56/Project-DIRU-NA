package MeongDev.DIRUNA.GloftDIRU.core.movement;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimationTimeline;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteMetadataReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.stage.StageGrid;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class HeroSceneDrawPlanFactoryTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,0);u16(o,0);u16(o,36);
        for(int i=0;i<36;i++){u8(o,0);u8(o,0);u16(o,0);}
        for(int i=0;i<36;i++){u8(o,0);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,36);
        for(int i=0;i<36;i++){u8(o,i);u8(o,2);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,36);
        for(int i=0;i<36;i++){u8(o,1);u8(o,i);u16(o,i);}
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }
    private static DemoSpriteResource resource(){
        // Metadata-only frame fixture: every animation frame references a valid empty frame.
        return DemoSpriteResource.decode(payload(),0);
    }
    private static byte[] payload(){
        // The animation metadata fixture is intentionally tested separately from palette/module decoding.
        // Build a valid minimal sprite payload by reusing the metadata bytes and an empty palette/module tail.
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        byte[] metadataBytes=metadataBytes();
        o.write(metadataBytes,0,metadataBytes.length);
        return o.toByteArray();
    }
    private static byte[] metadataBytes(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,0);u16(o,0);u16(o,36);
        for(int i=0;i<36;i++){u8(o,0);u8(o,0);u16(o,0);}
        for(int i=0;i<36;i++){u8(o,0);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,36);
        for(int i=0;i<36;i++){u8(o,i);u8(o,2);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,36);
        for(int i=0;i<36;i++){u8(o,1);u8(o,i);u16(o,i);}
        return o.toByteArray();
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
