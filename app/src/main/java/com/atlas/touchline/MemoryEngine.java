package com.atlas.touchline;
import java.util.*;
final class MemoryEngine {
 static final int MAX=200;
 static final class Reply {final String text;final boolean changed;Reply(String t,boolean c){text=t;changed=c;}}
 static String key(String s){return s.trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);}
 static Reply answer(String raw,Map<String,String> m){
 if(raw==null)return new Reply("Please enter a command.",false);
 String s=raw.trim();if(s.length()>1200)return new Reply("Please keep commands under 1200 characters.",false);
 s=s.replaceFirst("(?i)^hey[ ,]+atlas[ ,:!]*","").trim();String n=key(s);
 if(n.equals("help")||n.isEmpty())return new Reply("Try remember favourite colour is blue, what is favourite colour, forget favourite colour, or list memories.",false);
 if(n.equals("list memories")||n.equals("what do you remember"))return new Reply(m.isEmpty()?"No memories saved.":String.join(", ",new TreeSet<>(m.keySet())),false);
 if(n.startsWith("remember ")){String body=s.substring(9);int sep=body.toLowerCase(Locale.ROOT).indexOf(" is ");if(sep<1)return new Reply("Say remember, then a topic, then is, then the value.",false);String k=key(body.substring(0,sep)),v=body.substring(sep+4).trim();if(k.isEmpty()||k.length()>100||v.isEmpty()||v.length()>500)return new Reply("Invalid memory length.",false);if(m.size()>=MAX&&!m.containsKey(k))return new Reply("Memory is full. Forget an old topic first.",false);m.put(k,v);return new Reply("I will remember "+k+".",true);}
 if(n.startsWith("forget ")){String k=key(s.substring(7));boolean existed=m.remove(k)!=null;return new Reply(existed?"Removed "+k+".":"I do not have that memory.",existed);}
 if(n.startsWith("what is ")||n.startsWith("what's ")){String k=key(s.substring(n.startsWith("what is ")?8:7)).replaceFirst("[?]+$","").trim();String v=m.get(k);return new Reply(v==null?"I do not know that locally. You can teach me with a remember command.":v,false);}
 if(n.equals("who are you"))return new Reply("I am ATLAS, your local assistant preview.",false);
 return new Reply("I cannot answer open-ended questions in this offline preview. Try help, or use Ask ChatGPT.",false);
 }
}