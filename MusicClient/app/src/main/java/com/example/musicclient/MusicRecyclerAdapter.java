package com.example.musicclient;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.musiccommon.SongData;

public class MusicRecyclerAdapter extends RecyclerView.Adapter<MusicRecyclerAdapter.ViewHolder> {

    private final List<SongData> songs;
    private final SongListClickListener listener;

    public MusicRecyclerAdapter(List<SongData> songs, SongListClickListener listener) {
        this.songs = songs;
        this.listener = listener;
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.recycler_view_layout, parent, false);
        return new ViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.sTitle.setText(songs.get(position).songTitle);
        holder.sArtist.setText(songs.get(position).songArtist);
        holder.sThumb.setImageBitmap(songs.get(position).sThumbId);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final SongListClickListener listener;
        public final TextView sTitle;
        public final TextView sArtist;
        public final ImageView sThumb;

        public ViewHolder(View itemView, SongListClickListener listener) {
            super(itemView);
            this.listener = listener;
            sTitle = itemView.findViewById(R.id.sTitle);
            sArtist = itemView.findViewById(R.id.sArtist);
            sThumb = itemView.findViewById(R.id.sThumb);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            listener.onClick(v, getAdapterPosition());
        }
    }
}
