package com.meowdoku.helper;
import java.util.*;
public final class Diagnostics54Test {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static AdExitRules.Caption ax(String s,int l,int t,int r,int b,boolean click){
        return new AdExitRules.Caption(s,l,t,r,b,true,click);
    }
    static AdExitRules.Caption ocr(String s,int l,int t,int r,int b){
        return new AdExitRules.Caption(s,l,t,r,b,false,false);
    }
    public static void main(String[] args){
        int w=709,h=1536;
        var google=ax("Google Play",109,378,298,415,false);
        var close=ax("Close app details",630,363,684,420,true);
        var title=ax("Number Match - Number Games",46,526,538,660,false);
        var install=ax("Install Number Match - Number Games",45,817,665,892,true);
        var disclaimer=ax("Contains ads • In-app purchases",44,903,385,928,false);
        var details=List.of(google,title,install,disclaimer,close);
        var x=StoreExitRules.accessiblePanelClose(details,w,h);
        check(x!=null && x.label.equals("store-close") && x.x==657 && x.y==391.5f,"Number Match accessibility sheet, no screen image");
        check(StoreExitRules.accessiblePanelClose(List.of(google,title,install,disclaimer),w,h)==null,"No accessible X, never tap install");
        check(StoreExitRules.accessiblePanelClose(List.of(google,title,install,disclaimer,ax("Close",630,363,684,420,false)),w,h)==null,"Non-clickable close not sufficient");
        check(StoreExitRules.accessiblePanelClose(List.of(ocr("Google Play",109,378,298,415),title,install,disclaimer,close),w,h)==null,"Never authorize accessibility-only from stale OCR");
        check(StoreExitRules.accessiblePanelClose(List.of(ax("Google Play",109,50,298,91,false),title,install,disclaimer,close),w,h)==null,"Ordinary store screen excluded");
        check(StoreExitRules.accessiblePanelClose(List.of(google,title,install,close),w,h)==null,"Missing disclosure");
        var origin=new StoreExitRules.GameOrigin();
        origin.start();
        check(!origin.claimModal(StoreExitRules.STORE,7,true),"Must actually have been in Meowdoku first");
        origin.windowEvent(StoreExitRules.GAME);origin.observe(StoreExitRules.GAME,5,100);
        check(!origin.observe(StoreExitRules.STORE,7,7000),"Normal stale transition remains denied");
        check(!origin.claimModal(StoreExitRules.STORE,7,false),"Underlying Meowdoku not verified");
        check(origin.claimModal(StoreExitRules.STORE,7,true),"Proven underlying game recovers once after lease timeout");
        check(!origin.claimModal(StoreExitRules.STORE,7,true),"Cannot renew same modal");
        origin.windowEvent(StoreExitRules.GAME);origin.observe(StoreExitRules.GAME,5,9000);
        origin.windowEvent("com.android.launcher");
        check(!origin.claimModal(StoreExitRules.STORE,7,true),"Other app revokes even if game underneath");
        origin.windowEvent(StoreExitRules.GAME);origin.observe(StoreExitRules.GAME,5,10000);
        origin.consumeModal();
        check(!origin.claimModal(StoreExitRules.STORE,7,true),"Successful dismissal cannot renew");
        origin.windowEvent(StoreExitRules.GAME);origin.observe(StoreExitRules.GAME,5,12000);
        origin.observe("com.android.launcher",12,12100);
        check(!origin.claimModal(StoreExitRules.STORE,7,true),"Foreign root also revokes");
        var session=new StoreExitRules.Session();session.armManualPanel(10000,42);
        check(!session.confirmPanel(StoreExitRules.STORE,42,10100,x),"Require first accessible observation");
        check(session.confirmPanel(StoreExitRules.STORE,42,10450,x),"Second fresh matching observation confirms");
        check(!session.confirmPanel(StoreExitRules.STORE,42,10800,x),"One dismissal only");
        var watchdog=new StallWatchdog();
        check(!watchdog.tick(false,0,0),"Idle never captures");
        check(!watchdog.tick(true,0,100),"Start monitoring");
        check(!watchdog.tick(true,0,30099),"Wait full 30 seconds");
        check(watchdog.tick(true,0,30100),"Capture after 30 seconds");
        check(!watchdog.tick(true,0,100000),"No repeated reports on same stall");
        watchdog.progress(1,100010);
        check(!watchdog.tick(true,1,120000),"Progress resets watchdog");
        check(watchdog.tick(true,1,130010),"Second incident after verified progress");
        check(!watchdog.tick(true,2,131000),"Completed level count resets");
        check(!watchdog.tick(false,2,200000),"Stopped helper never captures");
        check(!watchdog.tick(true,0,210000),"New run resets watchdog");
        check(watchdog.tick(true,0,240000),"New run can record a stall");
        check(StallWatchdog.RETAIN==5,"Bounded report retention");
        System.out.println("Number Match accessibility-only dismissal, direct modal provenance, one-use authorization and diagnostic watchdog checks passed.");
    }
}
