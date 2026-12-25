package com.meowdoku.helper;

import java.util.*;
public final class RapidNext53Test {
    static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    static AdExitRules.Caption c(String s,int l,int t,int r,int b){return new AdExitRules.Caption(s,l,t,r,b,false,false);}
    static int[] raster(int w,int h,boolean top,boolean info,boolean arrows){
        int[] a=new int[w*h];Arrays.fill(a,0x5f7079);
        if(top)Arrays.fill(a,0,w*(int)(h*.041),0);
        if(info){
            int x=(int)Math.round(w*.020),y=(int)Math.round(h*.990),r=(int)Math.round(w*.018);
            for(int yy=y-r;yy<=Math.min(h-1,y+r);yy++)for(int xx=x-r;xx<=x+r;xx++)
                if((xx-x)*(xx-x)+(yy-y)*(yy-y)<=r*r)a[yy*w+xx]=0x9aabb4;
            for(int yy=y-r/2;yy<=y+r/2;yy++)
                if(yy!=y-r/4)for(int xx=x-1;xx<=x+1;xx++)a[yy*w+xx]=0x4d5d66;
        }
        if(arrows){
            int y=(int)(h*.69),r=(int)(w*.08);
            for(int dir:new int[]{-1,1}){
                int x=(int)(w*(dir<0?.22:.78));
                for(int yy=y-r;yy<=y+r;yy++)for(int xx=x-r;xx<=x+r;xx++){
                    double dx=(xx-x)*dir/(double)r,dy=(yy-y)/(double)r;
                    // Arrowhead taper plus straight shaft.
                    if((dx>=-.10&&dx<=1&&Math.abs(dy)<.65*(1-dx))||
                        (dx>=-1&&dx<=.05&&Math.abs(dy)<.25))a[yy*w+xx]=0xe5e9ee;
                }
            }
        }
        return a;
    }
    public static void main(String[] args){
        int w=709,h=1536;
        int[] a=raster(w,h,true,true,true);
        check(RapidNextRules.wrapper(a,w,h),"SDK letterbox and info glyph");
        check(!RapidNextRules.wrapper(raster(w,h,false,true,true),w,h),"Info without black top");
        check(!RapidNextRules.wrapper(raster(w,h,true,false,true),w,h),"Black top without info");
        check(RapidNextRules.playableReveal(a,w,h,true),"Opposing steering arrows + neutral patch");
        check(!RapidNextRules.playableReveal(raster(w,h,true,true,false),w,h,true),"No confirmed playable controls");
        check(!RapidNextRules.playableReveal(a,w,h,false),"No wrapper");
        int[] noisy=a.clone();for(int y=790;y<830;y++)for(int x=330;x<380;x++)noisy[y*w+x]=0xffffff;
        check(!RapidNextRules.playableReveal(noisy,w,h,true),"Non-neutral reveal area");
        var words=List.of(c("Next",0,0,60,20));
        var countdown=List.of(c("Next in 5",30,95,117,115));
        var next=RapidNextRules.badge(words,List.of(),w,h,46,104,true);
        check(next!=null&&Math.abs(next.x-92)<1&&next.y==104,"Verified badge tap location");
        check(RapidNextRules.badge(words,List.of(),w,h,46,104,false)==null,"No independent SDK wrapper");
        check(RapidNextRules.badge(List.of(c("Next level",0,0,60,20)),List.of(),w,h,46,104,true)==null,"Ordinary Next level excluded");
        check(RapidNextRules.badge(words,countdown,w,h,46,104,true)==null,"Next countdown blocked");
        check(RapidNextRules.badge(words,List.of(c("Skip in 8",580,95,650,118)),w,h,46,104,true)==null,"Countdown in the other corner blocked");
        check(RapidNextRules.badge(words,List.of(),w,h,330,600,true)==null,"Glyph outside top corner rejected");
        int[] crop=RapidNextRules.labelCrop(w,h,46,104);
        check(crop[0]>=64&&crop[2]<=127&&crop[1]>=89&&crop[3]<=119,"Crop is only the actual Next word");
        var reveal=RapidNextRules.reveal(w,h,true,List.of());
        check(reveal!=null&&FastPlayableRules.reveal(reveal)&&Math.abs(reveal.y-h*.53)<1,"Neutral one-time reveal");
        check(RapidNextRules.reveal(w,h,true,List.of(c("Download Now",370,1240,654,1318)))==null,"No interaction with install CTA");
        check(RapidNextRules.reveal(w,h,true,countdown)==null,"No reveal during countdown");
        var gate=new AdExitRules.Gate();
        check(gate.observe(reveal)==AdExitRules.Gate.WAIT&&gate.observe(reveal)==AdExitRules.Gate.TAP,"Reveal confirmed twice");
        check(gate.observe(reveal)==AdExitRules.Gate.BLOCKED,"Reveal never repeated");
        for(int i=0;i<4;i++){
            check(gate.observe(next)==AdExitRules.Gate.WAIT,"Next needs fresh observation "+i);
            check(gate.observe(next)==AdExitRules.Gate.TAP,"Identically located Next stage "+i);
        }
        check(gate.observe(next)==AdExitRules.Gate.BLOCKED,"Bounded next retries");
        var cross=new AdExitRules.Target("x",652,112,w,h,20);
        check(gate.observe(cross)==AdExitRules.Gate.WAIT&&gate.observe(cross)==AdExitRules.Gate.TAP,"Final X after several Next stages");
        System.out.println("Shared SDK wrapper, narrow Next badge, guarded reveal, countdowns and successive identical Next stages passed.");
    }
}
