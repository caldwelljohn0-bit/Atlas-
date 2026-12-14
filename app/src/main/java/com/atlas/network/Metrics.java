package com.atlas.network;
import java.util.*;
public final class Metrics {
 public final int count, successful; public final double median,p95,jitter,failRate,score;
 public Metrics(double[] raw) {
  count=raw.length; double[] good=Arrays.stream(raw).filter(x->Double.isFinite(x)&&x>=0).sorted().toArray(); successful=good.length;
  failRate=count==0?Double.NaN:100.0*(count-successful)/count;
  median=quantile(good,.5); p95=quantile(good,.95);
  double sum=0; int pairs=0; for(int i=1;i<raw.length;i++) if(valid(raw[i])&&valid(raw[i-1])) {sum+=Math.abs(raw[i]-raw[i-1]);pairs++;}
  jitter=pairs==0?Double.NaN:sum/pairs;
  score=successful<3||!Double.isFinite(jitter)?Double.NaN:Math.max(0,100-Math.max(0,median-15)*.30-Math.max(0,p95-median)*.35-jitter*1.1-failRate*2.5);
 }
 private static boolean valid(double x){return Double.isFinite(x)&&x>=0;}
 private static double quantile(double[] a,double q){if(a.length==0)return Double.NaN;double p=q*(a.length-1);int i=(int)p;return a[i]+(a[Math.min(i+1,a.length-1)]-a[i])*(p-i);}
 public static boolean prefer(Metrics candidate,Metrics baseline){return Double.isFinite(candidate.score)&&Double.isFinite(baseline.score)&&candidate.score>=baseline.score+5&&candidate.failRate<=baseline.failRate;}
 public static String advice(Metrics m){if(!Double.isFinite(m.score))return "Insufficient successful probes; retry before playing.";if(m.failRate>0)return "Probe failures: check signal and retry before matchmaking.";if(m.jitter>5||m.p95-m.median>20)return "Variable delay: pause downloads and compare Wi-Fi/mobile.";if(m.median>30)return "Stable but elevated diagnostic delay; compare available connections.";return "Good diagnostic conditions; confirm latency in the game.";}
 public static double ewma(double previous,double current){if(!Double.isFinite(current))return previous;return Double.isFinite(previous)?previous*.75+current*.25:current;}
}