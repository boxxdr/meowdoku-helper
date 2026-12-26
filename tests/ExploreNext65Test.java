package com.meowdoku.helper;
import java.util.*;

public final class ExploreNext65Test {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static AdExitRules.Caption c(String s,int l,int t,int r,int b){return new AdExitRules.Caption(s,l,t,r,b,false,false);}
    public static void main(String[] args) {
        int w=1440,h=3120;
        var prompt=c("Ready to Explore?",532,1524,910,1572);
        var domain=c("pepto-bismol.ca",505,1598,936,1667);
        var cta=c("Visit Now",623,1791,844,1849);
        var next=c("Next →",1202,191,1352,220);
        var captions=List.of(prompt,domain,cta,next);
        var visual=new AdExitRules.Target(SkipNextRules.NEXT,1215.75f,207,w,h,32);
        check(ExploreNextRules.evidence(captions,w,h),"Reported commercial end card recognized");
        var target=ExploreNextRules.choose(captions,w,h,visual);
        check(target!=null && ExploreNextRules.NEXT.equals(target.label) && target.x==1277 && target.y==205.5f,"Only Next text center is actionable");
        check(ExploreNextRules.choose(captions,w,h,null)==null,"Reject OCR alone");
        check(ExploreNextRules.choose(List.of(domain,cta,next),w,h,visual)==null,"Missing prompt rejected");
        check(ExploreNextRules.choose(List.of(prompt,cta,next),w,h,visual)==null,"Missing domain rejected");
        check(ExploreNextRules.choose(List.of(prompt,domain,next),w,h,visual)==null,"Missing CTA rejected");
        check(ExploreNextRules.choose(List.of(prompt,domain,cta),w,h,visual)==null,"No verified Next text");
        check(ExploreNextRules.choose(List.of(next),w,h,visual)==null,"Normal game Next excluded");
        check(ExploreNextRules.choose(List.of(prompt,domain,cta,next,c("Next in 5",1120,110,1320,147)),w,h,visual)==null,"Countdown blocks target");
        check(ExploreNextRules.choose(captions,w,h,new AdExitRules.Target(SkipNextRules.NEXT,730,1820,w,h,32))==null,"Central CTA cannot be selected");
        check(ExploreNextRules.choose(captions,w,h,new AdExitRules.Target(SkipNextRules.NEXT,1215,207,720,h,32))==null,"Wrong capture geometry");
        var gate=new AdExitRules.Gate();
        check(gate.observe(target)==AdExitRules.Gate.WAIT,"First fresh frame");
        gate.forgetPending();
        check(gate.observe(target)==AdExitRules.Gate.WAIT,"Missing frame resets confirmation");
        check(gate.observe(target)==AdExitRules.Gate.TAP,"Second fresh frame confirms");
        check(gate.observe(target)==AdExitRules.Gate.WAIT && gate.observe(target)==AdExitRules.Gate.TAP,"One bounded retry");
        check(gate.observe(target)==AdExitRules.Gate.BLOCKED,"Unchanged ad not tapped indefinitely");
        System.out.println("Reported Explore commercial end card, negative controls, and fresh-frame confirmation checks passed.");
    }
}
