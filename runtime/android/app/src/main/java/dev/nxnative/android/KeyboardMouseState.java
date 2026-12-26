package dev.nxnative.android;

import java.util.HashSet;

/** Independent keyboard/mouse input for the console pad. No Android dependencies. */
final class KeyboardMouseState {
    static final int A=1, B=2, X=4, Y=8, LS=16, RS=32, L=64, R=128,
            ZL=256, ZR=512, PLUS=1024, MINUS=2048, LEFT=4096, UP=8192, RIGHT=16384, DOWN=32768;
    // Android KEYCODE_* values. Keep this mapping independent of gamepad label swaps.
    static final int W=51, A_KEY=29, S=47, D=32, SHIFT_L=59, SHIFT_R=60, SPACE=62,
            F=34, E=33, Q=45, R_KEY=46, G=35, ESC=111, ENTER=66, CTRL_L=113,
            CTRL_R=114, ALT_L=57, ALT_R=58, KEY_1=8, KEY_2=9, ARROW_UP=19,
            ARROW_DOWN=20, ARROW_LEFT=21, ARROW_RIGHT=22, BACKSPACE=67;
    private final HashSet<Long> held = new HashSet<>();
    private int mouseButtons;
    private double dx, dy;
    private long wheelUntil;
    private int wheelBit;
    boolean mapped(int key) {
        switch (key) {
        case W: case A_KEY: case S: case D: case SHIFT_L: case SHIFT_R: case SPACE:
        case F: case E: case Q: case R_KEY: case G: case ESC: case ENTER:
        case CTRL_L: case CTRL_R: case ALT_L: case ALT_R: case KEY_1: case KEY_2:
        case ARROW_UP: case ARROW_DOWN: case ARROW_LEFT: case ARROW_RIGHT: case BACKSPACE:
            return true;
        default: return false;
        }
    }
    boolean key(int device, int key, boolean down) {
        if (!mapped(key)) return false;
        long id = ((long)device << 32) | (key & 0xffffffffL);
        if (down) held.add(id); else held.remove(id);
        return true;
    }
    private boolean is(int key) {
        for (long v : held) if ((int)v == key) return true;
        return false;
    }
    void mouse(int buttons) { mouseButtons = buttons & 7; }
    void motion(float x, float y) {
        if (Float.isFinite(x) && Float.isFinite(y)) {
            dx = Math.max(-4096, Math.min(4096, dx + x));
            dy = Math.max(-4096, Math.min(4096, dy + y));
        }
    }
    void wheel(float delta, long now) {
        if (Float.isFinite(delta) && delta != 0) {
            wheelBit = delta > 0 ? UP : DOWN;
            wheelUntil = now + 100;
        }
    }
    /** [buttons,leftX,leftY,rightX,rightY], y up. Motion is consumed once at a fixed interval. */
    void sample(long now, float sensitivity, int[] out) {
        sample(now, sensitivity, out, true);
    }
    void sample(long now, float sensitivity, int[] out, boolean motionTick) {
        boolean shift=is(SHIFT_L)||is(SHIFT_R), alt=is(ALT_L)||is(ALT_R);
        int b=0;
        if (is(SPACE)) b|=A;       // dodge / hold to sprint
        if (is(F)) b|=B;           // jump
        if (is(E)) b|=X;           // interact
        if (is(R_KEY)) b|=Y;       // use item
        if (is(Q)||(mouseButtons&4)!=0) b|=RS;
        if (is(G)) b|=MINUS;
        if (is(ESC)) b|=PLUS;
        if (is(ENTER)) b|=A;       // Nintendo confirm
        if (is(BACKSPACE)) b|=B;  // Nintendo cancel
        if (is(CTRL_L)||is(CTRL_R)) b|=ZL;
        if ((mouseButtons&1)!=0) b|=shift?ZR:R;
        if ((mouseButtons&2)!=0) b|=shift?ZL:L;
        if (is(KEY_1)||is(ARROW_LEFT)) b|=LEFT;
        if (is(KEY_2)||is(ARROW_RIGHT)) b|=RIGHT;
        if (is(ARROW_UP)) b|=UP;
        if (is(ARROW_DOWN)) b|=DOWN;
        if (now < wheelUntil) b|=wheelBit;
        double x=(is(D)?1:0)-(is(A_KEY)?1:0), y=(is(W)?1:0)-(is(S)?1:0);
        double length=Math.max(1, Math.hypot(x,y)), walk=alt?.42:1;
        out[0]=b; out[1]=axis(x/length*walk); out[2]=axis(y/length*walk);
        if (!motionTick) return; // key edges must not interrupt or consume a camera sample
        // A console right stick is angular velocity, not absolute PC mouse position.
        double gain=Math.max(.1, Math.min(4, sensitivity))/24.0;
        x=dx*gain; y=-dy*gain; length=Math.max(1,Math.hypot(x,y));
        out[3]=axis(x/length); out[4]=axis(y/length);
        dx=dy=0;
    }
    private static int axis(double value) { return (int)Math.round(Math.max(-1,Math.min(1,value))*32767); }
    void clear() { held.clear(); mouseButtons=0; dx=dy=0; wheelUntil=0; wheelBit=0; }
}
