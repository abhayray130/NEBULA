package com.abhayray.nebula;

import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

public class LiveWallpaper extends WallpaperService {
    @Override public Engine onCreateEngine() { return new VideoEngine(); }

    class VideoEngine extends Engine {
        private MediaPlayer mp;
        @Override public void onSurfaceCreated(SurfaceHolder h) {
            try (AssetFileDescriptor f = getAssets().openFd("doom.mp4")) {
                mp = new MediaPlayer();
                mp.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
                mp.setSurface(h.getSurface());
                mp.setLooping(true);
                mp.setVolume(0, 0);
                mp.prepare();
                mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                mp.start();
            } catch (Exception e) { release(); }
        }
        @Override public void onVisibilityChanged(boolean visible) {
            if (mp == null) return;
            if (visible) mp.start(); else mp.pause();
        }
        @Override public void onSurfaceDestroyed(SurfaceHolder h) { release(); }
        private void release() { if (mp != null) { mp.release(); mp = null; } }
    }
}
