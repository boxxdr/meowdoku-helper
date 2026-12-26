package com.meowdoku.helper;

public final class FrameRecovery65Test {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args) {
        for(int i=1;i<4;i++)check(FrameRecoveryRules.decide(i,false,1000,-1,true)==FrameRecoveryRules.Action.POLL,"Allow short frame delays");
        check(FrameRecoveryRules.decide(4,false,1000,-1,true)==FrameRecoveryRules.Action.REPLACE_READER,"Repair reader after four misses");
        check(FrameRecoveryRules.decide(5,true,5000,1000,true)==FrameRecoveryRules.Action.POLL,"Only one replacement per request");
        check(FrameRecoveryRules.decide(4,false,4999,1000,true)==FrameRecoveryRules.Action.POLL,"Respect global cooldown");
        check(FrameRecoveryRules.decide(4,false,5000,1000,true)==FrameRecoveryRules.Action.REPLACE_READER,"Cooldown expires");
        check(FrameRecoveryRules.decide(6,false,5000,-1,false)==FrameRecoveryRules.Action.POLL,"No refresh for hidden or invalid display");
        check(FrameRecoveryRules.decide(12,false,5000,-1,true)==FrameRecoveryRules.Action.UNAVAILABLE,"Bounded retry, no stale frame");
        check(FrameRecoveryRules.temporary("No fresh screen image received. Retrying."),"Temporary absence");
        check(FrameRecoveryRules.temporary("No screen image received. Please try again."),"Legacy no frame status");
        check(FrameRecoveryRules.temporary("Selected capture is not visible"),"Hidden selected app");
        check(!FrameRecoveryRules.terminal(FrameRecoveryRules.NO_FRAME),"Temporary frame loss is not terminal");
        check(FrameRecoveryRules.terminal("Screen capture stopped"),"Revoked projection");
        check(FrameRecoveryRules.terminal("Capture geometry could not be verified"),"Geometry mismatch is not recoverable by blind tapping");
        var watchdog=new StallWatchdog();
        watchdog.restart(4,1000);
        for(long now=1000;now<76000;now+=3000)check(!watchdog.tick(true,4,now),"Retry remains active without resetting deadline");
        check(watchdog.countdownSeconds(31000)==45,"Countdown continues across missing frames");
        check(watchdog.tick(true,4,76000),"Report at 75 seconds despite missing frames");
        check(!watchdog.tick(true,4,79000),"One report per stall");
        watchdog.tick(false,4,80000);
        check(watchdog.countdownSeconds(81000)==-1,"User stop clears countdown");
        System.out.println("Bounded frame recovery, cooldown, safe stop and missing-frame watchdog checks passed.");
    }
}
