package dev.nxnative.android;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.util.Arrays;
import java.util.function.BooleanSupplier;

/** Explicit F8 mouse/keyboard mode. Pointer capture is confined to the game window. */
final class KeyboardMouse {
    interface Sink { void send(int buttons, int lx, int ly, int rx, int ry); }
    static final class Root extends FrameLayout {
        KeyboardMouse kbm;
        Root(Activity activity) { super(activity); }
        @Override public void onPointerCaptureChange(boolean captured) {
            super.onPointerCaptureChange(captured);
            if (kbm != null && !captured) kbm.captureLost();
        }
    }

    private final Activity activity;
    private final View view;
    private final Sink sink;
    private final BooleanSupplier ready;
    private final SharedPreferences prefs;
    private final KeyboardMouseState state = new KeyboardMouseState();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final int[] sample = new int[5], previous = new int[5];
    private boolean enabled;
    private float sensitivity;
    KeyboardMouse(Activity activity, Root root, BooleanSupplier ready, Sink sink) {
        this.activity=activity; view=root; this.ready=ready; this.sink=sink; root.kbm=this;
        prefs=activity.getSharedPreferences("elden_kbm", 0);
        sensitivity=Math.max(.1f,Math.min(4f,prefs.getFloat("gain",1f)));
        root.setFocusableInTouchMode(true);
        root.setOnCapturedPointerListener((v,e)->captured(e));
    }
    private boolean usable() { return ready.getAsBoolean() && activity.hasWindowFocus(); }
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!enabled || !usable()) { stop(); return; }
            state.sample(SystemClock.uptimeMillis(),sensitivity,sample);
            if (!Arrays.equals(sample,previous)) {
                sink.send(sample[0],sample[1],sample[2],sample[3],sample[4]);
                System.arraycopy(sample,0,previous,0,5);
            }
            handler.postDelayed(this,16);
        }
    };
    private void start() {
        if (!usable()) return;
        enabled=true; state.clear();
        view.requestFocus();
        // Keyboard-only mode is still valid when Android has no physical mouse.
        view.requestPointerCapture();
        view.requestUnbufferedDispatch(InputDevice.SOURCE_CLASS_POINTER | InputDevice.SOURCE_CLASS_TRACKBALL);
        handler.removeCallbacks(tick); handler.post(tick);
        Toast.makeText(activity,"Keyboard + mouse: F8 releases • F6/F7 sensitivity",Toast.LENGTH_SHORT).show();
    }
    void stop() {
        boolean was=enabled;
        enabled=false; handler.removeCallbacks(tick); state.clear();
        Arrays.fill(sample,0); Arrays.fill(previous,0);
        if (was) sink.send(0,0,0,0,0);
        if (view.hasPointerCapture()) view.releasePointerCapture();
    }
    void captureLost() {
        if (!enabled) return;
        // Alt-Tab, system bars and input focus changes must never leave a held button.
        stop();
    }
    boolean key(KeyEvent e) {
        int src=e.getSource(), action=e.getAction(), code=e.getKeyCode();
        if ((src&InputDevice.SOURCE_KEYBOARD)!=InputDevice.SOURCE_KEYBOARD ||
            (src&InputDevice.SOURCE_GAMEPAD)==InputDevice.SOURCE_GAMEPAD ||
            e.getDevice()==null || e.getDevice().isVirtual() ||
            (action!=KeyEvent.ACTION_DOWN && action!=KeyEvent.ACTION_UP)) return false;
        boolean down=action==KeyEvent.ACTION_DOWN;
        if (code==KeyEvent.KEYCODE_F8 && (enabled||usable())) {
            if (down && e.getRepeatCount()==0) { if(enabled) stop(); else start(); }
            return true;
        }
        if (!enabled || !usable()) return false;
        if (code==KeyEvent.KEYCODE_F6||code==KeyEvent.KEYCODE_F7) {
            if (down&&e.getRepeatCount()==0) {
                sensitivity=Math.max(.1f,Math.min(4f,sensitivity*(code==KeyEvent.KEYCODE_F7?1.2f:1/1.2f)));
                prefs.edit().putFloat("gain",sensitivity).apply();
                Toast.makeText(activity,String.format(java.util.Locale.ROOT,"Mouse %.2fx",sensitivity),Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        if (!state.key(e.getDeviceId(),code,down)) return false;
        // Do not delay a physical key edge until the next periodic sample.
        publish();
        return true;
    }
    private void publish() {
        state.sample(SystemClock.uptimeMillis(),sensitivity,sample,false);
        if (!Arrays.equals(sample,previous)) {
            sink.send(sample[0],sample[1],sample[2],sample[3],sample[4]);
            System.arraycopy(sample,0,previous,0,5);
        }
    }
    private boolean captured(MotionEvent e) {
        if (!enabled || !usable()) { stop(); return false; }
        int action=e.getActionMasked();
        if (action==MotionEvent.ACTION_CANCEL) { stop(); return true; }
        state.mouse(e.getButtonState());
        if (action==MotionEvent.ACTION_MOVE || action==MotionEvent.ACTION_HOVER_MOVE) {
            // Under pointer capture Android supplies relative X/Y; include batched history.
            for (int i=0;i<e.getHistorySize();i++) state.motion(e.getHistoricalX(i),e.getHistoricalY(i));
            state.motion(e.getX(),e.getY());
        } else if (action==MotionEvent.ACTION_SCROLL) {
            state.wheel(e.getAxisValue(MotionEvent.AXIS_VSCROLL),SystemClock.uptimeMillis());
            publish();
        } else if (action==MotionEvent.ACTION_BUTTON_PRESS || action==MotionEvent.ACTION_BUTTON_RELEASE ||
                   action==MotionEvent.ACTION_DOWN || action==MotionEvent.ACTION_UP) publish();
        return true;
    }
}
