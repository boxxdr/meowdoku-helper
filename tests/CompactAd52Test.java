package com.meowdoku.helper;
import java.util.*;
public final class CompactAd52Test {
    static void check(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
    static AdExitRules.Caption c(String s,int l,int t,int r,int b) {
        return new AdExitRules.Caption(s,l,t,r,b,false,false);
    }
    static void rect(int[] a,int w,int x0,int y0,int x1,int y1,int color) {
        for(int y=y0;y<y1;y++) Arrays.fill(a,y*w+x0,y*w+x1,color);
    }
    static void pill(int[] a,int w,int x0,int y0,int bw,int bh) {
        int rad=bh/2;
        for(int y=0;y<bh;y++) for(int x=0;x<bw;x++) {
            int dx=x<rad?rad-x:x>=bw-rad?x-(bw-rad-1):0,dy=y-rad;
            if(dx*dx+dy*dy<=rad*rad) a[(y0+y)*w+x0+x]=0x079f64;
        }
        // White letters break the green component inside, not at the edge.
        for(int x=x0+bw/4;x<x0+bw*3/4;x+=10)
            rect(a,w,x,y0+bh/3,x+5,y0+bh*2/3,0xffffff);
    }
    static int[] playable(int w,int h,boolean footer) {
        int[] a=new int[w*h];
        rect(a,w,0,43,w,h,0x85818a);
        if(footer) pill(a,w,347,971,112,40);
        return a;
    }
    static int[] endCard(int w,int h,boolean icon,boolean button) {
        int[] a=new int[w*h];
        rect(a,w,0,43,w,h,0x252524);
        if(icon) rect(a,w,178,364,302,490,0xf3a529);
        if(button) pill(a,w,181,656,118,63);
        return a;
    }
    public static void main(String[] args) {
        int w=480,h=1040,fw=709,fh=1536;
        var glyph=new AdExitRules.Target(SkipNextRules.NEXT,50,104,fw,fh,32);
        var cross=new AdExitRules.Target("x",651,112,fw,fh,20);
        var next=c("Next",76,98,117,112);
        var title=c("Gossip Harbor: Merge &",79,796,631,847);
        var get=c("GET",310,995,399,1032);
        var countdown=c("Skip in 5",30,95,115,123);
        check(CompactAdRules.playableFooter(playable(w,h,true),w,h),"Bottom-right green PLAY NOW pill");
        check(!CompactAdRules.playableFooter(playable(w,h,false),w,h),"No advertising CTA");
        var badBar=playable(w,h,true);rect(badBar,w,0,0,w,43,0xffffff);
        check(!CompactAdRules.playableFooter(badBar,w,h),"No full-screen ad top bar");
        check(CompactAdRules.nextLabel(List.of(next)) && CompactAdRules.nextLabel(List.of(c("DI Next",42,97,117,112))),"Exact Next label or short OCR glyph prefix");
        check(!CompactAdRules.nextLabel(List.of(c("Next level",76,98,117,112))),"Normal Next level text rejected");
        check(!CompactAdRules.nextLabel(List.of(c("Play next game",76,98,117,112))),"Normal game copy rejected");
        var badge=CompactAdRules.labeledNext(List.of(next),fw,fh,glyph,true);
        check(badge!=null && Math.abs(badge.x-96.5)<1 && Math.abs(badge.y-105)<1,"Only adjacent Next badge is target");
        check(CompactAdRules.labeledNext(List.of(next),fw,fh,glyph,false)==null,"No CTA confirmation");
        check(CompactAdRules.labeledNext(List.of(next),fw,fh,null,true)==null,"No real skip glyph");
        check(CompactAdRules.labeledNext(List.of(c("Next",520,280,650,315)),fw,fh,glyph,true)==null,"Unrelated gameplay NEXT cannot match");
        check(CompactAdRules.next(List.of(countdown),fw,fh,badge)==null,"Next countdown guard");
        check(CompactAdRules.next(List.of(next),fw,fh,badge)==badge,"Verified next");
        var button=CompactAdRules.endCardButton(endCard(w,h,true,true),w,h);
        check(button!=null,"Compact dark end card with icon and pill");
        check(CompactAdRules.endCardButton(endCard(w,h,false,true),w,h)==null,"No icon");
        check(CompactAdRules.endCardButton(endCard(w,h,true,false),w,h)==null,"No button");
        var bright=endCard(w,h,true,true);rect(bright,w,0,200,105,910,0xffffff);
        check(CompactAdRules.endCardButton(bright,w,h)==null,"No dimmed backdrop");
        check(CompactAdRules.close(List.of(title,get),fw,fh,cross,true)==cross,"X without Interested buttons");
        check(CompactAdRules.close(List.of(title),fw,fh,cross,true)==null,"Missing CTA label");
        check(CompactAdRules.close(List.of(get),fw,fh,cross,true)==null,"Missing title");
        check(CompactAdRules.close(List.of(title,get),fw,fh,cross,false)==null,"Missing layout");
        check(CompactAdRules.close(List.of(title,get),fw,fh,null,true)==null,"No X, never click GET");
        check(CompactAdRules.close(List.of(title,get,countdown),fw,fh,cross,true)==null,"X countdown guard");
        check(CompactAdRules.close(List.of(title,get),fw,fh,new AdExitRules.Target("x",50,112,fw,fh,20),true)==null,"Wrong corner");
        var gate=new AdExitRules.Gate();
        check(gate.observe(badge)==AdExitRules.Gate.WAIT && gate.observe(badge)==AdExitRules.Gate.TAP,"Next confirm twice");
        check(gate.observe(cross)==AdExitRules.Gate.WAIT && gate.observe(cross)==AdExitRules.Gate.TAP,"New X stage confirms twice");
        System.out.println("Compact playable Next, simple final X, missing-evidence, countdown and multi-stage checks passed.");
    }
}
