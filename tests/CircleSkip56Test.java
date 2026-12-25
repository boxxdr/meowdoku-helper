package com.meowdoku.helper;

import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public final class CircleSkip56Test {
    static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    static int[] atSize(BufferedImage src,int w){
        int h=Math.round(src.getHeight()*w/(float)src.getWidth());
        BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        var g=img.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src,0,0,w,h,null);g.dispose();
        return img.getRGB(0,0,w,h,null,0,w);
    }
    // Generic synthetic SDK controls, no advertising artwork or text.
    static int[] fixture(int w,int h,boolean right,boolean circle,boolean triangle,boolean bar,boolean bright){
        int[] a=new int[w*h];int cx=(int)(w*(right?.928:.072)),cy=(int)(h*.069),r=Math.round(w*.029f);
        for(int y=cy-r-3;y<=cy+r+3;y++)for(int x=cx-r-3;x<=cx+r+3;x++){
            double d=Math.hypot(x-cx,y-cy);
            if(circle && d<=r+1) a[y*w+x]=d>=r-1?0x242424:0x070707;
            if(!bright)continue;
            int bx=cx-Math.round(w*.011f),tx=cx+Math.round(w*.0035f),dy=y-cy;
            int hh=Math.round(w*.009f);
            if(triangle&&x>=bx&&x<=tx&&Math.abs(dy)<=hh*(tx-x+1)/(double)(tx-bx+1))
                a[y*w+x]=0xffffff;
            int bl=cx+Math.round(w*.008f),br=bl+Math.max(1,(int)(w*.003f));
            if(bar&&x>=bl&&x<=br&&Math.abs(dy)<=hh)a[y*w+x]=0xffffff;
        }
        return a;
    }
    // Pixel-only regression from the reported v0.55 failure. Only the two
    // neutral SDK corner controls are retained; no ad creative or report data.
    static int[] diagnosticCorners()throws Exception {
        byte[] compressed=Base64.getDecoder().decode("eJzdlDtOw0AQhuN14n3ZZh9BAtygIG0iEYFDEEFUHAUhKjgAB+AoPMQJaKhouQCho0eigRIIsdf2boytpENipCirP1/+mR3PuNH4w3Dclud5LdepR5qUSynF9MNIswYJJQ8IRhBhEnDhuxWJkOAUmqCMw3JSh7R9OBMolNgpMZLCcvgSz0Cogkkoz2JcHlQwEIYMGIhyNPsr1QXitknoCp0Mr7Qz5uScaysBTEXaSN3d7JPkwO+fNvTfTFVhqA1Gb1/js5UEenhRWuJ+xoC8i6O3yeT9dkQsKGBOXhIx0OTz+cg3EBU5JLEFTb6vhIGIBFXQx+UBqoKsdJ/j01W78CJdUfje6/v1Pp25XVF4I1zSytrFcZQeli4f17XE8hYUzYR+VhzePdQPE5lmurI0S0X43DxhKlElg4Q1Ua5YYFQWGrrFxjdZhFJGFJQXIV0pRiyGit8rNY1mILmfL6doVy1nis1f8zTp/BfG/wsHgF/3bbGo04lYy9YAU/FwGrGyJsNZ3hpmsbVc2LBE3On3B4nMck+VUP0Ad5NvlXmz2FZjDTtR6jjoqu30EKXOoDO02WEHWOomdJWlZg6Fqh2ybLmaZcsrw56yK9O3GPR6sX2LmhtXd6emk3VdL8cP+Zxuug==");
        byte[] pixels=new java.util.zip.InflaterInputStream(new java.io.ByteArrayInputStream(compressed)).readAllBytes();
        int[] a=new int[480*1040];int i=0;
        for(int y=54;y<91;y++)for(int x=16;x<53;x++) a[y*480+x]=(pixels[i++]&255)*0x010101;
        for(int y=1018;y<1040;y++)for(int x=0;x<22;x++) a[y*480+x]=(pixels[i++]&255)*0x010101;
        return a;
    }
    public static void main(String[] args)throws Exception {
        int w=480,h=1040;
        for(boolean right:new boolean[]{false,true}){
            int[] p=fixture(w,h,right,true,true,true,true);
            var t=CircleSkipRules.find(p,w,h,1440,3120,true,true);
            check(t!=null,"Circular skip in "+(right?"right":"left")+" corner");
            check(Math.abs(t.x-1440*(right?.928:.072))<12&&Math.abs(t.y-3120*.069)<12,"Tap center maps to full screenshot");
            check(CircleSkipRules.find(p,w,h,w,h,false,true)==null,"SDK wrapper required");
            check(CircleSkipRules.find(p,w,h,w,h,true,false)==null,"Video letterbox required");
            check(CircleSkipRules.choose(List.of(new AdExitRules.Caption("Skip in 5",30,90,120,120,false,false)),h,t)==null,"Countdown blocks gesture");
            var gate=new AdExitRules.Gate();
            check(gate.observe(t)==AdExitRules.Gate.WAIT&&gate.observe(t)==AdExitRules.Gate.TAP,"Two fresh matching observations");
            check(gate.observe(t)==AdExitRules.Gate.WAIT&&gate.observe(t)==AdExitRules.Gate.TAP&&gate.observe(t)==AdExitRules.Gate.BLOCKED,"Bounded repeats");
        }
        check(CircleSkipRules.find(fixture(w,h,false,false,true,true,true),w,h,w,h,true,true)==null,"No rim");
        check(CircleSkipRules.find(fixture(w,h,false,true,true,false,true),w,h,w,h,true,true)==null,"Play-only triangle");
        check(CircleSkipRules.find(fixture(w,h,false,true,false,true,true),w,h,w,h,true,true)==null,"Bar only");
        check(CircleSkipRules.find(fixture(w,h,false,true,true,true,false),w,h,w,h,true,true)==null,"Empty circle");
        int[] captured=diagnosticCorners();
        var actual=CircleSkipRules.find(captured,w,h,1440,3120,
            RapidNextRules.wrapper(captured,w,h),SkipNextRules.videoHeader(captured,w,h));
        check(actual!=null&&Math.abs(actual.x-103)<12&&Math.abs(actual.y-216)<12,"Actual diagnostic SDK corner pixels");
        if(args.length>0){
            BufferedImage src=ImageIO.read(new File(args[0]));
            int[] rgb=atSize(src,w);
            boolean wrap=RapidNextRules.wrapper(rgb,w,h),box=SkipNextRules.videoHeader(rgb,w,h);
            var t=CircleSkipRules.find(rgb,w,h,src.getWidth(),src.getHeight(),wrap,box);
            System.out.println("Diagnostic wrapper="+wrap+" letterbox="+box+" target="+(t==null?"none":t.x+","+t.y));
            check(t!=null&&Math.abs(t.x-103)<12&&Math.abs(t.y-216)<12,"Original v0.55 diagnostic frame");
        }
        System.out.println("Circular skip geometry, wrapper, countdown, coordinate mapping and gate checks passed.");
    }
}
