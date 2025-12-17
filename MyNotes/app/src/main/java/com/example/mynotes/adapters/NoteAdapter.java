package com.example.mynotes.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.mynotes.R;
import com.example.mynotes.Model.Note;

import java.util.List;

public class NoteAdapter extends BaseAdapter {
    private Context context;
    private List<Note> notes;
    private LayoutInflater inflater;

    public NoteAdapter(Context context, List<Note> notes) {
        this.context = context;
        this.notes = notes;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return notes.size();
    }

    @Override
    public Object getItem(int position) {
        return notes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_note, parent, false);
            holder = new ViewHolder();
            holder.tvTitle = convertView.findViewById(R.id.tvNoteTitle);
            holder.tvDate = convertView.findViewById(R.id.tvNoteDate);
            holder.tvPriority = convertView.findViewById(R.id.tvNotePriority);
            holder.priorityIndicator = convertView.findViewById(R.id.priorityIndicator);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Note note = notes.get(position);
        holder.tvTitle.setText(note.getNom());
        holder.tvDate.setText(note.getDate());
        holder.tvPriority.setText("Priorité: " + note.getPriorite());

        // Définir la couleur selon la priorité
        int color;
        switch (note.getPriorite().toLowerCase()) {
            case "haute":
                color = Color.parseColor("#FF5252"); // Rouge
                break;
            case "moyenne":
                color = Color.parseColor("#FFA726"); // Orange
                break;
            case "basse":
                color = Color.parseColor("#66BB6A"); // Vert
                break;
            default:
                color = Color.parseColor("#9E9E9E"); // Gris
                break;
        }
        holder.priorityIndicator.setBackgroundColor(color);

        return convertView;
    }

    static class ViewHolder {
        TextView tvTitle;
        TextView tvDate;
        TextView tvPriority;
        View priorityIndicator;
    }
}