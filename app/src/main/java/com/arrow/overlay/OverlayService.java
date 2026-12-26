package com.arrow.overlay;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.IBinder;
import android.view.*;
import android.widget.Button;
import java.util.ArrayList;

public class OverlayService extends Service {
    static boolean running;
    private WindowManager wm;
    private Board board;
    private Button btn;
    private WindowManager.LayoutParams boardLp, btnLp;
    private boolean on;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        running = true;
        NotificationChannel ch = new NotificationChannel("o", "Overlay", NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        startForeground(1, new Notification.Builder(this, "o")
                .setSmallIcon(android.R.drawable.ic_menu_edit)
                .setContentTitle("Arrow Overlay aktif").build());

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        board = new Board(this);
        boardLp = params(-1, -1);
        boardLp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        boardLp.alpha = 0.8f; // Android 12+: di atas 0.8 sentuhan tidak tembus
        wm.addView(board, boardLp);

        btn = new Button(this);
        btn.setText("ARROW: OFF");
        btnLp = params(-2, -2);
        btnLp.x = 20;
        btnLp.y = 150;
        btn.setOnTouchListener(new View.OnTouchListener() {
            float sx, sy; int bx, by; long t; boolean moved;
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        sx = e.getRawX(); sy = e.getRawY(); bx = btnLp.x; by = btnLp.y;
                        t = e.getEventTime(); moved = false;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - sx, dy = e.getRawY() - sy;
                        if (Math.abs(dx) > 15 || Math.abs(dy) > 15) moved = true;
                        if (moved) {
                            btnLp.x = bx + (int) dx; btnLp.y = by + (int) dy;
                            wm.updateViewLayout(btn, btnLp);
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                        if (moved) break;
                        if (e.getEventTime() - t > 500) board.clear(); else toggle();
                        break;
                }
                return true;
            }
        });
        wm.addView(btn, btnLp);
    }

    private void toggle() {
        on = !on;
        btn.setText(on ? "ARROW: ON" : "ARROW: OFF");
        if (on) boardLp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        else boardLp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        wm.updateViewLayout(board, boardLp);
    }

    private WindowManager.LayoutParams params(int w, int h) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.LEFT;
        return p;
    }

    @Override public void onDestroy() {
        running = false;
        wm.removeView(board);
        wm.removeView(btn);
        super.onDestroy();
    }

    static class Board extends View {
        private final ArrayList<float[]> arrows = new ArrayList<>();
        private float[] cur;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Board(Context c) {
            super(c);
            p.setColor(Color.rgb(255, 170, 0));
            p.setStrokeWidth(18);
        }

        void clear() { arrows.clear(); cur = null; invalidate(); }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX(), y = e.getY();
            if (e.getAction() == MotionEvent.ACTION_DOWN) cur = new float[]{x, y, x, y};
            else if (cur != null) {
                cur[2] = x; cur[3] = y;
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    if (Math.hypot(x - cur[0], y - cur[1]) > 40) arrows.add(cur);
                    else if (!arrows.isEmpty()) arrows.remove(arrows.size() - 1); // tap = undo
                    cur = null;
                } else if (e.getAction() == MotionEvent.ACTION_CANCEL) cur = null;
            }
            invalidate();
            return true;
        }

        @Override protected void onDraw(Canvas c) {
            for (float[] a : arrows) arrow(c, a);
            if (cur != null) arrow(c, cur);
        }

        private void arrow(Canvas c, float[] a) {
            double g = Math.atan2(a[3] - a[1], a[2] - a[0]);
            float len = 55;
            c.drawLine(a[0], a[1], a[2] - (float) (len * 0.7 * Math.cos(g)),
                    a[3] - (float) (len * 0.7 * Math.sin(g)), p);
            Path h = new Path();
            h.moveTo(a[2], a[3]);
            h.lineTo(a[2] - (float) (len * Math.cos(g - 0.5)), a[3] - (float) (len * Math.sin(g - 0.5)));
            h.lineTo(a[2] - (float) (len * Math.cos(g + 0.5)), a[3] - (float) (len * Math.sin(g + 0.5)));
            h.close();
            c.drawPath(h, p);
        }
    }
}
