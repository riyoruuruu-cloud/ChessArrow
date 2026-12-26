package com.arrow.overlay;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override protected void onResume() {
        super.onResume();
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Izinkan overlay, lalu kembali", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        Intent s = new Intent(this, OverlayService.class);
        if (OverlayService.running) stopService(s); else startForegroundService(s);
        finish();
    }
}
