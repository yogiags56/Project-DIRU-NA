package MeongDev.DIRUNA.GloftDIRU.core.movement;

import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputMasks;
import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputDispatcher;
import MeongDev.DIRUNA.GloftDIRU.core.stage.StageGrid;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteMetadataReader;
import java.io.ByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public final class GameSessionTest {
    private static StageGrid stage() {
        return new StageGrid(3,3,new int[9],new int[9],new int[9]);
    }
    private static LegacyInputDispatcher.Context context() {
        return new LegacyInputDispatcher.Context(false,0,0,false,1,false,false,false,0);
    }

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
    private static HeroAnimationSession completedFireSession(int initialHeroAnimation,
            HeroLegacyState state) {
        HeroAnimationSession session=new HeroAnimationSession(metadata(),metadata(),
                initialHeroAnimation,state);
        session.select(1000,0,false,false);
        session.tick(true); session.tick(true); session.tick(true); session.tick(true);
        assertTrue(session.snapshot().auxiliaryCompletionPending());
        return session;
    }

    @Test public void missingCollisionPolicyFailsClosedWithoutCoordinateMutation() {
        GameSession session=new GameSession(stage(),1,1,null);
        GameSession.TickResult result=session.tick(LegacyInputMasks.RIGHT,context());
        assertEquals(GameSession.TickKind.UNSUPPORTED,result.kind());
        assertEquals(1,session.renderSnapshot().player().tileX());
        assertEquals(1,session.renderSnapshot().player().tileY());
        assertEquals(0,session.renderSnapshot().player().interpolationProgress());
    }
    @Test public void blockedPolicyLeavesPlayerAndStageUnchanged() {
        StageGrid grid=stage();
        GameSession session=new GameSession(grid,1,1,(s,fx,fy,tx,ty)->GameSession.MoveDecision.BLOCKED);
        assertEquals(GameSession.TickKind.BLOCKED,session.tick(LegacyInputMasks.RIGHT,context()).kind());
        assertEquals(1,session.renderSnapshot().player().tileX());
        assertEquals(0,session.renderSnapshot().stage().playerAt(2,1));
    }
    @Test public void acceptedMoveCommitsTileAndStartsInterpolationAtomically() {
        GameSession session=new GameSession(stage(),1,1,(s,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        assertEquals(GameSession.TickKind.MOVEMENT_STARTED,session.tick(LegacyInputMasks.RIGHT,context()).kind());
        PlayerMotionState player=session.renderSnapshot().player();
        assertEquals(2,player.tileX());
        assertEquals(1,player.tileY());
        assertEquals(18,player.interpolationProgress());
        assertEquals(2,player.activeDirection());
    }
    @Test public void activeInterpolationAdvancesBeforeNewInputIsDispatched() {
        GameSession session=new GameSession(stage(),1,1,(s,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        session.tick(LegacyInputMasks.RIGHT,context());
        assertEquals(GameSession.TickKind.MOVEMENT_ADVANCED,session.tick(LegacyInputMasks.DOWN,context()).kind());
        PlayerMotionState player=session.renderSnapshot().player();
        assertEquals(2,player.tileX());
        assertEquals(1,player.tileY());
        assertEquals(12,player.interpolationProgress());
    }
    @Test public void edgeMoveIsBlockedBeforePolicyIsCalled() {
        final boolean[] called={false};
        GameSession session=new GameSession(stage(),2,1,(s,fx,fy,tx,ty)->{called[0]=true;return GameSession.MoveDecision.ACCEPTED;});
        assertEquals(GameSession.TickKind.BLOCKED,session.tick(LegacyInputMasks.RIGHT,context()).kind());
        assertFalse(called[0]);
        assertEquals(2,session.renderSnapshot().player().tileX());
    }

    @Test public void stableViewIsAvailableAtSettledMovementBoundary() {
        GameSession session=new GameSession(stage(),1,1,null);
        GameplayRenderSnapshot stable=session.captureStableView();
        assertNotNull(stable);
        assertEquals(1,stable.player().tileX());
        assertEquals(1,stable.player().tileY());
        assertEquals(0,stable.player().interpolationProgress());
    }

    @Test public void stableViewRejectsActiveInterpolationUntilMovementSettles() {
        GameSession session=new GameSession(stage(),1,1,
                (s,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        session.tick(LegacyInputMasks.RIGHT,context());
        try {
            session.captureStableView();
            fail("capture must reject active movement interpolation");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("interpolation"));
        }
        session.tick(0,context());
        session.tick(0,context());
        session.tick(0,context());
        GameplayRenderSnapshot stable=session.captureStableView();
        assertEquals(2,stable.player().tileX());
        assertEquals(0,stable.player().interpolationProgress());
    }

    @Test public void stableViewEnforcesGameSessionOwnerThread() throws Exception {
        GameSession session=new GameSession(stage(),1,1,null);
        final Throwable[] failure={null};
        Thread other=new Thread(()->{
            try { session.captureStableView(); }
            catch(Throwable t) { failure[0]=t; }
        });
        other.start(); other.join();
        assertTrue(failure[0] instanceof IllegalStateException);
    }

    @Test public void pauseFreezesSimulationTickAndMovementInterpolation() {
        GameSession session=new GameSession(stage(),1,1,
                (s,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        session.tick(LegacyInputMasks.RIGHT,context());
        GameplayRenderSnapshot before=session.renderSnapshot();
        session.pause();
        assertTrue(session.isPaused());
        for(int i=0;i<5;i++) {
            assertEquals(GameSession.TickKind.PAUSED,session.tick(0,context()).kind());
        }
        assertEquals(before.simulationTick(),session.renderSnapshot().simulationTick());
        assertEquals(before.player().interpolationProgress(),
                session.renderSnapshot().player().interpolationProgress());
        assertEquals(before.player().tileX(),session.renderSnapshot().player().tileX());
    }

    @Test public void repeatedPauseAndResumeAreIdempotentAndResumeAdvancesOnce() {
        GameSession session=new GameSession(stage(),1,1,
                (s,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        session.tick(LegacyInputMasks.RIGHT,context());
        session.pause();
        session.pause();
        assertEquals(GameSession.TickKind.PAUSED,session.tick(0,context()).kind());
        session.resume();
        session.resume();
        assertFalse(session.isPaused());
        assertEquals(GameSession.TickKind.MOVEMENT_ADVANCED,session.tick(0,context()).kind());
        assertEquals(2,session.renderSnapshot().simulationTick());
        assertEquals(12,session.renderSnapshot().player().interpolationProgress());
    }

    @Test public void pauseAndResumeMustRunOnOwnerThread() throws Exception {
        GameSession session=new GameSession(stage(),1,1,null);
        final Throwable[] pauseFailure={null};
        Thread pauseThread=new Thread(()->{
            try { session.pause(); } catch(Throwable t) { pauseFailure[0]=t; }
        });
        pauseThread.start(); pauseThread.join();
        assertTrue(pauseFailure[0] instanceof IllegalStateException);
        final Throwable[] resumeFailure={null};
        Thread resumeThread=new Thread(()->{
            try { session.resume(); } catch(Throwable t) { resumeFailure[0]=t; }
        });
        resumeThread.start(); resumeThread.join();
        assertTrue(resumeFailure[0] instanceof IllegalStateException);
        assertFalse(session.isPaused());
    }

    @Test public void ownerThreadRestrictionRejectsCrossThreadMutation() throws Exception {
        GameSession session=new GameSession(stage(),1,1,(s,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        final Throwable[] failure={null};
        Thread other=new Thread(()->{try{session.tick(0,context());}catch(Throwable t){failure[0]=t;}});
        other.start(); other.join();
        assertTrue(failure[0] instanceof IllegalStateException);
    }
    @Test public void gameSessionOwnsAndCommitsPositiveLivesHeroHandoff() {
        GameSession game=new GameSession(stage(),1,1,null);
        HeroLegacyState initial=new HeroLegacyState(3,0xA575,7,0,5,99L);
        game.attachHeroLegacyState(initial);
        HeroAnimationSession hero=completedFireSession(0,initial);
        GameSession.HeroHandoffResult result=game.completeHeroAuxiliaryAnimation(hero);
        assertEquals(4,result.animation().selectedAnimation());
        assertEquals(-1,result.soundId());
        assertEquals(0xA505,game.heroLegacyState().kInt());
        assertEquals(0,game.heroLegacyState().lByte());
        assertEquals(4,game.heroLegacyState().heroAnimation());
        assertEquals(40L,game.heroLegacyState().bLong());
    }

    @Test public void gameSessionOwnsAndCommitsDeathHandoffExactlyOnce() {
        GameSession game=new GameSession(stage(),1,1,null);
        HeroLegacyState initial=new HeroLegacyState(0,0xA575,7,0,5,99L);
        game.attachHeroLegacyState(initial);
        HeroAnimationSession hero=completedFireSession(0,initial);
        GameSession.HeroHandoffResult result=game.completeHeroAuxiliaryAnimation(hero);
        assertEquals(12,result.animation().selectedAnimation());
        assertEquals(2,result.soundId());
        assertEquals(80,game.heroLegacyState().aWInt());
        assertEquals(99L,game.heroLegacyState().bLong());
        try {
            game.completeHeroAuxiliaryAnimation(hero);
            fail("a completed auxiliary handoff must not be consumed twice");
        } catch (IllegalStateException expected) { }
        assertEquals(80,game.heroLegacyState().aWInt());
    }

    @Test public void handoffSoundEffectCanBeConsumedOnlyOnce() {
        GameSession game=new GameSession(stage(),1,1,null);
        HeroLegacyState initial=new HeroLegacyState(0,0x71,7,0,5,99L);
        game.attachHeroLegacyState(initial);
        HeroAnimationSession hero=completedFireSession(0,initial);
        GameSession.HeroHandoffResult result=game.completeHeroAuxiliaryAnimation(hero);
        assertEquals(2,result.soundId());
        assertEquals(2,result.consumeSoundId());
        assertEquals(-1,result.consumeSoundId());
        assertEquals(-1,hero.pendingSoundId());
    }

    @Test public void gameSessionDoesNotAcceptHandoffWithoutAttachedHeroState() {
        GameSession game=new GameSession(stage(),1,1,null);
        HeroAnimationSession hero=completedFireSession(0,null);
        try {
            game.completeHeroAuxiliaryAnimation(hero);
            fail("GameSession must own an attached hero state");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("not attached"));
        }
        assertTrue(hero.snapshot().auxiliaryCompletionPending());
    }

    @Test public void heroStateAttachmentEnforcesGameSessionOwnerThread() throws Exception {
        GameSession game=new GameSession(stage(),1,1,null);
        final Throwable[] failure={null};
        Thread other=new Thread(()->{
            try { game.attachHeroLegacyState(new HeroLegacyState(1,0,0,0,0,0)); }
            catch(Throwable t) { failure[0]=t; }
        });
        other.start(); other.join();
        assertTrue(failure[0] instanceof IllegalStateException);
        assertNull(game.heroLegacyState());
    }

}
