package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Pure-Java frame placement builder matching f_Sprite.drawFrame().
 * It preserves module order and calculates source-compatible flip offsets;
 * rasterization is left to the platform renderer.
 */
public final class DemoSpriteFrameCompositor {
    public static final int FLAG_FLIP_X=0x1;
    public static final int FLAG_FLIP_Y=0x2;
    private DemoSpriteFrameCompositor() {}

    public static final class Layer {
        private final int moduleId,x,y,flags;
        private final DemoSpriteModuleImage image;
        private Layer(int moduleId,int x,int y,int flags,DemoSpriteModuleImage image){
            this.moduleId=moduleId;this.x=x;this.y=y;this.flags=flags;this.image=image;
        }
        public int moduleId(){return moduleId;}
        public int x(){return x;}
        public int y(){return y;}
        public int flags(){return flags;}
        public boolean flipX(){return (flags&FLAG_FLIP_X)!=0;}
        public boolean flipY(){return (flags&FLAG_FLIP_Y)!=0;}
        public DemoSpriteModuleImage image(){return image;}
    }

    public static final class Composition {
        private final int frameIndex,baseX,baseY,globalFlags;
        private final Layer[] layers;
        private Composition(int frameIndex,int baseX,int baseY,int flags,Layer[] layers){
            this.frameIndex=frameIndex;this.baseX=baseX;this.baseY=baseY;
            this.globalFlags=flags;this.layers=layers.clone();
        }
        public int frameIndex(){return frameIndex;}
        public int baseX(){return baseX;}
        public int baseY(){return baseY;}
        public int globalFlags(){return globalFlags;}
        public int layerCount(){return layers.length;}
        public Layer layer(int index){
            if(index<0||index>=layers.length)throw new IndexOutOfBoundsException("layer "+index);
            return layers[index];
        }
    }

    /**
     * @param moduleImages image table indexed by source module ID
     * @param globalFlags source frame flags; only flip X/Y affect placement
     */
    public static Composition compose(DemoSpriteFrameDescriptor frame,
            DemoSpriteModuleImage[] moduleImages,int baseX,int baseY,int globalFlags) {
        if(frame==null||moduleImages==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "frame and module image table are required");
        Layer[] layers=new Layer[frame.moduleCount()];
        for(int i=0;i<layers.length;i++){
            DemoSpriteFrameDescriptor.ModulePlacement placement=frame.module(i);
            int id=placement.moduleId();
            if(id<0||id>=moduleImages.length||moduleImages[id]==null)
                throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,i,
                        "frame references a missing decoded module image");
            DemoSpriteModuleImage image=moduleImages[id];
            int x=(globalFlags&FLAG_FLIP_X)!=0
                    ? baseX-placement.offsetX() : baseX+placement.offsetX();
            int y=(globalFlags&FLAG_FLIP_Y)!=0
                    ? baseY-placement.offsetY() : baseY+placement.offsetY();
            if((globalFlags&FLAG_FLIP_X)!=0)x-=image.width();
            if((globalFlags&FLAG_FLIP_Y)!=0)y-=image.height();
            int effectiveFlags=globalFlags^(placement.flags()&0xF);
            layers[i]=new Layer(id,x,y,effectiveFlags,image);
        }
        return new Composition(frame.frameIndex(),baseX,baseY,globalFlags,layers);
    }
}
