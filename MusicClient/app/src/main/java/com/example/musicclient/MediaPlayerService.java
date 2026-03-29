package com.example.musicclient;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class MediaPlayerService extends Service {

    private static final int NOTIFICATION_ID = 1;
    private static final String CHANNEL_ID = "music_playback";
    private static final String TAG = "MediaPlayerService";

    private MediaPlayer mPlayer;
    private int mStartId;
    private int mResumePosition;
    private String sTitle;
    private String sArtist;
    private String sStreamURL;

    @Override
    public void onCreate() {
        super.onCreate();
    }

    private void startPlayer() {
        createNotificationChannel();

        Intent notificationIntent = new Intent(getApplicationContext(), MusicServiceUser.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setOngoing(true)
                .setContentTitle(sTitle)
                .setContentText(sArtist)
                .setContentIntent(pendingIntent)
                .build();

        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer.release();
        }
        mPlayer = new MediaPlayer();

        try {
            mPlayer.setDataSource(sStreamURL);
            mPlayer.setOnPreparedListener(mp -> {
                mp.setLooping(false);
                mp.setOnCompletionListener(p -> stopSelf(mStartId));
                mp.start();
            });
            mPlayer.prepareAsync();
        } catch (Exception e) {
            Log.e(TAG, "Failed to set data source", e);
        }

        startForeground(NOTIFICATION_ID, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
    }

    private void pausePlayer() {
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.pause();
            mResumePosition = mPlayer.getCurrentPosition();
        }
    }

    private void resumePlayer() {
        if (mPlayer != null) {
            mPlayer.seekTo(mResumePosition);
            mPlayer.start();
        }
    }

    private void stopPlayer() {
        if (mPlayer != null) {
            mPlayer.stop();
            stopSelf();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Music Playback", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Shows currently playing song");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        this.mStartId = startId;
        sTitle = intent.getStringExtra("SONG_TITLE");
        sArtist = intent.getStringExtra("SONG_ARTIST");
        sStreamURL = intent.getStringExtra("SONG_URL");
        String action = intent.getStringExtra("SONG_ACTION");

        if (action == null) return START_NOT_STICKY;

        switch (action) {
            case "PLAY":   startPlayer();  break;
            case "PAUSE":  pausePlayer();  break;
            case "RESUME": resumePlayer(); break;
            case "STOP":   stopPlayer();   break;
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer.release();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
