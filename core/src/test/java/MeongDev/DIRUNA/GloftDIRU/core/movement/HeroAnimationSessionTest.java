package MeongDev.DIRUNA.GloftDIRU.core.movement;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimationTimeline;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteMetadataReader;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class HeroAnimationSessionTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){ return metadata(2); }
    private static DemoSpriteMetadataReader metadata(int frameDuration){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,0);u16(o,0);u16(o,36);
        for(int i=0;i<36;i++){u8(o,0);u8(o,0);u16(o,0);}
        for(int i=0;i<36;i++){u8(o,0);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,36);
        for(int i=0;i<36;i++){u8(o,i);u8(o,frameDuration);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,36);
        for(int i=0;i<36;i++){u8(o,1);u8(o,i);u16(o,i);}
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void fullSnapshotRestorePreservesActiveAuxiliaryTimelineAndHeroClock(){
        HeroAnimationSession original=new HeroAnimationSession(metadata(),metadata(3),0,
                new HeroLegacyState(2,0x71,4,0,8,40L));
        original.tick(true);
        original.select(1000,0,false,false);
        original.tick(true);
        original.tick(true);
        HeroAnimationSession.Snapshot saved=original.snapshot();

        HeroAnimationSession restored=new HeroAnimationSession(metadata(),metadata(3),0);
        HeroAnimationSession.Snapshot result=restored.restore(saved);
        assertTrue(result.auxiliaryActive());
        assertFalse(result.auxiliaryCompletionPending());
        assertEquals(saved.animation().frameTime(),result.animation().frameTime());
        assertEquals(saved.auxiliaryAnimation().frameTime(),result.auxiliaryAnimation().frameTime());
        assertEquals(2,result.legacyState().lives());
        assertEquals(0x71,result.legacyState().kInt());
        assertSame(saved.pendingHandoff(),result.pendingHandoff());
        HeroAnimationSession.Snapshot held=restored.tick(false);
        assertEquals(result.auxiliaryAnimation().frameTime(),held.auxiliaryAnimation().frameTime());
    }

    @Test public void fullSnapshotRestorePreservesPendingHandoffAndSoundEffect(){
        HeroAnimationSession original=new HeroAnimationSession(metadata(),metadata(),0,
                new HeroLegacyState(0,0x71,3,0,5,99L));
        original.select(1000,0,false,false);
        original.tick(true); original.tick(true); original.tick(true); original.tick(true);
        original.completeAuxiliaryFromAttachedSourceState();
        HeroAnimationSession.Snapshot saved=original.snapshot();

        HeroAnimationSession restored=new HeroAnimationSession(metadata(),metadata(),0);
        HeroAnimationSession.Snapshot result=restored.restore(saved);
        assertFalse(result.auxiliaryActive());
        assertFalse(result.auxiliaryCompletionPending());
        assertEquals(12,result.selectedAnimation());
        assertEquals(0, result.legacyState().lives());
        assertEquals(2,result.pendingSoundId());
        assertEquals(2,restored.pendingSoundId());
        assertEquals(80,result.legacyState().aWInt());
    }

    @Test public void fullSnapshotRestoreIsAtomicWhenAuxiliaryResourceIsUnavailable(){
        HeroAnimationSession original=new HeroAnimationSession(metadata(),metadata(),0);
        original.select(1000,0,false,false);
        HeroAnimationSession.Snapshot saved=original.snapshot();
        HeroAnimationSession target=new HeroAnimationSession(metadata(),null,1);
        DemoSpriteAnimationTimeline.State before=target.snapshot().animation();
        try {
            target.restore(saved);
            fail("restore must reject missing auxiliary metadata");
        } catch (IllegalStateException expected) { }
        assertSame(before,target.snapshot().animation());
        assertEquals(1,target.snapshot().selectedAnimation());
        assertFalse(target.snapshot().auxiliaryActive());
    }

    @Test public void fullSnapshotRestorePreservesCompletionPendingBoundary(){
        HeroAnimationSession original=new HeroAnimationSession(metadata(),metadata(),0);
        original.select(1000,0,false,false);
        original.tick(true); original.tick(true); original.tick(true); original.tick(true);
        assertTrue(original.snapshot().auxiliaryCompletionPending());
        HeroAnimationSession restored=new HeroAnimationSession(metadata(),metadata(),0);
        HeroAnimationSession.Snapshot result=restored.restore(original.snapshot());
        assertTrue(result.auxiliaryActive());
        assertTrue(result.auxiliaryCompletionPending());
        assertEquals(0x4800,result.flagsToClear());
    }

    @Test public void selectorResultChangesTimelineAndRestartsFrameClock(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.tick();
        assertEquals(1,session.snapshot().animation().frameTime());
        HeroAnimationSession.Snapshot selected=session.select(1,0,false,false);
        assertEquals(1,selected.selectedAnimation());
        assertEquals(1,selected.animation().animationIndex());
        assertEquals(0,selected.animation().frameIndex());
        assertEquals(0,selected.animation().frameTime());
        assertEquals(70,selected.changeTimer());
    }

    @Test public void selectingSameAnimationPreservesTimelineState(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        HeroAnimationSession.Snapshot before=session.tick();
        HeroAnimationSession.Snapshot after=session.select(0,0,false,false);
        assertSame(before.animation(),after.animation());
        assertEquals(0,after.changeTimer());
    }

    @Test public void selectorSentinelRequestsAuxiliaryWithoutChangingHeroTimeline(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        HeroAnimationSession.Snapshot before=session.tick();
        HeroAnimationSession.Snapshot after=session.select(1000,0,false,false);
        assertSame(before.animation(),after.animation());
        assertTrue(after.auxiliaryAnimatorRequested());
        assertEquals(0x4000,after.flagsToSet());
        assertEquals(0,after.selectedAnimation());
        assertEquals(0,after.animation().animationIndex());
    }

    @Test public void auxiliaryAnimatorHasIndependentTimelineAndDoesNotAdvanceHero(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        DemoSpriteAnimationTimeline.State heroBefore=session.snapshot().animation();
        HeroAnimationSession.Snapshot started=session.select(1000,0,false,false);
        assertTrue(started.auxiliaryActive());
        assertEquals(0,started.auxiliaryAnimation().animationIndex());
        assertSame(heroBefore,started.animation());
        HeroAnimationSession.Snapshot ticked=session.tick(true);
        assertEquals(1,ticked.auxiliaryAnimation().frameTime());
        assertSame(heroBefore,ticked.animation());
    }

    @Test public void sentinelRequestFailsClosedWhenOptionalFireResourceIsMissing(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),null,0);
        try {
            session.select(1000,0,false,false);
            fail("missing optional fire resource must not create an animator");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("fire resource is unavailable"));
        }
        assertFalse(session.snapshot().auxiliaryActive());
        assertFalse(session.snapshot().auxiliaryAnimatorRequested());
        assertEquals(0,session.snapshot().flagsToSet());
        assertEquals(0,session.snapshot().animation().animationIndex());
    }

    @Test public void selectionCannotRestartWhileAuxiliaryAnimatorOwnsSlotThree(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        try {
            session.select(1,0,false,false);
            fail("selection is owned by auxiliary lifecycle until handoff");
        } catch (IllegalStateException expected) { }
        assertTrue(session.snapshot().auxiliaryActive());
        assertEquals(0,session.snapshot().animation().animationIndex());
    }

    @Test public void auxiliaryAnimatorUsesItsOwnSpriteMetadata(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(2),metadata(3),0);
        session.select(1000,0,false,false);
        session.tick(true);
        HeroAnimationSession.Snapshot second=session.tick(true);
        assertEquals(0,second.auxiliaryAnimation().frameIndex());
        assertEquals(2,second.auxiliaryAnimation().frameTime());
    }

    @Test public void auxiliaryCompletionRequiresStateMachineHandoff(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        session.tick(true); // frame 0, time 1
        session.tick(true); // frame 1, time 0
        session.tick(true); // frame 1, time 1; last frame is now ended
        HeroAnimationSession.Snapshot ended=session.tick(true);
        assertTrue(ended.auxiliaryCompletionPending());
        assertEquals(0x4800,ended.flagsToClear());
        assertTrue(ended.auxiliaryActive());
        HeroAnimationSession.Snapshot handedOff=session.completeAuxiliary(1);
        assertFalse(handedOff.auxiliaryActive());
        try {
            session.completeAuxiliary(1);
            fail("a completed auxiliary animator cannot be handed off twice");
        } catch (IllegalStateException expected) { }
    }

    @Test public void auxiliaryHandoffRestoresHeroAnimatorWithStateMachineResult(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        session.tick(true);
        session.tick(true);
        session.tick(true);
        session.tick(true);
        HeroAnimationSession.Snapshot handedOff=session.completeAuxiliary(1);
        assertFalse(handedOff.auxiliaryActive());
        assertFalse(handedOff.auxiliaryCompletionPending());
        assertEquals(1,handedOff.selectedAnimation());
        assertEquals(1,handedOff.animation().animationIndex());
        assertEquals(70,handedOff.changeTimer());
        assertEquals(0x4800,handedOff.flagsToClear());
        assertEquals(0,handedOff.flagsToSet());
    }

    @Test public void ineligibleTickDoesNotAdvanceEitherAnimator(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        DemoSpriteAnimationTimeline.State before=session.snapshot().auxiliaryAnimation();
        HeroAnimationSession.Snapshot held=session.tick(false);
        assertSame(before,held.auxiliaryAnimation());
        assertSame(session.snapshot().animation(),held.animation());
    }

    @Test public void auxiliaryHandoffWithLivesAppliesDirectionAndReturnsSourceEffects(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        HeroAnimationSession.Snapshot result=session.completeAuxiliaryFromSource(3,0xA575);
        assertFalse(result.auxiliaryActive());
        assertEquals(4,result.selectedAnimation());
        assertEquals(4,result.animation().animationIndex());
        assertEquals(70,result.changeTimer());
        assertEquals(0x4800,result.flagsToClear());
        assertEquals(4,session.pendingHandoff().nextHeroAnimation());
        assertEquals(0xA505,session.pendingHandoff().kIntAfter());
        assertEquals(0,session.pendingHandoff().lByteAfter());
        assertEquals(-1,session.pendingHandoff().soundId());
        assertEquals(40,session.pendingHandoff().bLongOverride());
    }

    @Test public void auxiliaryHandoffWithNoLivesUsesAnimationTwelveAndDeathEffects(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        HeroAnimationSession.Snapshot result=session.completeAuxiliaryFromSource(0,0xA575);
        assertEquals(12,result.selectedAnimation());
        assertEquals(12,result.animation().animationIndex());
        assertEquals(2,session.pendingHandoff().soundId());
        assertEquals(80,session.pendingHandoff().aWIntOverride());
        assertEquals(-1,session.pendingHandoff().bLongOverride());
        assertEquals(0xA575,session.pendingHandoff().kIntAfter());
    }

    @Test public void zeroDirectionHandoffClearsAuxiliaryWithoutChangingHeroAnimation(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        HeroAnimationSession.Snapshot result=session.completeAuxiliaryFromSource(2,0x70);
        assertFalse(result.auxiliaryActive());
        assertFalse(result.auxiliaryCompletionPending());
        assertEquals(0,result.selectedAnimation());
        assertEquals(0,result.animation().animationIndex());
        assertFalse(session.pendingHandoff().applyHeroAnimation());
        assertEquals(-1,session.pendingHandoff().nextHeroAnimation());
        assertEquals(0,session.pendingHandoff().kIntAfter() & 0x70);
        assertEquals(0,session.pendingHandoff().lByteAfter());
        assertEquals(40,session.pendingHandoff().bLongOverride());
        assertEquals(0,result.changeTimer());
    }

    @Test public void attachedLegacyStateCommitsPositiveLivesHandoffAndEffects(){
        HeroLegacyState initial=new HeroLegacyState(3,0xA575,9,0,5,99L);
        HeroAnimationSession session=new HeroAnimationSession(metadata(),metadata(),0,initial);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        HeroAnimationSession.Snapshot result=session.completeAuxiliaryFromAttachedSourceState();
        HeroLegacyState after=session.legacyState();
        assertFalse(result.auxiliaryActive());
        assertEquals(4,result.selectedAnimation());
        assertEquals(0xA505,after.kInt());
        assertEquals(0,after.lByte());
        assertEquals(4,after.heroAnimation());
        assertEquals(40L,after.bLong());
        assertEquals(5,after.aWInt());
        assertEquals(-1,session.pendingSoundId());
    }

    @Test public void attachedLegacyStateCommitsDeathEffectsOnHandoff(){
        HeroLegacyState initial=new HeroLegacyState(0,0xA575,9,0,5,99L);
        HeroAnimationSession session=new HeroAnimationSession(metadata(),metadata(),0,initial);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        session.completeAuxiliaryFromAttachedSourceState();
        HeroLegacyState after=session.legacyState();
        assertEquals(12,after.heroAnimation());
        assertEquals(12,session.snapshot().animation().animationIndex());
        assertEquals(0xA575,after.kInt());
        assertEquals(0,after.lByte());
        assertEquals(80,after.aWInt());
        assertEquals(99L,after.bLong());
        assertEquals(2,session.pendingSoundId());
    }

    @Test public void attachedZeroDirectionFinishesAuxiliaryWithoutChangingHero(){
        HeroLegacyState initial=new HeroLegacyState(2,0x70,9,0,5,99L);
        HeroAnimationSession session=new HeroAnimationSession(metadata(),metadata(),0,initial);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        session.completeAuxiliaryFromAttachedSourceState();
        assertFalse(session.snapshot().auxiliaryActive());
        assertEquals(0,session.snapshot().animation().animationIndex());
        assertEquals(0,session.legacyState().kInt() & 0x70);
        assertEquals(0,session.legacyState().lByte());
        assertEquals(40L,session.legacyState().bLong());
        assertEquals(-1,session.pendingSoundId());
    }

    @Test public void attachedLegacyStateCannotBeBypassedByCompatibilityHandoff(){
        HeroLegacyState initial=new HeroLegacyState(2,0x71,0,0,5,99L);
        HeroAnimationSession session=new HeroAnimationSession(metadata(),metadata(),0,initial);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        try {
            session.completeAuxiliaryFromSource(0,0x71);
            fail("attached legacy state must remain authoritative");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("attached legacy state is authoritative"));
        }
        assertTrue(session.snapshot().auxiliaryActive());
        assertTrue(session.snapshot().auxiliaryCompletionPending());
        assertSame(initial,session.legacyState());
    }

    @Test public void attachedHandoffRequiresPendingAuxiliaryCompletion(){
        HeroLegacyState initial=new HeroLegacyState(1,0x71,0,0,5,99L);
        HeroAnimationSession session=new HeroAnimationSession(metadata(),metadata(),0,initial);
        try {
            session.completeAuxiliaryFromAttachedSourceState();
            fail("handoff requires active completed auxiliary animator");
        } catch (IllegalStateException expected) { }
        assertSame(initial,session.legacyState());
        assertEquals(0,session.snapshot().animation().animationIndex());
    }

    @Test public void environmentOverrideIsAppliedBeforeTimelineSelection(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        HeroAnimationSession.Snapshot after=session.select(1,0,true,false);
        assertEquals(35,after.selectedAnimation());
        assertEquals(35,after.animation().animationIndex());
    }

    @Test public void restoreReplacesTimelineAndClearsAuxiliaryRequest(){
        HeroAnimationSession session=new HeroAnimationSession(metadata(),0);
        session.select(1000,0,false,false);
        HeroAnimationSession.Snapshot restored=session.restore(1,0,-1);
        assertEquals(1,restored.animation().animationIndex());
        assertEquals(-1,restored.animation().frameTime());
        assertFalse(restored.auxiliaryAnimatorRequested());
        assertEquals(0,restored.flagsToSet());
    }

    @Test public void rejectsNullMetadata(){
        try { new HeroAnimationSession(null,0); fail("metadata required"); }
        catch(IllegalArgumentException expected) { }
    }
}
