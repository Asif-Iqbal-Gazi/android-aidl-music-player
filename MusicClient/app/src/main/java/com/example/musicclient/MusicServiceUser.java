package com.example.musicclient;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.musiccommon.SongData;
import com.example.musiccommon.SongInfo;

public class MusicServiceUser extends AppCompatActivity {

    private static final String TAG = "MusicServiceUser";
    private static final int PERMISSION_REQUEST = 0;
    private static final String SONG_PERMISSION = "com.example.musiccentral.permission.GET_SONG";

    private List<SongData> songList;
    private boolean mIsBound = false;
    private boolean playingNow = false;

    private Button btnListSong;
    private Button btnStartService;
    private Button btnStopService;
    private TextView playStatus;
    private TextView currSongTitle;
    private TextView currSongArtist;
    private ImageView currPlayingThumb;
    private Button playControl;
    private RecyclerView songView;
    private SongData songData;
    private Intent mediaPlayerServiceIntent;
    private SongInfo songInfoService;

    private final ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder iservice) {
            songInfoService = SongInfo.Stub.asInterface(iservice);
            mIsBound = true;
            playStatus.setText(R.string.status_connected);
            playStatus.setTextColor(Color.parseColor("#69F0AE"));
            btnStopService.setEnabled(true);
            btnStartService.setEnabled(false);
            btnListSong.setEnabled(true);
            btnListSong.setVisibility(View.VISIBLE);
        }

        @Override
        public void onServiceDisconnected(ComponentName className) {
            songInfoService = null;
            mIsBound = false;
            btnListSong.setEnabled(false);
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        btnListSong       = findViewById(R.id.listSongButton);
        btnStartService   = findViewById(R.id.startButton);
        btnStopService    = findViewById(R.id.stopButton);
        currPlayingThumb  = findViewById(R.id.currPlayingSongThumb);
        playStatus        = findViewById(R.id.statusView);
        currSongTitle     = findViewById(R.id.currPlayingSongTitle);
        currSongArtist    = findViewById(R.id.currPlayingSongArtist);
        playControl       = findViewById(R.id.playController);
        songView          = findViewById(R.id.song_rec_view);

        btnListSong.setEnabled(false);
        btnStopService.setEnabled(false);
        songView.setVisibility(View.GONE);
        currPlayingThumb.setVisibility(View.GONE);
        currSongTitle.setVisibility(View.GONE);
        currSongArtist.setVisibility(View.GONE);
        playControl.setVisibility(View.GONE);

        btnStartService.setOnClickListener(v -> {
            if (checkSelfPermission(SONG_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{SONG_PERMISSION}, PERMISSION_REQUEST);
            } else if (!mIsBound) {
                checkBindingAndBind();
            } else {
                Toast.makeText(this, "Already connected.", Toast.LENGTH_SHORT).show();
            }
        });

        btnStopService.setOnClickListener(v -> {
            if (mIsBound) {
                sendToMediaService("STOP", null, null, null);
                unbindService(mConnection);
                mIsBound = false;
                playStatus.setText(R.string.status_not_connected);
                playStatus.setTextColor(Color.parseColor("#EF5350"));
                btnListSong.setEnabled(false);
                btnStopService.setEnabled(false);
                btnStartService.setEnabled(true);
                btnListSong.setVisibility(View.GONE);
                btnStartService.setVisibility(View.VISIBLE);
                songView.setVisibility(View.GONE);
                currPlayingThumb.setVisibility(View.GONE);
                currSongTitle.setVisibility(View.GONE);
                currSongArtist.setVisibility(View.GONE);
                playControl.setVisibility(View.GONE);
                playingNow = false;
            }
        });

        playControl.setOnClickListener(v -> {
            if (playingNow) {
                playingNow = false;
                playControl.setText(R.string.play);
                sendToMediaService("PAUSE", null, null, null);
            } else {
                playingNow = true;
                playControl.setText(R.string.pause);
                sendToMediaService("RESUME", null, null, null);
            }
        });

        btnListSong.setOnClickListener(v -> {
            songView.setVisibility(View.VISIBLE);
            try {
                songList = songInfoService.getInfoForAllSong();
            } catch (Exception e) {
                Log.e(TAG, "Failed to fetch song list", e);
                return;
            }

            SongListClickListener listener = (view, position) -> {
                currPlayingThumb.setVisibility(View.VISIBLE);
                currSongTitle.setVisibility(View.VISIBLE);
                currSongArtist.setVisibility(View.VISIBLE);
                playControl.setEnabled(true);
                playControl.setVisibility(View.VISIBLE);
                btnStartService.setVisibility(View.GONE);
                btnListSong.setEnabled(false);
                btnListSong.setVisibility(View.GONE);

                try {
                    songData = songInfoService.getInfoForSong(position);
                    currPlayingThumb.setImageBitmap(songData.sThumbId);
                    currPlayingThumb.setScaleType(ImageView.ScaleType.FIT_XY);
                    sendToMediaService("PLAY", songInfoService.getSongURL(position),
                            songData.songTitle, songData.songArtist);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to start song", e);
                    return;
                }

                currSongTitle.setText(songData.songTitle);
                currSongArtist.setText(songData.songArtist);
                playControl.setText(R.string.pause);
                playingNow = true;
            };

            MusicRecyclerAdapter adapter = new MusicRecyclerAdapter(songList, listener);
            songView.setHasFixedSize(true);
            songView.setAdapter(adapter);
            songView.setLayoutManager(new LinearLayoutManager(this));
        });
    }

    private void sendToMediaService(String action, String url, String title, String artist) {
        Intent intent = new Intent(getApplicationContext(), MediaPlayerService.class);
        intent.putExtra("SONG_ACTION", action);
        if (url != null)    intent.putExtra("SONG_URL", url);
        if (title != null)  intent.putExtra("SONG_TITLE", title);
        if (artist != null) intent.putExtra("SONG_ARTIST", artist);
        startService(intent);
    }

    private void checkBindingAndBind() {
        Intent i = new Intent("com.example.musiccommon.SongInfo");
        ResolveInfo info = getPackageManager().resolveService(i, 0);
        if (info == null) {
            Toast.makeText(this, "MusicCentral not installed. Install it first.", Toast.LENGTH_LONG).show();
            return;
        }
        i.setComponent(new ComponentName(info.serviceInfo.packageName, info.serviceInfo.name));
        if (!bindService(i, mConnection, Context.BIND_AUTO_CREATE)) {
            Toast.makeText(this, "Failed to connect to MusicCentral.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                checkBindingAndBind();
            } else {
                Toast.makeText(this, "Permission denied — cannot connect to MusicCentral.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mIsBound) {
            unbindService(mConnection);
            mIsBound = false;
        }
    }
}
