package com.meowdoku.helper;

import java.util.Arrays;

public class FirstCat64Test {
    static void expect(boolean ok,String label) {
        if(!ok)throw new AssertionError(label);
    }
    static int[] pixels(int n,int color) {
        int[] a=new int[n];Arrays.fill(a,color);return a;
    }
    static FirstCatRecovery recovery(int[] lives) {
        return new FirstCatRecovery(0,6,new int[]{-1,-1,-1,-1,-1,-1,-1,-1},lives);
    }
    public static void main(String[] args) {
        int[] empty={-1,-1,-1,-1,-1,-1,-1,-1};
        int[] solution={6,3,0,4,1,5,2,7};
        int[] frame=pixels(BoardReadyRules.TRAY_SAMPLES+64,0xffe9b665);
        int[] animating=frame.clone();Arrays.fill(animating,0,BoardReadyRules.TRAY_SAMPLES,0xfff2e9e2);
        int[] lives=pixels(60,0xffffaa22);
        expect(BoardReadyRules.stable(frame,frame),"same settled board");
        expect(!BoardReadyRules.stable(animating,frame),"changing tray blocks initial placement");
        expect(!BoardReadyRules.stable(null,frame),"missing frame is not stable");
        expect(BoardReadyRules.livesUnchanged(lives,lives),"unchanged lives");

        FirstCatRecovery r=recovery(lives);
        expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.WAIT,"first empty observation");
        expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.RETRY,"second matching observation authorizes retry");
        expect(r.retries()==1,"one retry");
        int[] placed=empty.clone();placed[0]=6;
        expect(r.observe(placed,solution,frame,lives)==FirstCatRecovery.Decision.ACCEPTED,"first cat positively verified");

        r=recovery(lives);
        for(int i=1;i<=FirstCatRecovery.MAX_RETRIES;i++) {
            expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.WAIT,"retry needs a new pair");
            expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.RETRY,"bounded retry "+i);
        }
        expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.WAIT,"confirm remains missing");
        expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.STOP,"never send fourth retry");
        r=recovery(lives);
        expect(r.noFrame()==FirstCatRecovery.Decision.WAIT,"no frame 1");
        expect(r.noFrame()==FirstCatRecovery.Decision.WAIT,"no frame 2");
        expect(r.noFrame()==FirstCatRecovery.Decision.STOP,"three uncertain checks pause safely");
        expect(r.retries()==0,"no blind retry from missing images");
        r=recovery(lives);
        expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.WAIT,"one good observation");
        r.interrupt();
        expect(r.observe(empty,solution,frame,lives)==FirstCatRecovery.Decision.WAIT,"ad interrupts consecutive evidence");
        expect(r.observe(empty,solution,animating,lives)==FirstCatRecovery.Decision.WAIT,"animation interrupts stability");
        expect(r.observe(empty,solution,animating,lives)==FirstCatRecovery.Decision.RETRY,"matching fresh clear frames");
        r=recovery(lives);
        int[] wrong=empty.clone();wrong[0]=5;
        expect(r.observe(wrong,solution,frame,lives)==FirstCatRecovery.Decision.STOP,"unexpected cat");
        int[] changed=solution.clone();changed[0]=5;
        expect(r.observe(empty,changed,frame,lives)==FirstCatRecovery.Decision.STOP,"changed solution");
        expect(r.observe(empty,solution,frame,pixels(60,0xffeeeeee))==FirstCatRecovery.Decision.STOP,"life-counter change");
        System.out.println("FirstCat64Test passed");
    }
}
