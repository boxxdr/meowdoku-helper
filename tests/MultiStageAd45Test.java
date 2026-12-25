package com.meowdoku.helper;
import java.util.List;
public final class MultiStageAd45Test {
    static AdExitRules.Caption text(String s,int x,int y,int w,int h) {
        return new AdExitRules.Caption(s,x,y,x+w,y+h,false,false);
    }
    static void check(boolean condition,String message) {
        if(!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        int w=709,h=1536;
        var order=text("To-Go Order",280,283,138,46);
        var next=text("NEXT",558,300,89,27);
        var reveal=PlayableAdFlow.action(List.of(order,next),w,h);
        check(reveal!=null && PlayableAdFlow.REVEAL.equals(reveal.label),"Stage 1 reveals playable only once");
        check(reveal.x==w*.5f && reveal.y==h*.65f,"Neutral center tray tap");
        // Actual OCR from screenshot 2: it recognized TorGo and >I Google Play.
        var order2=text("TorGo Order",280,288,138,36);
        var skipLabel=text(">I Google Play",42,97,141,19);
        var skip=PlayableAdFlow.action(List.of(order2,next,skipLabel),w,h);
        check(skip!=null && PlayableAdFlow.SKIP.equals(skip.label),"Stage 2 exact playable + upper-left skip");
        check(skip.x<.3f*w && skip.y<.15f*h,"Only top-left skip target");
        check(PlayableAdFlow.action(List.of(skipLabel),w,h)==null,"Generic Google Play never tapped");
        check(PlayableAdFlow.action(List.of(order,next,text("Skip in 5",570,100,100,24)),w,h)==null,"Countdown guards stage actions");
        check(PlayableAdFlow.action(List.of(order,next,text("Tasty Travels: Merge Game",60,829,600,48)),w,h)==null,"End card is not playable even with visible underlying text");
        check(PlayableAdFlow.action(List.of(order,next,text("Not interested",410,1270,230,35)),w,h)==null,"Feedback is never an action");
        AdExitRules.Gate gate=new AdExitRules.Gate();
        check(gate.observe(reveal)==AdExitRules.Gate.WAIT,"Require first reveal frame");
        check(gate.observe(reveal)==AdExitRules.Gate.TAP,"Require second matching reveal frame");
        check(gate.observe(reveal)==AdExitRules.Gate.BLOCKED,"Reveal once only");
        check(gate.observe(skip)==AdExitRules.Gate.WAIT,"Require first skip frame");
        check(gate.observe(skip)==AdExitRules.Gate.TAP,"Require matching skip frame");
        check(gate.observe(skip)==AdExitRules.Gate.BLOCKED,"Skip once only");
        // Screenshot 3's OCR splits the title and misses the Install label.
        var header=text("Google Play",109,378,189,37);
        var publisher=text("Century Games PTE. LTD.",46,477,347,28);
        var title=text("Tasty Travels: Merge",46,527,599,64);
        var game=text("Game",47,609,180,51);
        var details=text("Contains ads + In-app purchases",45,904,340,22);
        check(StoreExitRules.listing(List.of(header,publisher,title,game,details),w,h),"Verify expected Play listing from actual OCR");
        check(!StoreExitRules.listing(List.of(header,publisher,text("Different Game",46,527,500,64),details),w,h),"Wrong listing denied");
        check(!StoreExitRules.listing(List.of(header,title,game,details),w,h),"Missing publisher denied");
        check(!StoreExitRules.listing(List.of(header,publisher,title,details),w,h),"Partial title alone denied");
        StoreExitRules.Session session=new StoreExitRules.Session();
        check(!session.confirm(StoreExitRules.STORE,10,0,true),"No unsolicited store close without helper skip");
        session.arm(0);
        check(!session.observe(StoreExitRules.GAME,100),"Game is not an external close target");
        check(!session.confirm(StoreExitRules.STORE,10,1500,true),"First matching store scan insufficient");
        check(session.confirm(StoreExitRules.STORE,10,2200,true),"Second matching store scan allows one dismissal");
        check(!session.confirm(StoreExitRules.STORE,10,3000,true),"Lease is consumed, no repeated Back");
        session.arm(4000);
        check(!session.observe("com.facebook.katana",4500),"Foreign app revokes");
        check(!session.confirm(StoreExitRules.STORE,10,5000,true),"Returning to Play cannot rearm");
        session.arm(10000);
        check(!session.confirm(StoreExitRules.STORE,10,18000,true),"Late arrival expires");
        session.arm(20000);
        check(!session.confirm(StoreExitRules.STORE,10,21000,true),"First window observation");
        check(!session.confirm(StoreExitRules.STORE,11,22000,true),"Changing Play windows revokes");
        check(!session.confirm(StoreExitRules.STORE,11,23000,true),"No rearm after changing window");
        session.arm(30000);
        check(!session.confirm(StoreExitRules.STORE,10,31000,true),"First observation");
        check(!session.confirm(StoreExitRules.STORE,10,52000,true),"Absolute timeout");
        session.arm(60000);
        check(!session.confirm(StoreExitRules.STORE,10,61000,false),"Wrong listing denied");
        check(!session.confirm(StoreExitRules.STORE,10,62000,true),"Fresh first confirmation");
        check(!session.observe(StoreExitRules.GAME,63000),"Return to game revokes");
        check(!session.confirm(StoreExitRules.STORE,10,64000,true),"Cannot reuse old lease");
        // End card screenshot 4 retains existing two-frame close rules.
        var x=new AdExitRules.Target("x",651,112,w,h,20);
        var feedback=text("v Interested Xx Not interested",115,1265,510,23);
        check(AdExitRules.choose(List.of(feedback),w,h,x)==x,"Final real X is selected; never GET or feedback");
        System.out.println("Four-stage playable recovery, exact listing, expiry, window switch and one-use external close tests passed.");
    }
}
