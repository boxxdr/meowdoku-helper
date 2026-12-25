package com.meowdoku.helper;
import java.util.*;

public final class CornerAd57Test {
    static final int W=1440,H=3120;
    static void check(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
    static AdExitRules.Caption text(String s,int l,int t,int r,int b) {
        return new AdExitRules.Caption(s,l,t,r,b,false,false);
    }
    static AdExitRules.Target cross(float x,float y) {
        return new AdExitRules.Target("x",x,y,W,H,20);
    }
    public static void main(String[] args) {
        // Exact recognition geometry from the reported v0.56 diagnostic.
        var ad=text("Ad",42,45,79,71);
        var x=text("X",1291,110,1330,148);
        var axAd=new AdExitRules.Caption("Ad",31,31,92,84,true,false);
        var cta=new AdExitRules.Caption("Shop What's New",1020,2901,1395,3036,true,true);
        var visual=cross(1308,129);
        var captions=List.of(ad,x,axAd,cta,text("A new drop of winter styles.",393,2774,1083,2835));
        check(!AdExitRules.hasEvidence(captions,W,H),"The new rule does not relax general ad evidence");
        var chosen=AdExitRules.choose(captions,W,H,visual);
        check(chosen!=null && chosen.label.equals("x") && chosen.x==1308 && chosen.y==129 &&
            chosen.priority==85,"Reported end card chooses actual visual X, not the CTA");
        check(AdExitRules.cornerAdCross(List.of(axAd,x),W,H,visual)!=null,"Accessibility badge is accepted");
        check(AdExitRules.cornerAdCross(List.of(ad,x),W,H,visual)!=null,"OCR badge is accepted with matching X");
        check(AdExitRules.choose(List.of(ad,x),W,H,null)==null,"Text only cannot tap");
        check(AdExitRules.choose(List.of(ad),W,H,visual)==null,"Visual X without corroborating text cannot tap");
        check(AdExitRules.choose(List.of(x,cta),W,H,visual)==null,"X and a shop button without badge cannot tap");
        check(AdExitRules.choose(List.of(text("Ad",42,1300,79,1326),x),W,H,visual)==null,"Interior Ad text is not a badge");
        check(AdExitRules.choose(List.of(text("Ad",1280,45,1320,71),x),W,H,visual)==null,"Badge must oppose the X");
        check(AdExitRules.choose(List.of(ad,text("X",1000,110,1039,148)),W,H,visual)==null,"Mismatched text/visual position rejected");
        check(AdExitRules.choose(List.of(ad,x,text("Close in 5",950,190,1130,245)),W,H,visual)==null,"Countdown prevents dismissal");
        check(AdExitRules.cornerAdCross(captions,W,H,new AdExitRules.Target("x",1308,129,1080,H,20))==null,
            "Stale frame dimensions rejected");
        var mirrored=List.of(text("Ad",1361,45,1398,71),text("X",110,110,149,148));
        check(AdExitRules.cornerAdCross(mirrored,W,H,cross(129,129))!=null,"Mirrored layout supported");
        var gate=new AdExitRules.Gate();
        check(gate.observe(chosen)==AdExitRules.Gate.WAIT,"First frame cannot tap");
        check(gate.observe(AdExitRules.choose(captions,W,H,cross(1309,130)))==AdExitRules.Gate.TAP,
            "Second fresh matching frame confirms close");
        check(gate.observe(chosen)==AdExitRules.Gate.WAIT && gate.observe(chosen)==AdExitRules.Gate.TAP &&
            gate.observe(chosen)==AdExitRules.Gate.BLOCKED,"Existing unchanged-target retry cap preserved");
        check(AdExitRules.cornerAdDiagnostic(captions,W,H,visual).contains("matching"),"Diagnostic explains approval");
        check(AdExitRules.cornerAdDiagnostic(captions,W,H,null).contains("no visual X"),"Diagnostic explains rejection");
        System.out.println("Corner ad v0.57: exact report, opposite corners, visual/OCR corroboration, countdown, frame geometry and gate tests passed.");
    }
}
