package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.Arrays;

/** Bounded decoder for the source-audited palette section of one sprite payload. */
public final class DemoSpritePaletteReader {
 public static final int PIXEL_FORMAT_8888=0x8888, PIXEL_FORMAT_4444=0x4444, PIXEL_FORMAT_1555=0x5515, PIXEL_FORMAT_0565=0x6505;
 private final int pixelFormat, paletteCount, colorsPerPalette, dataOffset; private final int[][] colors; private final boolean hasTransparency;
 private DemoSpritePaletteReader(int format,int count,int colorCount,int offset,int[][] values,boolean alpha){pixelFormat=format;paletteCount=count;colorsPerPalette=colorCount;dataOffset=offset;colors=values;hasTransparency=alpha;}
 public static DemoSpritePaletteReader parse(byte[] payload,DemoSpriteMetadataReader metadata){
  if(payload==null||metadata==null)throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,"payload and metadata are required");
  if(metadata.moduleCount()==0)throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,metadata.imageDataOffset(),"sprite has no module palette section");
  Cursor c=new Cursor(payload,metadata.imageDataOffset()); int format=c.u16(),count=c.u8(),per=c.u8();
  if(count>16)c.fail("palette count exceeds source palette table capacity");
  int bytesPerColor;
  switch(format){case PIXEL_FORMAT_8888:bytesPerColor=4;break;case PIXEL_FORMAT_4444:case PIXEL_FORMAT_1555:case PIXEL_FORMAT_0565:bytesPerColor=2;break;default:c.fail("unsupported palette pixel format 0x"+Integer.toHexString(format));return null;}
  long required=(long)count*per*bytesPerColor;if(required>c.remaining())c.fail("palette colors exceed sprite payload boundary");
  int[][] values=new int[count][per];boolean alpha=false;
  for(int p=0;p<count;p++)for(int i=0;i<per;i++){int argb;
   if(format==PIXEL_FORMAT_8888){argb=(int)c.u32();if((argb&0xff000000)!=0xff000000)alpha=true;}
   else {int v=c.u16();if(format==PIXEL_FORMAT_4444){if((v&0xf000)!=0xf000)alpha=true;argb=((v&0xf000)<<16)|((v&0xf000)<<12)|((v&0x0f00)<<12)|((v&0x0f00)<<8)|((v&0x00f0)<<8)|((v&0x00f0)<<4)|((v&0x000f)<<4)|(v&0x000f);}
    else if(format==PIXEL_FORMAT_1555){int a=0xff000000;if((v&0x8000)==0){a=0;alpha=true;}argb=a|((v&0x7c00)<<9)|((v&0x03e0)<<6)|((v&0x001f)<<3);}
    else {int a=0xff000000;if(v==0xf81f){a=0;alpha=true;}argb=a|((v&0xf800)<<8)|((v&0x07e0)<<5)|((v&0x001f)<<3);}
   } values[p][i]=argb;
  }
  int[][] detached=new int[count][];for(int i=0;i<count;i++)detached[i]=values[i].clone();return new DemoSpritePaletteReader(format,count,per,c.position,detached,alpha);
 }
 public int pixelFormat(){return pixelFormat;} public int paletteCount(){return paletteCount;} public int colorsPerPalette(){return colorsPerPalette;} public int dataOffset(){return dataOffset;} public boolean hasTransparency(){return hasTransparency;}
 public int color(int palette,int index){if(palette<0||palette>=paletteCount||index<0||index>=colorsPerPalette)throw new IndexOutOfBoundsException("palette color");return colors[palette][index];}
 private static final class Cursor {final byte[] b;int position;Cursor(byte[] b,int p){this.b=b;position=p;}int remaining(){return position<=b.length?b.length-position:0;}int u8(){need(1);return b[position++]&255;}int u16(){return u8()|(u8()<<8);}long u32(){return (long)u16()|((long)u16()<<16);}void need(int n){if(n<0||position<0||position>b.length||n>b.length-position)fail("truncated palette data");}void fail(String s){throw new DemoParseException(DemoParseException.Code.TRUNCATED_PAYLOAD,Math.min(Math.max(position,0),b.length),s);}}
}
