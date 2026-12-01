package MeongDev.DIRUNA.GloftDIRU.core.demo;
/** Pure-Java frame placement builder matching f_Sprite.drawFrame(). */
public final class DemoSpriteFrameCompositor {
 public static final int FLAG_FLIP_X=1,FLAG_FLIP_Y=2;private DemoSpriteFrameCompositor(){}
 public static final class Layer {
  private final int moduleId,x,y,flags;private final DemoSpriteModuleImage image;
  private Layer(int id,int x,int y,int f,DemoSpriteModuleImage i){moduleId=id;this.x=x;this.y=y;flags=f;image=i;}
  public int moduleId(){return moduleId;}public int x(){return x;}public int y(){return y;}public int flags(){return flags;}
  public boolean flipX(){return(flags&FLAG_FLIP_X)!=0;}public boolean flipY(){return(flags&FLAG_FLIP_Y)!=0;}public DemoSpriteModuleImage image(){return image;}
 }
 public static final class Composition {
  private final int frameIndex,baseX,baseY,globalFlags;private final Layer[] layers;
  private Composition(int fi,int x,int y,int f,Layer[] ls){frameIndex=fi;baseX=x;baseY=y;globalFlags=f;layers=ls.clone();}
  public int frameIndex(){return frameIndex;}public int baseX(){return baseX;}public int baseY(){return baseY;}public int globalFlags(){return globalFlags;}public int layerCount(){return layers.length;}
  public Layer layer(int i){if(i<0||i>=layers.length)throw new IndexOutOfBoundsException("layer "+i);return layers[i];}
 }
 public static Composition compose(DemoSpriteFrameDescriptor frame,DemoSpriteModuleImage[] images,int baseX,int baseY,int globalFlags){
  if(frame==null||images==null)throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,"frame and module image table are required");
  Layer[] layers=new Layer[frame.moduleCount()];
  for(int i=0;i<layers.length;i++){DemoSpriteFrameDescriptor.ModulePlacement p=frame.module(i);int id=p.moduleId();
   if(id<0||id>=images.length||images[id]==null)throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,i,"frame references a missing decoded module image");
   DemoSpriteModuleImage image=images[id];int x=(globalFlags&FLAG_FLIP_X)!=0?baseX-p.offsetX():baseX+p.offsetX();int y=(globalFlags&FLAG_FLIP_Y)!=0?baseY-p.offsetY():baseY+p.offsetY();
   if((globalFlags&FLAG_FLIP_X)!=0)x-=image.width();if((globalFlags&FLAG_FLIP_Y)!=0)y-=image.height();
   layers[i]=new Layer(id,x,y,globalFlags^(p.flags()&0xF),image);
  }return new Composition(frame.frameIndex(),baseX,baseY,globalFlags,layers);
 }
}