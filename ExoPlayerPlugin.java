package uz.asosiy.tv;

import android.content.Intent;
import androidx.activity.result.ActivityResult;
import com.getcapacitor.*;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "ExoPlayer")
public class ExoPlayerPlugin extends Plugin {
    @PluginMethod
    public void play(PluginCall call) {
        String url = call.getString("url");
        if (url == null) { call.reject("url yo'q"); return; }
        Intent i = new Intent(getContext(), PlayerActivity.class);
        i.putExtra("url", url);
        i.putExtra("title", call.getString("title", ""));
        startActivityForResult(call, i, "closed");
    }

    @ActivityCallback
    private void closed(PluginCall call, ActivityResult r) {
        if (call == null) return;
        JSObject o = new JSObject();
        if (r.getData() != null) o.put("error", r.getData().getStringExtra("error"));
        call.resolve(o);
    }
}
