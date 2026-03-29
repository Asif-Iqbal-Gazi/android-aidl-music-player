package com.example.musiccommon;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;

public class SongData implements Parcelable {

    public static final Parcelable.Creator<SongData> CREATOR = new Parcelable.Creator<SongData>() {
        @Override
        public SongData createFromParcel(Parcel in) {
            return new SongData(in);
        }

        @Override
        public SongData[] newArray(int size) {
            return new SongData[size];
        }
    };

    public String songTitle;
    public String songArtist;
    public Bitmap sThumbId;

    public SongData(String sTitle, String sArtist, Bitmap sThumb) {
        this.songTitle = sTitle;
        this.songArtist = sArtist;
        this.sThumbId = sThumb;
    }

    private SongData(Parcel in) {
        readFromParcel(in);
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(songTitle);
        out.writeString(songArtist);
        out.writeParcelable(sThumbId, flags);
    }

    public void readFromParcel(Parcel in) {
        songTitle = in.readString();
        songArtist = in.readString();
        sThumbId = in.readParcelable(Bitmap.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }
}
