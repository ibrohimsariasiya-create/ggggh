package uz.asosiy.tv;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.*;
import android.view.WindowManager;
import android.widget.Toast;
import androidx.core.view.*;
import androidx.media3.common.*;
import androidx.media3.datasource.*;
import androidx.media3.exoplayer.*;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;
import java.util.*;

public class PlayerActivity extends Activity {
    private ExoPlayer player;
    private PlayerView view;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, String> headers = new HashMap<>();
    private String url, agent = "Mozilla/5.0 (Linux; Android) ExoPlayer";
    private boolean hls;
    private int retry;
    private long position;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        view = new PlayerView(this);
        view.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS);
        setContentView(view);
        WindowCompat.getInsetsController(getWindow(), view).hide(WindowInsetsCompat.Type.systemBars());
        // M3U format: url|User-Agent=...&Referer=...
        String[] p = getIntent().getStringExtra("url").split("\\|", 2);
        url = p[0];
        if (p.length > 1) for (String kv : p[1].split("&")) {
            String[] a = kv.split("=", 2);
            if (a.length < 2) continue;
            if (a[0].equalsIgnoreCase("user-agent")) agent = Uri.decode(a[1]);
            else headers.put(a[0], Uri.decode(a[1]));
        }
        Toast.makeText(this, getIntent().getStringExtra("title"), Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
                .setUserAgent(agent)
                .setAllowCrossProtocolRedirects(true)
                .setDefaultRequestProperties(headers);
        player = new ExoPlayer.Builder(this, new DefaultRenderersFactory(this).setEnableDecoderFallback(true))
                .setMediaSourceFactory(new DefaultMediaSourceFactory(new DefaultDataSource.Factory(this, http)))
                .build();
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_READY) retry = 0;
            }

            @Override
            public void onPlayerError(PlaybackException e) {
                if (e.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    player.seekToDefaultPosition();
                    player.prepare();
                } else if (!hls && e.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED) {
                    hls = true; // kengaytmasiz HLS havola
                    load();
                } else if (++retry <= 3) {
                    handler.postDelayed(() -> player.prepare(), 1200);
                } else {
                    setResult(RESULT_OK, new Intent().putExtra("error", e.getErrorCodeName()));
                    finish();
                }
            }
        });
        view.setPlayer(player);
        load();
    }

    private void load() {
        MediaItem.Builder m = new MediaItem.Builder().setUri(url);
        if (hls) m.setMimeType(MimeTypes.APPLICATION_M3U8);
        player.setMediaItem(m.build());
        if (position > 0) player.seekTo(position);
        player.prepare();
        player.play();
    }

    @Override
    protected void onStop() {
        handler.removeCallbacksAndMessages(null);
        if (player != null) {
            position = player.isCurrentMediaItemLive() ? 0 : player.getCurrentPosition();
            player.release();
            player = null;
        }
        super.onStop();
    }
}
