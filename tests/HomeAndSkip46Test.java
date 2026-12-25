package com.meowdoku.helper;
import java.util.Arrays;
import java.util.List;
public final class HomeAndSkip46Test {
    private static AdExitRules.Caption text(String s,int x,int y,int w,int h) {
        return new AdExitRules.Caption(s,x,y,x+w,y+h,false,false);
    }
    private static void check(boolean b,String msg) { if(!b) throw new AssertionError(msg); }
    private static void disk(int[] a,int w,int h,int cx,int cy,int r,int color) {
        for(int y=cy-r;y<=cy+r;y++) for(int x=cx-r;x<=cx+r;x++)
            if(x>=0 && x<w && y>=0 && y<h && (x-cx)*(x-cx)+(y-cy)*(y-cy)<=r*r) a[y*w+x]=color;
    }
    private static void line(int[] a,int w,int h,int x1,int y1,int x2,int y2,int color) {
        int steps=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));
        for(int i=0;i<=steps;i++) {
            float t=steps==0?0:i/(float)steps;
            disk(a,w,h,Math.round(x1+(x2-x1)*t),Math.round(y1+(y2-y1)*t),1,color);
        }
    }
    private static int[] skipGlyph(int w,int h,boolean triangle) {
        int[] a=new int[w*h];Arrays.fill(a,160);
        int x=436,y=87;
        disk(a,w,h,x,y,15,246);
        line(a,w,h,x-6,y-5,x-6,y+5,36);
        if(triangle) { line(a,w,h,x-6,y-5,x+2,y,36); line(a,w,h,x+2,y,x-6,y+5,36); }
        line(a,w,h,x+7,y-6,x+7,y+6,36);
        return a;
    }
    public static void main(String[] args) {
        int w=709,h=1536;
        // Text coordinates from the supplied home screenshot, including split
        // OCR words. The level number is not hardcoded.
        var level=text("Level 675",232,1163,247,39);
        var daily=text("Daily Challenge",193,1313,323,39);
        var home=HomeScreenRules.choose(List.of(level,daily),w,h);
        check(HomeScreenRules.isHome(home) && HomeScreenRules.level(home).equals("675"),"Recognize actual home menu");
        check(Math.abs(home.x-355)<3 && Math.abs(home.y-1183)<3,"Tap real level button, not Daily");
        check(HomeScreenRules.choose(List.of(level),w,h)==null,"Level text alone insufficient");
        check(HomeScreenRules.choose(List.of(daily),w,h)==null,"Daily alone insufficient");
        check(HomeScreenRules.choose(List.of(level,text("Daily Challenge",193,500,323,39)),w,h)==null,"Wrong layout denied");
        var split=HomeScreenRules.choose(List.of(text("Level",232,1163,129,39),
            text("675",391,1164,88,38),text("Daily",193,1313,103,39),text("Challenge",310,1313,206,39)),w,h);
        check(HomeScreenRules.isHome(split) && split.same(home),"OCR split words are supported");
        var different=HomeScreenRules.choose(List.of(text("Level 9999",225,1163,260,39),daily),w,h);
        check(HomeScreenRules.level(different).equals("9999"),"Different levels supported");
        check(!different.same(home),"Different level invalidates earlier observation");
        var gate=new AdExitRules.Gate();
        check(gate.observe(home)==AdExitRules.Gate.WAIT && gate.observe(split)==AdExitRules.Gate.TAP,"Two fresh home observations");

        int sw=480,sh=1040;
        var visual=SkipNextRules.findNext(skipGlyph(sw,sh,true),sw,sh,w,h);
        check(visual!=null && Math.abs(visual.x-644)<9 && Math.abs(visual.y-129)<9,"Triangle and vertical bar located");
        check(SkipNextRules.findNext(skipGlyph(sw,sh,false),sw,sh,w,h)==null,"Pause icon rejected");
        int[] blank=new int[sw*sh];Arrays.fill(blank,240);
        check(SkipNextRules.findNext(blank,sw,sh,w,h)==null,"Plain bright region rejected");
        int[] rgb=new int[sw*sh];Arrays.fill(rgb,0xaaaaaa);
        for(int y=44;y<=63;y++) for(int x=1;x<=21;x++) rgb[y*sw+x]=0xffffff;
        line(rgb,sw,sh,4,47,4,60,0x13a9c9);
        line(rgb,sw,sh,4,47,17,53,0x13a9c9);
        line(rgb,sw,sh,17,53,4,60,0x13a9c9);
        check(SkipNextRules.adChoices(rgb,sw,sh),"Small cyan triangle corroborates advertising");
        var open=text("Open",102,1446,67,26);
        check(SkipNextRules.choose(List.of(open),w,h,true,visual)==visual,"AdChoices + bottom Open authorizes only real skip glyph");
        check(SkipNextRules.choose(List.of(open),w,h,false,visual)==null,"Open alone insufficient");
        check(SkipNextRules.choose(List.of(),w,h,true,visual)==null,"Logo alone insufficient");
        check(SkipNextRules.choose(List.of(open,text("Skip in 5",570,100,100,25)),w,h,true,visual)==null,"Countdown forbids early skip");
        check(SkipNextRules.choose(List.of(open),w,h,true,null)==null,"Open CTA is never clicked");
        gate.reset();
        check(gate.observe(visual)==AdExitRules.Gate.WAIT && gate.observe(visual)==AdExitRules.Gate.TAP,"Two independent next glyph observations");
        System.out.println("Home menu, variable level OCR, skip-next shape, independent ad evidence and safe confirmation passed.");
    }
}
