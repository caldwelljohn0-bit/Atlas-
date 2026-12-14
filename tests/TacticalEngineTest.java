package com.atlas.coach;

public final class TacticalEngineTest {
    private static int checks;
    static void check(boolean ok, String label) { checks++; if (!ok) throw new AssertionError(label); }
    static TacticalEngine.Action a(boolean p, boolean x, boolean s, boolean f, boolean g, boolean c, boolean h) {
        return TacticalEngine.recommend(p,x,s,f,g,c,h).action;
    }
    public static void main(String[] args) {
        usingGoldenCases();
        for (int i=0;i<128;i++) {
            boolean p=(i&1)!=0,x=(i&2)!=0,s=(i&4)!=0,f=(i&8)!=0,g=(i&16)!=0,c=(i&32)!=0,h=(i&64)!=0;
            TacticalEngine.Decision d=TacticalEngine.recommend(p,x,s,f,g,c,h);
            check(d.advice.length()>0 && d.evidence.length()>0,"explanation "+i);
            check(p ? d.action!=TacticalEngine.Action.PRESS && d.action!=TacticalEngine.Action.SCREEN : d.action==TacticalEngine.Action.PRESS || d.action==TacticalEngine.Action.SCREEN,"phase "+i);
            check(d.action!=TacticalEngine.Action.PRESS || (c && h),"press safety "+i);
            check(!p || !x || d.action==TacticalEngine.Action.RECYCLE || d.action==TacticalEngine.Action.SHIELD,"pressure safety "+i);
            check(d.action!=TacticalEngine.Action.SHOOT || (p && !x && g),"shoot safety "+i);
            check(d.action!=TacticalEngine.Action.ADVANCE || (p && !x && f),"advance safety "+i);
        }
        System.out.println("PASS: 8 golden scenarios, 128 exhaustive input combinations, "+checks+" assertions");
    }
    static void usingGoldenCases() {
        check(a(false,false,false,false,false,true,true)==TacticalEngine.Action.PRESS,"press covered poor touch");
        check(a(false,false,false,false,false,false,true)==TacticalEngine.Action.SCREEN,"no cover");
        check(a(false,false,false,false,false,true,false)==TacticalEngine.Action.SCREEN,"no poor touch");
        check(a(true,true,true,true,true,true,true)==TacticalEngine.Action.RECYCLE,"pressure precedence");
        check(a(true,true,false,true,true,true,true)==TacticalEngine.Action.SHIELD,"trapped");
        check(a(true,false,false,true,true,false,false)==TacticalEngine.Action.SHOOT,"clear shot");
        check(a(true,false,true,true,false,false,false)==TacticalEngine.Action.ADVANCE,"open lane");
        check(a(true,false,true,false,false,false,false)==TacticalEngine.Action.RECYCLE,"safe outlet");
    }
}
