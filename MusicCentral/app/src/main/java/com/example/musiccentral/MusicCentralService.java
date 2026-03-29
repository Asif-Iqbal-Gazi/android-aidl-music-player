package com.example.musiccentral;

import android.app.Service;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.IBinder;

import java.util.ArrayList;
import java.util.List;

import com.example.musiccommon.SongData;
import com.example.musiccommon.SongInfo;

public class MusicCentralService extends Service {

    private final int[] sThumb = {
            R.drawable.doorie, R.drawable.faded, R.drawable.bojhena_shey_bojhena, R.drawable.let_her_go,
            R.drawable.hasnuhana, R.drawable.happy_new_year, R.drawable.si_se_da, R.drawable.the_spectre
    };

    private final String[] sTitle = {
            "Doorie", "Faded", "Bojhena Shey Bhojena", "Let Her Go", "Hasnuhana", "Happy New Year",
            "Si Se Da"
    };

    private final String[] sArtists = {
            "Atif Aslam", "Alan Walker", "Arijit Singh", "Passenger", "Fossils", "Nekzlo", "Bad Rabbit"
    };

    private final String[] sDownloadURL = {
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/Doorie%20Atif%20Aslam.mp3",
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/Faded-Alan_Walker.mp3",
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/Bojhena_Shey_Bojhena-Arijit_Singh.mp3",
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/Let_Her_Go-Passenger.mp3",
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/Hasnuhana-Fossils.mp3",
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/HappyNewYear-Nekzlo.mp3",
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/Si_Se_Da-Bad_Rabbit.mp3",
            "https://github.com/Asif-Iqbal-Gazi/MusicCentral/raw/main/The_Spectre-Alan_Walker.mp3"
    };

    public ArrayList<SongData> songList = new ArrayList<>();

    private final SongInfo.Stub mBinder = new SongInfo.Stub() {
        public List<SongData> getInfoForAllSong() {
            return songList;
        }

        public SongData getInfoForSong(int index) {
            return songList.get(index);
        }

        public String getSongURL(int index) {
            return sDownloadURL[index];
        }
    };

    private void addValues() {
        for (int i = 0; i < 7; i++) {
            songList.add(new SongData(sTitle[i], sArtists[i],
                    BitmapFactory.decodeResource(getResources(), sThumb[i])));
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        addValues();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }
}
