package com.meowdoku.helper;

public final class ReportNotice58Test {
    static void check(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
    public static void main(String[] args) {
        String first="meowdoku-diagnostic-1798234588739.zip";
        String second="meowdoku-diagnostic-1798234598739.zip";
        check(!ReportNoticeRules.pending(null,null),"No saved report: normal cat");
        check(ReportNoticeRules.pending(first,null),"New saved ZIP: cat holds report");
        check(ReportNoticeRules.pending(first,null),"Solving or restarting does not change notice");
        check(!ReportNoticeRules.pending(first,first),"Acknowledged latest report: normal cat");
        check(ReportNoticeRules.pending(second,first),"Another report restores alert");
        check(!ReportNoticeRules.canAcknowledge(second,first),"Older chooser callback cannot dismiss new report");
        check(ReportNoticeRules.canAcknowledge(second,second),"Current report can be acknowledged");
        check(!ReportNoticeRules.pending(null,second),"Deleting saved reports clears alert");
        check(!ReportNoticeRules.canAcknowledge(null,second),"Stale callback after clear is ignored");
        check(!ReportNoticeRules.canAcknowledge(first,null),"Canceled chooser cannot acknowledge");
        System.out.println("Persistent report notice, explicit acknowledgment and stale callback protections passed.");
    }
}
