package com.meowdoku.helper;
import java.util.Arrays;
import java.util.List;
public final class FastPlayable47Test {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    static AdExitRules.Caption text(String s,int x,int y,int w,int h) {return new AdExitRules.Caption(s,x,y,x+w,y+h,false,false);}
    static void fill(int[] p,int w,int h,int l,int t,int r,int b,int color) {
        for(int y=Math.max(0,t);y<Math.min(h,b);y++) for(int x=Math.max(0,l);x<Math.min(w,r);x++) p[y*w+x]=color;
    }
    static int[] glyph(boolean triangle) {
        int w=240,h=176;int[] p=new int[w*h];Arrays.fill(p,0x426b79);
        for(int y=44;y<=56;y++) {
            int extent=triangle?Math.max(0,9-(int)(Math.abs(y-50)*1.5)):0;
            fill(p,w,h,43,y,45+extent,y+1,0xffffff);
        }
        fill(p,w,h,56,43,59,57,0xffffff);
        return p;
    }
    public static void main(String[] args) {
        var g=FastPlayableRules.glyph(glyph(true),240,176,709);
        check(g!=null && Math.abs(g[0]-45)<4 && Math.abs(g[1]-50)<4,"Triangle and bar in the actual header geometry");
        check(FastPlayableRules.glyph(glyph(false),240,176,709)==null,"Two bars are not a skip glyph");
        int[] blank=new int[240*176];Arrays.fill(blank,0xffffff);
        check(FastPlayableRules.glyph(blank,240,176,709)==null,"White backdrop alone rejected");
        check(FastPlayableRules.googleLabel(List.of(text(">I Google Play |",0,0,180,25))),"Cropped OCR from actual screenshot");
        check(!FastPlayableRules.googleLabel(List.of(text("Google Play Install",0,0,200,20))),"Install link is not exact skip text");
        check(!FastPlayableRules.googleLabel(List.of(text("Open",0,0,100,20))),"No arbitrary CTA");
        var t=new AdExitRules.Target(FastPlayableRules.BUS_SKIP,120,104,709,1536,130);
        var gate=new AdExitRules.Gate();
        check(gate.observe(t)==AdExitRules.Gate.WAIT,"First fast header is not a tap");
        gate.forgetPending();
        check(gate.observe(t)==AdExitRules.Gate.WAIT && gate.observe(t)==AdExitRules.Gate.TAP,"Fresh matching second header permits one tap");
        check(gate.observe(t)==AdExitRules.Gate.BLOCKED,"One skip per episode");
        var play=text("Google Play",109,378,189,37);
        var bus=text("Bus Traffic Fever!",46,527,560,64);
        var install=text("Install",300,825,100,30);
        var details=text("Contains ads • In-app purchases",45,904,340,22);
        check(StoreExitRules.listing(List.of(play,bus,install,details),709,1536,true),"Exact bus listing with two details");
        check(!StoreExitRules.listing(List.of(play,bus,install),709,1536,true),"Insufficient store evidence");
        check(!StoreExitRules.listing(List.of(play,text("Random game",46,527,500,64),install,details),709,1536,true),"Unrelated Play listing denied");
        var session=new StoreExitRules.Session();session.arm(0,true);
        check(session.bus(),"Expected bus title pinned");
        check(!session.confirm(StoreExitRules.STORE,7,1000,true) && session.confirm(StoreExitRules.STORE,7,1600,true),"Two verified store scans");
        check(!session.confirm(StoreExitRules.STORE,7,2000,true),"One external close");
        int w=480,h=1040;int[] board=new int[w*h];Arrays.fill(board,0xcfd2dd);
        fill(board,w,h,25,145,454,333,0xf04400);
        fill(board,w,h,40,520,440,935,0x13b6ef);
        fill(board,w,h,0,350,w,480,0x81818b);
        // Six white outlined parking slots and repeated bright arrows.
        for(int k=0;k<6;k++) {
            int x=(int)((.16+k*.124)*w), y=365;
            fill(board,w,h,x,y,x+23,y+2,0xffffff);
            fill(board,w,h,x,y+44,x+23,y+46,0xffffff);
            fill(board,w,h,x,y,x+2,y+46,0xffffff);
            fill(board,w,h,x+21,y,x+23,y+46,0xffffff);
        }
        for(int y=530;y<930;y+=36) for(int x=45;x<435;x+=32) fill(board,w,h,x,y,x+8,y+10,0xffffff);
        check(FastPlayableRules.busBoard(board,w,h),"Corroborated bus playfield layout");
        Arrays.fill(board,0x55bbbb);
        check(!FastPlayableRules.busBoard(board,w,h),"Uniform grid is not a bus playable");
        var full=CaptureFrameRules.map(1440,3120,1440,3120,0,0,1440,3120);
        check(full!=null && full.st==0 && full.dt==0 && full.sb==3120,"Full capture unchanged");
        var partial=CaptureFrameRules.map(1440,3120,1440,2980,0,100,1440,3080);
        check(partial!=null && partial.st==70 && partial.sb==3050 && partial.dt==100 && partial.db==3080,"Centered app capture mapped to verified screen bounds");
        check(CaptureFrameRules.map(1440,3120,1440,2980,0,0,1440,3120)==null,"Unknown inset rejected");
        check(CaptureFrameRules.map(1440,3120,1440,2980,0,160,1440,3140)==null,"Offscreen destination rejected");
        System.out.println("Transient skip glyph, constrained bus recovery, one-use store lease and capture geometry tests passed.");
    }
}
