package uz.asosiy.tv;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import androidx.core.view.*;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebChromeClient;

public class MainActivity extends BridgeActivity {
    private View full;
    private WebChromeClient.CustomViewCallback callback;

    @Override
    public void onCreate(Bundle b) {
        registerPlugin(ExoPlayerPlugin.class);
        super.onCreate(b);
        // ilovaning to'liq ekran tugmasi APK ichida ham ishlashi uchun
        bridge.getWebView().setWebChromeClient(new BridgeWebChromeClient(bridge) {
            @Override
            public void onShowCustomView(View v, CustomViewCallback c) {
                if (full != null) { c.onCustomViewHidden(); return; }
                full = v;
                callback = c;
                ((ViewGroup) getWindow().getDecorView()).addView(v, new ViewGroup.LayoutParams(-1, -1));
                WindowCompat.getInsetsController(getWindow(), v).hide(WindowInsetsCompat.Type.systemBars());
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }

            @Override
            public void onHideCustomView() {
                if (full == null) return;
                ViewGroup root = (ViewGroup) getWindow().getDecorView();
                root.removeView(full);
                full = null;
                WindowCompat.getInsetsController(getWindow(), root).show(WindowInsetsCompat.Type.systemBars());
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                callback.onCustomViewHidden();
            }
        });
    }
}
