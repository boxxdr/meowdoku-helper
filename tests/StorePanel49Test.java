package com.meowdoku.helper;
import java.util.*;
public final class StorePanel49Test {
    static AdExitRules.Caption text(String s,int l,int t,int r,int b) {
        return new AdExitRules.Caption(s,l,t,r,b,false,false);
    }
    static void check(boolean ok,String msg) { if(!ok) throw new AssertionError(msg); }
    public static void main(String[] args) {
        int w=709,h=1536;
        var x=new AdExitRules.Target("x",657,392,w,h,20);
        var header=text("Google Play",109,378,298,415);
        var title=text("Fruit Merge™: Match",49,527,636,591);
        var review=text("322K reviews",156,755,293,772);
        var disclosure=text("Contains ads + In-app purchases",45,904,385,926);
        var about=text("About this game",45,1325,297,1358);
        var install=text("Install",317,845,393,869);
        var captions=List.of(header,title,review,disclosure,about);
        var close=StoreExitRules.panelClose(captions,w,h,x);
        check(close!=null && close.label.equals("store-close") && close.x==657,"Reported panel, even if OCR misses Install");
        check(StoreExitRules.panelClose(List.of(header,title,install,disclosure),w,h,x)!=null,"Install is evidence only");
        check(StoreExitRules.panelClose(List.of(header,title,review,about),w,h,x)==null,"Listing disclosure required");
        check(StoreExitRules.panelClose(List.of(header,title,review,disclosure),w,h,x)==null,"Install or review and about required");
        check(StoreExitRules.panelClose(captions,w,h,null)==null,"Absent close cannot authorize Back");
        check(StoreExitRules.panelClose(List.of(text("Google Play",109,80,298,118),title,review,disclosure,about),w,h,x)==null,"Full store page with top header rejected");
        check(StoreExitRules.panelClose(captions,w,h,new AdExitRules.Target("x",560,392,w,h,20))==null,"Search icon region rejected");
        var accessible=new AdExitRules.Caption("Close",635,370,680,414,true,true);
        var withClose=new ArrayList<AdExitRules.Caption>(captions);withClose.add(accessible);
        check(StoreExitRules.panelClose(withClose,w,h,null)!=null,"Accessible close corroborated with listing layout");
        var session=new StoreExitRules.Session();
        check(!session.confirmPanel(StoreExitRules.STORE,12,0,close),"No unsolicited store action");
        session.armPanel(0);
        check(!session.observe(StoreExitRules.GAME,100),"Wait for Play panel to arrive");
        check(!session.confirmPanel(StoreExitRules.STORE,12,800,close),"First panel observation");
        check(!session.confirmPanel(StoreExitRules.STORE,12,900,null),"Intervening uncertain screen resets");
        check(!session.confirmPanel(StoreExitRules.STORE,12,1000,close),"One fresh recognition");
        check(session.confirmPanel(StoreExitRules.STORE,12,1200,close),"Two matching fresh observations");
        check(!session.confirmPanel(StoreExitRules.STORE,12,1500,close),"Single use");
        session.armPanel(2000);
        check(!session.observe("com.android.chrome",2200),"Foreign app invalidates lease");
        check(!session.confirmPanel(StoreExitRules.STORE,12,2300,close),"No reacquisition on other app");
        session.armManualPanel(3000,15);
        check(!session.confirmPanel(StoreExitRules.STORE,16,3200,close),"Explicit consent is bound to original window");
        session.armManualPanel(4000,15);
        check(!session.confirmPanel(StoreExitRules.STORE,15,4200,close),"Manual request still requires first frame");
        check(session.confirmPanel(StoreExitRules.STORE,15,4500,close),"Manual request may close exactly once");
        session.armManualPanel(5000,15);
        check(!session.confirmPanel(StoreExitRules.STORE,15,27000,close),"Expired manual lease cannot act");
        System.out.println("Generic Play ad sheets: actual Fruit Merge layout, safe close, consent, window isolation and expiry passed.");
    }
}
