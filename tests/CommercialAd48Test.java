package com.meowdoku.helper;
import java.util.*;
public final class CommercialAd48Test {
    static void check(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
    static AdExitRules.Caption text(String s,int l,int t,int r,int b) {
        return new AdExitRules.Caption(s,l,t,r,b,false,false);
    }
    static int[] triangle(int w,int h,int x,int y) {
        int[] rgb=new int[w*h];Arrays.fill(rgb,0x333339);
        for(int yy=y;yy<y+20;yy++) for(int xx=x;xx<x+20;xx++) rgb[yy*w+xx]=0xffffff;
        for(int yy=0;yy<14;yy++) for(int xx=0;xx<14;xx++) {
            if(xx<=1 || Math.abs(xx-(13-2*Math.abs(yy-6.5)))<1.4)
                rgb[(y+3+yy)*w+x+3+xx]=0x13a9c9;
        }
        return rgb;
    }
    public static void main(String[] args) {
        int w=709,h=1536;
        var cross=new AdExitRules.Target("x",678,115,w,h,20);
        var footer=List.of(text("Fast Internet, Simple Pricing",49,1237,661,1285),
            text("oxio.ca",298,1356,411,1377),text("Sign Up",302,1448,406,1475));
        check(SkipNextRules.footerCross(footer,w,h,true,cross)==cross,"Reported commercial ad closes");
        check(SkipNextRules.footerCross(List.of(footer.get(1)),w,h,true,cross)==cross,"Centered domain with logo works if CTA OCR missed");
        check(SkipNextRules.footerCross(List.of(footer.get(2)),w,h,true,cross)==cross,"Sign Up with logo works if domain missed");
        check(SkipNextRules.evidence(footer,w,h,true),"Commercial footer recognized in recovery mode");
        check(SkipNextRules.footerCross(footer,w,h,false,cross)==null,"No logo: generic sign-up and domain cannot authorize X");
        check(SkipNextRules.footerCross(footer,w,h,true,null)==null,"Never click a website or Sign Up");
        check(SkipNextRules.footerCross(List.of(),w,h,true,cross)==null,"Logo alone cannot authorize X");
        check(SkipNextRules.footerCross(List.of(text("example.com",1,1498,80,1518)),w,h,true,cross)==null,"Small off-center banner domain rejected");
        check(SkipNextRules.footerCross(List.of(text("you@example.com",280,1356,429,1377)),w,h,true,cross)==null,"Email address rejected");
        check(SkipNextRules.footerCross(List.of(text("Sign Up",302,400,406,427)),w,h,true,cross)==null,"Non-footer CTA rejected");
        check(SkipNextRules.footerCross(List.of(footer.get(2),text("Close in 5",570,95,680,115)),w,h,true,cross)==null,"Countdown blocks dismissal");
        int sw=480,sh=1040;
        for(int x:new int[]{2,sw-22}) for(int y:new int[]{50,sh-22})
            check(SkipNextRules.adChoices(triangle(sw,sh,x,y),sw,sh),"AdChoices at "+x+","+y);
        int[] cyan=new int[sw*sh];Arrays.fill(cyan,0xffffff);
        for(int y=sh-18;y<sh-5;y++) for(int x=3;x<17;x++) cyan[y*sw+x]=0x13a9c9;
        check(!SkipNextRules.adChoices(cyan,sw,sh),"Cyan square is not AdChoices");
        check(!SkipNextRules.adChoices(triangle(sw,sh,sw/2,sh/2),sw,sh),"Center artwork isn't a corner ad mark");
        var gate=new AdExitRules.Gate();
        check(gate.observe(cross)==AdExitRules.Gate.WAIT && gate.observe(cross)==AdExitRules.Gate.TAP,"Two fresh X detections");
        System.out.println("Commercial ad: four-corner AdChoices, footer domain/CTA, countdown and two-frame close checks passed.");
    }
}
