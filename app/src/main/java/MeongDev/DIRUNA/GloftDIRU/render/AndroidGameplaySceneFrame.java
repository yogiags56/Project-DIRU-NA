package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable Android scene envelope around a platform-neutral logical render frame. */
public final class AndroidGameplaySceneFrame {
    private final DemoGameplayRenderFrame renderFrame;
    private final float cameraX, cameraY;
    private final List<DemoTextureDrawPlan> textureDrawPlans;

    public AndroidGameplaySceneFrame(DemoGameplayRenderFrame renderFrame,float cameraX,float cameraY) {
        this(renderFrame,cameraX,cameraY,Collections.<DemoTextureDrawPlan>emptyList());
    }
    /** Texture layers are painted in order before foreground sprite plans. */
    public AndroidGameplaySceneFrame(DemoGameplayRenderFrame renderFrame,float cameraX,float cameraY,
            List<DemoTextureDrawPlan> textureDrawPlans) {
        if(renderFrame==null)throw new IllegalArgumentException("logical render frame is required");
        if(!Float.isFinite(cameraX)||!Float.isFinite(cameraY))
            throw new IllegalArgumentException("camera coordinates must be finite");
        if(textureDrawPlans==null)throw new IllegalArgumentException("texture draw plans are required");
        List<DemoTextureDrawPlan> copy=new ArrayList<>(textureDrawPlans.size());
        for(int i=0;i<textureDrawPlans.size();i++){
            DemoTextureDrawPlan p=textureDrawPlans.get(i);
            if(p==null)throw new IllegalArgumentException("null texture plan at index "+i);
            copy.add(p);
        }
        this.renderFrame=renderFrame;this.cameraX=cameraX;this.cameraY=cameraY;
        this.textureDrawPlans=Collections.unmodifiableList(copy);
    }
    public DemoGameplayRenderFrame renderFrame(){return renderFrame;}
    public long simulationTick(){return renderFrame.simulationTick();}
    public float cameraX(){return cameraX;}
    public float cameraY(){return cameraY;}
    public int textureDrawPlanCount(){return textureDrawPlans.size();}
    public DemoTextureDrawPlan textureDrawPlan(int index){return textureDrawPlans.get(index);}
    public List<DemoTextureDrawPlan> textureDrawPlans(){return textureDrawPlans;}
}
