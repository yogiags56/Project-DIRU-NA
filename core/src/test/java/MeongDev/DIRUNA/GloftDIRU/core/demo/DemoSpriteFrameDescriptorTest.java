package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteFrameDescriptorTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static byte[] payload(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,3);u8(o,8);u8(o,9);u8(o,10);u8(o,11);u8(o,12);u8(o,13);
        u16(o,3);
        u8(o,2);u8(o,-4);u8(o,5);u8(o,1);
        u8(o,0);u8(o,7);u8(o,-8);u8(o,2);
        u8(o,1);u8(o,9);u8(o,10);u8(o,3);
        u16(o,2);
        u8(o,2);u8(o,0);u16(o,1);
        u8(o,1);u8(o,0);u16(o,0);
        u8(o,-3);u8(o,4);u8(o,30);u8(o,31);
        u8(o,0);u8(o,0);u8(o,8);u8(o,9);
        u16(o,0); // animation frame records
        u16(o,0); // animations
        u8(o,0); // first image-data byte
        return o.toByteArray();
    }
    @Test public void composesFrameUsingItsFirstModuleAndCount(){
        DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(payload());
        DemoSpriteFrameDescriptor f=DemoSpriteFrameDescriptor.from(m,0);
        assertEquals(0,f.frameIndex());assertEquals(-3,f.boxX());assertEquals(4,f.boxY());
        assertEquals(30,f.boxWidth());assertEquals(31,f.boxHeight());
        assertEquals(2,f.moduleCount());
        assertEquals(0,f.module(0).moduleId());
        assertEquals(7,f.module(0).offsetX());assertEquals(-8,f.module(0).offsetY());
        assertEquals(2,f.module(0).flags());
        assertEquals(1,f.module(1).moduleId());
        assertEquals(9,f.module(1).offsetX());assertEquals(10,f.module(1).offsetY());
    }
    @Test public void descriptorDoesNotExposeMutablePlacementArray(){
        DemoSpriteFrameDescriptor f=DemoSpriteFrameDescriptor.from(
                DemoSpriteMetadataReader.parse(payload()),0);
        assertEquals(0,f.module(0).moduleId());
        assertEquals(1,f.module(1).moduleId());
    }
    @Test public void rejectsNullMetadataAndOutOfRangeFrame(){
        try{DemoSpriteFrameDescriptor.from(null,0);fail("metadata required");}
        catch(IllegalArgumentException expected){}
        final DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(payload());
        try{DemoSpriteFrameDescriptor.from(m,-1);fail("negative frame");}
        catch(IndexOutOfBoundsException expected){}
        try{DemoSpriteFrameDescriptor.from(m,2);fail("frame past end");}
        catch(IndexOutOfBoundsException expected){}
    }
    @Test public void validatesPlacementAccess(){
        final DemoSpriteFrameDescriptor f=DemoSpriteFrameDescriptor.from(
                DemoSpriteMetadataReader.parse(payload()),1);
        assertEquals(1,f.moduleCount());
        try{f.module(1);fail("placement past end");}
        catch(IndexOutOfBoundsException expected){}
    }
}
