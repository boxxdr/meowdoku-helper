package com.meowdoku.helper;
import java.util.*;
public final class VideoSkip51Test {
    static void check(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
    static AdExitRules.Caption text(String s,int l,int t,int r,int b) {
        return new AdExitRules.Caption(s,l,t,r,b,false,false);
    }
    private static int[] layout(int w,int h,boolean button) {
        int[] rgb=new int[w*h];
        for(int y=(int)(h*.11);y<(int)(h*.91);y++) for(int x=0;x<w;x++)
            rgb[y*w+x]=0x655343;
        if(button) for(int y=(int)(h*.907);y<(int)(h*.970);y++) for(int x=(int)(w*.14);x<(int)(w*.86);x++)
            rgb[y*w+x]=0x0066ff;
        // Light lettering interrupts part of the otherwise solid CTA.
        if(button) for(int y=(int)(h*.931);y<(int)(h*.945);y++) for(int x=(int)(w*.43);x<(int)(w*.57);x++)
            rgb[y*w+x]=0xf6f6f6;
        return rgb;
    }
    private static void symbol(int[] rgb,int w,int h,int x,int y,boolean white,int type) {
        int bg=white?0x101010:0xf6f6f6,fg=white?0xffffff:0x1c1c1c;
        for(int yy=y-14;yy<=y+14;yy++) for(int xx=x-10;xx<=x+19;xx++)
            if(yy>=0&&yy<h&&xx>=0&&xx<w) rgb[yy*w+xx]=bg;
        // Type 0 is a filled right-pointing triangle plus separated bar.
        // Type 1 is pause; type 2 is play without the bar.
        for(int dy=-4;dy<=4;dy++) {
            int end=type==1?x+1:x+4-Math.abs(dy);
            for(int xx=x-2;xx<=end;xx++) rgb[(y+dy)*w+xx]=fg;
            if(type!=2) for(int xx=x+8;xx<=x+9;xx++) rgb[(y+dy)*w+xx]=fg;
        }
    }
    private static int[] lum(int[] rgb) {
        int[] a=new int[rgb.length];for(int i=0;i<a.length;i++) {
            int p=rgb[i];a[i]=((p>>16&255)*77+(p>>8&255)*150+(p&255)*29)>>8;
        }
        return a;
    }
    public static void main(String[] args) {
        int w=480,h=1040,fw=709,fh=1536,y=76;
        for(int x:new int[]{35,438}) for(boolean white:new boolean[]{true,false}) {
            int[] rgb=layout(w,h,true);
            symbol(rgb,w,h,x,y,white,0);
            var t=SkipNextRules.findNext(lum(rgb),w,h,fw,fh);
            check(t!=null && Math.abs(t.x-(x+4)*fw/(float)w)<12 &&
                Math.abs(t.y-y*fh/(float)h)<9,"Skip in either corner and either polarity: "+x+","+white);
            check(SkipNextRules.videoHeader(rgb,w,h),"Letterbox frame detected");
            check(SkipNextRules.videoCTA(rgb,w,h),"Broad CTA detected despite text");
            check(SkipNextRules.choose(List.of(),fw,fh,false,t,true,true)==t,"Visual CTA corroborates real skip even with missing OCR");
            check(SkipNextRules.choose(List.of(),fw,fh,false,t,false,true)==null,"CTA without letterbox insufficient");
            check(SkipNextRules.choose(List.of(),fw,fh,false,t,true,false)==null,"Glyph alone insufficient");
            var learn=text("Learn More",279,1429,430,1457);
            check(SkipNextRules.choose(List.of(learn),fw,fh,false,t,true,false)==t,"Centered footer Learn More corroborates skip");
            check(SkipNextRules.choose(List.of(learn),fw,fh,false,null,true,true)==null,"CTA never becomes tap target");
            check(SkipNextRules.choose(List.of(learn,text("Skip in 5",28,95,113,120)),fw,fh,false,t,true,true)==null,"Countdown still blocks");
            var gate=new AdExitRules.Gate();
            check(gate.observe(t)==AdExitRules.Gate.WAIT && gate.observe(t)==AdExitRules.Gate.TAP,"Two independent frames");
        }
        for(int type:new int[]{1,2}) {
            int[] rgb=layout(w,h,true);symbol(rgb,w,h,35,y,true,type);
            check(SkipNextRules.findNext(lum(rgb),w,h,fw,fh)==null,"Pause or play glyph rejected");
        }
        int[] noButton=layout(w,h,false);
        check(SkipNextRules.videoHeader(noButton,w,h) && !SkipNextRules.videoCTA(noButton,w,h),"Black bars alone not ad evidence");
        int[] menu=layout(w,h,true);
        for(int yy=0;yy<(int)(h*.11);yy++) for(int xx=0;xx<w;xx++) menu[yy*w+xx]=0xf4f0e8;
        check(!SkipNextRules.videoHeader(menu,w,h) && !SkipNextRules.videoCTA(menu,w,h),"Bright game menu with CTA cannot qualify as video");
        System.out.println("Video skip glyph: both corners and polarities, independent CTA/letterbox evidence, countdown and safe two-frame checks passed.");
    }
}
