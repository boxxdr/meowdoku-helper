package com.meowdoku.helper;

import java.util.Arrays;
import java.util.List;

public final class AdEscape43Test {
    private static AdExitRules.Caption text(String s,int x,int y,int w,int h) {
        return new AdExitRules.Caption(s,x,y,x+w,y+h,false,false);
    }
    private static void check(boolean test,String msg) { if(!test) throw new AssertionError(msg); }
    public static void main(String[] args) {
        int w=709,h=1536;
        // OCR positions from the reported playable-ad end card.
        AdExitRules.Caption get=text("GET",316,968,77,32);
        AdExitRules.Caption interested=text("Interested",156,1265,132,22);
        AdExitRules.Caption notInterested=text("Not interested",439,1265,186,23);
        AdExitRules.Caption merged=text("v Interested Xx Not interested",115,1265,510,23);
        AdExitRules.Target cross=new AdExitRules.Target("x",651.4f,112.2f,w,h,20);
        check(AdExitRules.hasEvidence(List.of(interested,notInterested),w,h),"Feedback pair identifies ad without GET");
        check(AdExitRules.hasEvidence(List.of(merged),w,h),"Merged OCR feedback line identifies ad");
        check(AdExitRules.choose(List.of(merged),w,h,cross)==cross,"Choose verified upper-right X");
        check(AdExitRules.choose(List.of(get,interested,notInterested),w,h,cross)==cross,"Choose X not GET or feedback");
        check(AdExitRules.choose(List.of(get,interested,notInterested),w,h,null)==null,"Feedback buttons are never exit targets");
        check(!AdExitRules.hasEvidence(List.of(get),w,h),"GET alone does not prove ad");
        check(!AdExitRules.hasEvidence(List.of(notInterested),w,h),"Negative feedback alone does not prove ad");
        check(!AdExitRules.hasEvidence(List.of(text("Interested",100,300,100,26),text("Not interested",420,300,180,26)),w,h),"Feedback must be in the end-card area");
        AdExitRules.Caption timer=text("Skip ad in 5",580,99,120,20);
        check(AdExitRules.hasEvidence(List.of(timer),w,h),"An explicit ad countdown keeps the recovery active");
        check(AdExitRules.choose(List.of(timer,merged),w,h,cross)==null,"Positive countdown postpones taps");
        check(AdExitRules.choose(List.of(text("Skip ad in 0",580,99,120,20),merged),w,h,cross)==cross,"Expired timer no longer blocks actual X");
        check(AdExitRules.choose(List.of(text("Temu",300,550,109,41),text("Shop now",285,1100,139,34)),w,h,cross)==cross,"Retail card with corroborating CTA");
        check(AdExitRules.choose(List.of(text("Temu",300,550,109,41)),w,h,cross)==null,"Brand name alone isn't ad evidence");
        AdExitRules.Gate gate=new AdExitRules.Gate();
        check(gate.observe(cross)==AdExitRules.Gate.WAIT,"Observe X first");
        gate.forgetPending(); // countdown / no button in a subsequent capture
        check(gate.observe(cross)==AdExitRules.Gate.WAIT,"Wait clears previously seen X");
        check(gate.observe(cross)==AdExitRules.Gate.TAP,"Two fresh matching captures permit close");
        System.out.println("Playable ad evidence, actual X selection, countdown and no-feedback-taps tests passed.");
    }
}
