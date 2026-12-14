package com.atlas.ramboost;
public final class Rules {
 public static String advice(long ram,long threshold,boolean low,int thermal,long storage,boolean saver){
  StringBuilder s=new StringBuilder();
  if(low||ram<=threshold||ram<700)s.append("Memory pressure: use Device Care and close unused apps manually.\n");
  else s.append("Memory: no critical pressure detected by this heuristic.\n");
  if(thermal>=4)s.append("Thermal warning: cool the phone before play.\n");
  else if(thermal>=2)s.append("Thermal load: reduce graphics and avoid charging while gaming.\n");
  if(storage<10)s.append("Storage low: free space before downloading game assets.\n");
  if(saver)s.append("Power saving is on: consider disabling it before playing.\n");
  return s.toString();
 }
}
