package com.atlas.coach;

/** Offline coaching for manually observed match states; no game control. */
public final class TacticalEngine {
    public enum Action { SCREEN, PRESS, RECYCLE, SHIELD, SHOOT, ADVANCE }
    public static final class Decision {
        public final Action action;
        public final String advice;
        public final String evidence;
        Decision(Action action, String advice, String evidence) {
            this.action = action; this.advice = advice; this.evidence = evidence;
        }
    }
    public static Decision recommend(boolean possession, boolean pressure, boolean safePass,
            boolean forwardLane, boolean clearShot, boolean cover, boolean heavyTouch) {
        if (!possession) {
            if (cover && heavyTouch) return new Decision(Action.PRESS,
                    "Press with the nearest midfielder; keep your CBs in line.", "Conditional: cover and poor opponent touch reported.");
            return new Decision(Action.SCREEN, "Control a CDM and block the central lane; do not dive in.",
                    "Conservative default: pressing opportunity not confirmed.");
        }
        if (pressure) {
            if (safePass) return new Decision(Action.RECYCLE, "Release sprint; pass left or diagonally to open support.",
                    "Conditional: pressure and safe support reported.");
            return new Decision(Action.SHIELD, "Release sprint; turn away from pressure and reassess.", "No safe outlet reported.");
        }
        if (clearShot) return new Decision(Action.SHOOT, "Attempt a controlled shot; use finesse only with a suitable angle.",
                "Conditional: clear shooting chance reported.");
        if (forwardLane) return new Decision(Action.ADVANCE, "Move right through the open lane; keep a midfielder behind the ball.",
                "Conditional: open forward lane reported.");
        if (safePass) return new Decision(Action.RECYCLE, "Recycle to open support and rebuild the triangle.", "Safe outlet reported.");
        return new Decision(Action.SHIELD, "Slow down and wait for support rather than forcing play.", "No clear option reported.");
    }
    private TacticalEngine() {}
}
