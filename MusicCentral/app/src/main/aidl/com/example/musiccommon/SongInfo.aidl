package com.example.musiccommon;
parcelable SongData;

interface SongInfo {
    List<SongData> getInfoForAllSong();
    SongData getInfoForSong(int index);
    String getSongURL(int index);
}
