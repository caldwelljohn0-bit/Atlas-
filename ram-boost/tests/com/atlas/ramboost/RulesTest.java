package com.atlas.ramboost;
public final class RulesTest {
 public static void main(String[] args){
 int n=0;for(long ram:new long[]{0,100,699,700,824,2048,4096})for(long threshold:new long[]{100,700,900})for(boolean low:new boolean[]{false,true})for(int t=0;t<=6;t++)for(long storage:new long[]{0,9,10,50})for(boolean saver:new boolean[]{false,true}){
 String s=Rules.advice(ram,threshold,low,t,storage,saver);
 if(s.contains("Memory pressure:")!=(low||ram<=threshold||ram<700))throw new AssertionError("ram");
 if(s.contains("Thermal warning:")!=(t>=4))throw new AssertionError("thermal");
 if(s.contains("Storage low:")!=(storage<10))throw new AssertionError("storage");
 if(s.contains("Power saving is on:")!=saver)throw new AssertionError("saver");
 n++;
 }System.out.println("PASS "+n+" synthetic rule combinations; not physical device tests.");
 }
}