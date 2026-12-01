package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Renderer-neutral, immutable composition of one sprite frame.
 * Module references are indices into the parsed sprite payload; this descriptor
 * does not decode pixels or apply camera/world transforms.
 */
public final class DemoSpriteFrameDescriptor {
    public static final class ModulePlacement {
        private final int moduleId, offsetX, offsetY, flags;
        private ModulePlacement(int moduleId,int offsetX,int offsetY,int flags){
            this.moduleId=moduleId;this.offsetX=offsetX;this.offsetY=offsetY;this.flags=flags;
        }
        public int moduleId(){return moduleId;}
        public int offsetX(){return offsetX;}
        public int offsetY(){return offsetY;}
        public int flags(){return flags;}
    }

    private final int frameIndex, boxX, boxY, boxWidth, boxHeight;
    private final ModulePlacement[] placements;

    private DemoSpriteFrameDescriptor(int frameIndex,int boxX,int boxY,
            int boxWidth,int boxHeight,ModulePlacement[] placements){
        this.frameIndex=frameIndex;this.boxX=boxX;this.boxY=boxY;
        this.boxWidth=boxWidth;this.boxHeight=boxHeight;
        this.placements=placements.clone();
    }

    public static DemoSpriteFrameDescriptor from(
            DemoSpriteMetadataReader metadata,int frameIndex){
        if(metadata==null)throw new IllegalArgumentException("sprite metadata is required");
        if(frameIndex<0||frameIndex>=metadata.frameCount())
            throw new IndexOutOfBoundsException("frame index "+frameIndex);
        int count=metadata.frameModuleCountForFrame(frameIndex);
        int first=metadata.frameFirstModuleIndex(frameIndex);
        ModulePlacement[] placements=new ModulePlacement[count];
        for(int i=0;i<count;i++){
            int record=first+i;
            placements[i]=new ModulePlacement(metadata.frameModuleId(record),
                    metadata.frameModuleOffsetX(record),metadata.frameModuleOffsetY(record),
                    metadata.frameModuleFlags(record));
        }
        return new DemoSpriteFrameDescriptor(frameIndex,
                metadata.frameBoxX(frameIndex),metadata.frameBoxY(frameIndex),
                metadata.frameBoxWidth(frameIndex),metadata.frameBoxHeight(frameIndex),
                placements);
    }

    public int frameIndex(){return frameIndex;}
    public int boxX(){return boxX;}
    public int boxY(){return boxY;}
    public int boxWidth(){return boxWidth;}
    public int boxHeight(){return boxHeight;}
    public int moduleCount(){return placements.length;}
    public ModulePlacement module(int index){
        if(index<0||index>=placements.length)
            throw new IndexOutOfBoundsException("module placement "+index);
        return placements[index];
    }
}
