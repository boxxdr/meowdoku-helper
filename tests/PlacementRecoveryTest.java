package com.meowdoku.helper;

import java.util.Arrays;

public class PlacementRecoveryTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        int n=11;
        // One distinct region per row. All rows are part of the same board.
        int[] raw=new int[n*n], relabeled=new int[n*n];
        for(int i=0;i<raw.length;i++) {
            raw[i]=i/n; relabeled[i]=n-1-i/n;
        }
        int[] regions=PlacementRecovery.canonicalRegions(raw,n);
        check(Arrays.equals(regions,PlacementRecovery.canonicalRegions(relabeled,n)),
            "Cluster renumbering must not look like a new board");
        int[] planned={1,3,5,7,9,0,2,4,6,8,10};
        int[] empty=new int[n]; Arrays.fill(empty,-1);
        PlacementRecovery r=new PlacementRecovery(n,regions,planned,empty);
        check(r.sameBoard(n,regions), "Same board");
        int[] changed=regions.clone(); changed[0]=1;
        check(!r.sameBoard(n,changed), "Changed board must not be retried");
        check(!r.sameBoard(10,regions), "Different board size");
        // Reproduce 8 successful taps and 3 blocked taps.
        int[] actual=planned.clone(); actual[0]=actual[1]=actual[2]=-1;
        int[] missing=r.missing(actual);
        check(r.confirmedCount()==8, "Only 8 visually confirmed cats count");
        for(int row=0;row<n;row++)
            check(missing[row]==(row<3?planned[row]:-1), "Only missing cats should be tapped");
        // Unchanged frame must still report only the same missing cats.
        check(Arrays.equals(missing,r.missing(actual)), "Retry does not retap existing cats");
        int[] lost=actual.clone(); lost[5]=-1;
        check(r.missing(lost)==null && r.confirmedCount()==8, "Ignore transient cat recognition loss");
        int[] wrong=actual.clone(); wrong[0]=2;
        check(r.missing(wrong)==null && r.confirmedCount()==8, "Reject unexpected cat");
        actual[0]=planned[0];
        check(r.missing(actual)[0]==-1 && r.confirmedCount()==9, "Partial retry is verified");
        missing=r.missing(planned);
        check(r.confirmedCount()==n && Arrays.equals(missing,empty), "All 11 cats confirmed");
        // Existing cats before the first tap pass must also be protected.
        int[] preplaced=empty.clone(); preplaced[5]=planned[5];
        int[] suggestions=planned.clone(); suggestions[5]=-1;
        PlacementRecovery partial=new PlacementRecovery(n,regions,suggestions,preplaced);
        check(partial.missing(preplaced)[5]==-1, "Pre-existing cat never retapped");
        check(partial.missing(empty)==null, "Missing pre-existing cat means unreadable frame");
        System.out.println("All placement recovery checks passed (11x11: 8 placed, 3 blocked, retry, completion, changed board).");
    }
}
