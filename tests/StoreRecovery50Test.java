package com.meowdoku.helper;
import java.util.*;
public final class StoreRecovery50Test {
    static void check(boolean ok,String msg) { if(!ok) throw new AssertionError(msg); }
    static AdExitRules.Caption text(String s,int l,int t,int r,int b) {
        return new AdExitRules.Caption(s,l,t,r,b,false,false);
    }
    public static void main(String[] args) {
        int w=709,h=1536;
        var x=new AdExitRules.Target("x",657,393,w,h,20);
        var header=text("Google Play",109,378,298,415);
        var title=text("Gossip Harbor®:",47,526,528,590);
        var reviews=text("694K reviews",156,755,294,777);
        var rating=text("Everyone",341,756,436,777);
        var size=text("171 MB",510,756,580,773);
        var count=text("100M+",627,716,708,737);
        var disclosure=text("Contains ads + In-app purchases",45,904,385,926);
        var pc=text("Also play this game on PC with Google Play",104,980,603,1006);
        var close=StoreExitRules.panelClose(List.of(header,title,reviews,rating,size,count,disclosure,pc),w,h,x);
        check(close!=null && close.x==657 && close.y==393,"Actual Gossip Harbor panel, Install OCR omitted");
        check(StoreExitRules.panelClose(List.of(header,title,reviews,disclosure,pc),w,h,x)!=null,"PC promotion replaces About");
        check(StoreExitRules.panelClose(List.of(header,title,reviews,rating,size,disclosure),w,h,x)!=null,"Aligned listing metadata replaces Install");
        check(StoreExitRules.panelClose(List.of(header,title,reviews,rating,disclosure),w,h,x)==null,"One metric is insufficient");
        check(StoreExitRules.panelClose(List.of(header,title,reviews,text("Everyone",341,620,436,641),size,disclosure),w,h,x)==null,"Misaligned metrics rejected");
        check(StoreExitRules.panelClose(List.of(header,title,reviews,rating,size),w,h,x)==null,"Disclosure still required");
        check(StoreExitRules.panelClose(List.of(header,title,reviews,rating,size,disclosure),w,h,null)==null,"A real X still required");
        check(StoreExitRules.panelClose(List.of(text("Google Play",109,50,298,91),title,reviews,rating,size,disclosure),w,h,x)==null,"Ordinary top-header store page rejected");
        var origin=new StoreExitRules.GameOrigin();
        check(!origin.observe(StoreExitRules.GAME,5,100),"No active continuous solver");
        check(!origin.observe(StoreExitRules.STORE,7,200),"Unsolicited Store not eligible");
        origin.start();
        check(!origin.observe(StoreExitRules.STORE,7,300),"Starting outside game does not grant access");
        origin.windowEvent(StoreExitRules.GAME);
        check(!origin.observe(StoreExitRules.GAME,5,400),"Fresh game foreground only");
        check(origin.observe(StoreExitRules.STORE,7,800),"Direct fresh transition allowed");
        check(!origin.observe(StoreExitRules.STORE,7,900),"Unchanged Play window never regrants");
        origin.windowEvent(StoreExitRules.GAME);
        origin.observe(StoreExitRules.GAME,5,1000);
        origin.windowEvent("com.android.launcher");
        check(!origin.observe(StoreExitRules.GAME,5,1001),"Stale game root after foreign event cannot rearm");
        check(!origin.observe(StoreExitRules.STORE,7,1100),"Other app revokes direct origin");
        origin.windowEvent(StoreExitRules.GAME);
        origin.observe(StoreExitRules.GAME,5,2000);
        check(!origin.observe(StoreExitRules.STORE,7,8000),"Stale game observation expires");
        origin.windowEvent(StoreExitRules.GAME);
        origin.observe(StoreExitRules.GAME,5,9000);
        origin.stop();
        check(!origin.observe(StoreExitRules.STORE,7,9100),"Stop revokes automatic recovery");
        var session=new StoreExitRules.Session();
        session.armManualPanel(10000,42);
        check(session.observeWindow(StoreExitRules.STORE,42,10200),"Bind exact arriving window");
        check(!session.observeWindow(StoreExitRules.STORE,43,10300),"Different Play window revokes lease before capture");
        check(!session.confirmPanel(StoreExitRules.STORE,42,10400,close),"No reuse after window change");
        session.armManualPanel(11000,42);
        check(!session.confirmPanel(StoreExitRules.STORE,42,11200,close),"First fresh verified frame");
        check(session.confirmPanel(StoreExitRules.STORE,42,11500,close),"Second matching frame can dismiss");
        check(!session.confirmPanel(StoreExitRules.STORE,42,12000,close),"Lease consumed");
        System.out.println("General Play panel metadata, PC promo, direct game-to-Play provenance, window revocation and single-use dismissal passed.");
    }
}
