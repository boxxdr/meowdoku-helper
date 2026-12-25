package com.meowdoku.helper;
import java.util.List;
public final class AdRecovery44Test {
    static AdExitRules.Caption text(String s,int x,int y,int w,int h) {
        return new AdExitRules.Caption(s,x,y,x+w,y+h,false,false);
    }
    static void check(boolean condition,String message) {
        if(!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        // Text locations from the Tasty Travels playable screenshot.
        int w=709,h=1536;
        var orders=text("To-Go Order",285,280,143,32);
        var next=text("NEXT",555,298,84,30);
        var total=text("Total 500",295,466,139,21);
        var logo=text("Tasty Travels",28,1440,147,65);
        var cues=List.of(orders,next,total);
        check(AdExitRules.playableEvidence(cues,w,h),"Playable recognized even if branding OCR fails");
        // Actual screenshot OCR returned To-Go Order and NEXT but missed
        // both the tiny Total label and the stylized logo.
        check(AdExitRules.playableEvidence(List.of(text("To-Go Order",280,283,138,46),text("NEXT",558,300,89,27)),w,h),"Actual large headings and layout suffice");
        check(!AdExitRules.playableEvidence(List.of(orders,text("NEXT",40,750,89,27)),w,h),"Unrelated NEXT does not qualify");

        check(AdExitRules.backEligible(cues,w,h),"Corroborated playable eligible for Back");
        check(AdExitRules.playableEvidence(List.of(orders,logo),w,h),"Order + branding recognized");
        check(!AdExitRules.playableEvidence(List.of(next,total),w,h),"Ordinary next/total not enough");
        check(!AdExitRules.playableEvidence(List.of(orders),w,h),"Single receipt not enough");
        var decorativeX=new AdExitRules.Target("x",650,112,w,h,20);
        check(AdExitRules.choose(cues,w,h,decorativeX)==null,"Never click decorative X based on gameplay evidence alone");
        check(!AdExitRules.backEligible(List.of(text("Install",308,1450,100,35)),w,h),"Banner does not authorize Back");
        check(!AdExitRules.backEligible(List.of(text("Google Play",200,700,225,40)),w,h),"Store text alone does not authorize Back");
        check(AdExitRules.backEligible(List.of(text("Google Play",200,700,225,40),text("Install",294,950,120,34)),w,h),"Corroborated full-screen store card");
        var policy=new AdBackRecovery();
        check(!policy.observe(0,true,false,false),"Start ad clock");
        check(!policy.observe(29999,true,false,false),"No early Back");
        check(policy.observe(30000,true,false,false),"One Back after 30 seconds");
        check(!policy.observe(65000,true,false,false),"No repeated Back");
        policy.interrupt();
        check(!policy.observe(90000,true,false,false),"Unknown frames must not rearm used Back");
        policy.reset();
        check(!policy.observe(100000,true,false,false),"New ad clock");
        check(!policy.observe(140000,true,true,false),"Never Back during countdown");
        check(!policy.observe(141000,true,false,false),"Restart clock after countdown");
        check(!policy.observe(171000,true,false,true),"Prefer detected close");
        check(!policy.observe(172000,false,false,false),"Unrecognized screen resets clock");
        check(!policy.observe(220000,true,false,false),"Fresh evidence required");
        check(policy.observe(250000,true,false,false),"Back re-enabled after new confirmed waiting period");
        System.out.println("Playable classification, banner exclusion, countdown, and guarded Back tests passed.");
    }
}
