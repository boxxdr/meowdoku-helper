package com.meowdoku.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class AdExitRulesTest {
    private static void check(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
    }
    private static AdExitRules.Caption text(String s,int x,int y,int w,int h) {
        return new AdExitRules.Caption(s,x,y,x+w,y+h,false,false);
    }
    private static AdExitRules.Target choose(AdExitRules.Caption... captions) {
        return AdExitRules.choose(Arrays.asList(captions),709,1536,null);
    }
    public static void main(String[] args) {
        // OCR line positions measured from the reported full-screen ad (709x1536).
        AdExitRules.Caption close=text("Close",50,98,63,20);
        AdExitRules.Caption google=text("Google Play",308,866,139,27);
        AdExitRules.Caption install=text("Install",318,1017,73,23);
        AdExitRules.Target first=choose(close,google,install);
        check(first!=null && first.label.equals("close") && first.x>50 && first.x<113 &&
            first.y>98 && first.y<118,"Find the reported top-left Close button");
        check(choose(install,google)==null,"Do not click Install");
        check(choose(close)==null,"Do not click generic Close without ad evidence");
        check(choose(text("Skip ad in 5",580,98,96,22),install)==null,"Do not tap a countdown");
        check(choose(text("Close",300,650,95,25),google)==null,"Do not tap ambiguous center text");
        check(choose(text("Close ad",580,90,100,24))!=null,"Explicit ad close label");
        check(choose(text("No Thanks",305,1300,90,25),google)!=null,"Explicit bottom dismiss");
        AdExitRules.Caption accessible=new AdExitRules.Caption("Close ad",586,85,680,140,true,true);
        check(choose(close,install,accessible).priority>first.priority,"Prefer an accessible close control");
        check(choose(new AdExitRules.Caption("Close",15,80,145,135,true,false),google)==null,
            "Ignore non-clickable accessibility labels");

        int w=360,h=780,cx=327,cy=65,r=6;
        int[] pixels=new int[w*h]; Arrays.fill(pixels,230);
        for(int j=-r;j<=r;j++) for(int i=-r;i<=r;i++)
            if(Math.abs(i-j)<=1 || Math.abs(i+j)<=1) pixels[(cy+j)*w+cx+i]=20;
        AdExitRules.Target x=AdExitRules.findCross(pixels,w,h,709,1536);
        check(x!=null && Math.abs(x.x-cx*709f/w)<18 && Math.abs(x.y-cy*1536f/h)<18,"Find a high-contrast X");
        check(AdExitRules.choose(List.of(),709,1536,x)==null,"Never use an X without ad evidence");
        check(AdExitRules.choose(List.of(install),709,1536,x)!=null,"X with independent ad evidence");
        Arrays.fill(pixels,230);
        for(int j=-r;j<=r;j++) for(int i=-r;i<=r;i++)
            if(Math.abs(i)<=1 || Math.abs(j)<=1) pixels[(cy+j)*w+cx+i]=20;
        check(AdExitRules.findCross(pixels,w,h,709,1536)==null,"Plus icon is not an X");
        AdExitRules.Gate gate=new AdExitRules.Gate();
        check(gate.observe(first)==AdExitRules.Gate.WAIT,"First observation cannot tap");
        check(gate.observe(first)==AdExitRules.Gate.TAP,"Second matching frame can tap");
        check(gate.observe(first)==AdExitRules.Gate.WAIT,"Retry still requires two frames");
        check(gate.observe(first)==AdExitRules.Gate.TAP,"Retry an unchanged ad once");
        check(gate.observe(first)==AdExitRules.Gate.BLOCKED,"Do not repeatedly tap unchanged button");
        check(gate.observe(x)==AdExitRules.Gate.WAIT && gate.observe(x)==AdExitRules.Gate.TAP,
            "Different exit on next stage is allowed");
        gate.reset();
        check(gate.observe(first)==AdExitRules.Gate.WAIT,"Fresh ad sequence");
        gate.forgetPending();
        check(gate.observe(first)==AdExitRules.Gate.WAIT,"Ambiguous intervening frame clears confirmation");
        System.out.println("Ad exit tests passed: screenshot Close, text/accessibility, X, safe rechecks and multi-stage ads.");
    }
}
