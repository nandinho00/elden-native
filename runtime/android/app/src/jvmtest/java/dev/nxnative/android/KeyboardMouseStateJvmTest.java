package dev.nxnative.android;

import static dev.nxnative.android.KeyboardMouseState.*;
import java.util.Arrays;

public final class KeyboardMouseStateJvmTest {
    private static int count;
    private static void check(boolean cond, String label) {
        count++; if (!cond) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        KeyboardMouseState k=new KeyboardMouseState();
        int[] o=new int[5]; k.sample(0,1,o);
        check(Arrays.equals(o,new int[5]),"neutral");
        check(k.key(1,W,true),"W handled"); k.sample(0,1,o);
        check(o[2]==32767&&o[1]==0,"forward");
        k.key(1,D,true); k.sample(0,1,o);
        check(o[1]==23170&&o[2]==23170,"normalized diagonal");
        k.key(1,S,true); k.sample(0,1,o);
        check(o[2]==0&&o[1]==32767,"opposed direction");
        k.key(1,S,false); k.key(1,D,false); k.key(2,W,true); k.key(1,W,false); k.sample(0,1,o);
        check(o[2]==32767,"separate keyboards");
        k.key(2,W,false); k.key(1,ALT_L,true); k.key(1,W,true); k.sample(0,1,o);
        check(o[2]==13762,"walk");
        k.mouse(1); k.sample(0,1,o); check(o[0]==R,"left attack");
        k.key(1,SHIFT_L,true); k.sample(0,1,o); check(o[0]==ZR,"heavy attack");
        k.mouse(3); k.sample(0,1,o); check(o[0]==(ZR|ZL),"simultaneous buttons");
        k.key(1,SHIFT_L,false); k.sample(0,1,o); check(o[0]==(R|L),"modifier release");
        k.mouse(4); k.key(1,Q,true); k.key(1,Q,false); k.sample(0,1,o);
        check(o[0]==RS,"mouse lock persists across key release");
        k.mouse(0); k.wheel(1,100); k.sample(199,1,o); check(o[0]==UP,"wheel pulse");
        k.sample(200,1,o); check(o[0]==0,"wheel release");
        k.motion(12,-12); k.sample(201,1,o);
        check(o[3]==16384&&o[4]==16384,"relative motion sign");
        k.motion(200,0); k.key(1,E,true); k.sample(202,1,o,false);
        check(o[3]==16384&&o[4]==16384&&(o[0]&X)!=0,"key edge does not consume camera");
        k.sample(203,1,o); check(o[3]==32767&&o[4]==0,"saturated velocity");
        k.sample(219,1,o); check(o[3]==0&&o[4]==0,"no stuck camera");
        k.motion(Float.POSITIVE_INFINITY,2); k.sample(220,1,o); check(o[3]==0&&o[4]==0,"reject nonfinite");
        k.motion(12,0); k.sample(221,2,o); check(o[3]==32767,"sensitivity");
        k.key(1,ENTER,true); k.sample(222,1,o); check((o[0]&A)!=0,"confirm");
        check(!k.key(1,999,true),"unknown key ignored");
        k.clear(); k.sample(223,1,o); check(Arrays.equals(o,new int[5]),"focus cleanup");
        System.out.println("KeyboardMouseState: "+count+" assertions passed");
    }
}
