package com.example.mynotes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mynotes.Model.Note;
import com.example.mynotes.adapters.NoteAdapter;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class NoteListActivity extends AppCompatActivity {
    private ListView listViewNotes;
    private FloatingActionButton fabAddNote;
    private TextView tvEmptyList;
    private ArrayList<Note> notesList;
    private NoteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_list);

        // Initialiser les vues
        listViewNotes = findViewById(R.id.listViewNotes);
        fabAddNote = findViewById(R.id.fabAddNote);
        tvEmptyList = findViewById(R.id.tvEmptyList);

        // Initialiser la liste des notes
        notesList = new ArrayList<>();

        // Ajouter des notes d'exemple (optionnel)
        ajouterNotesExemple();

        // Créer l'adaptateur
        adapter = new NoteAdapter(this, notesList);
        listViewNotes.setAdapter(adapter);

        // Afficher/cacher le message vide
        updateEmptyView();

        // Clic sur le bouton ajouter
        fabAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NoteListActivity.this, AddNoteActivity.class);
                startActivityForResult(intent, 1);
            }
        });

        // Clic sur un élément de la liste
        listViewNotes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Note note = notesList.get(position);
                Intent intent = new Intent(NoteListActivity.this, DetailsNoteActivity.class);
                intent.putExtra("note", note);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            Note newNote = (Note) data.getSerializableExtra("newNote");
            if (newNote != null) {
                notesList.add(newNote);
                adapter.notifyDataSetChanged();
                updateEmptyView();
            }
        }
    }

    private void updateEmptyView() {
        if (notesList.isEmpty()) {
            tvEmptyList.setVisibility(View.VISIBLE);
            listViewNotes.setVisibility(View.GONE);
        } else {
            tvEmptyList.setVisibility(View.GONE);
            listViewNotes.setVisibility(View.VISIBLE);
        }
    }

    private void ajouterNotesExemple() {
        // Notes d'exemple pour tester
        notesList.add(new Note("Réunion projet", "Discuter des nouvelles fonctionnalités", "15/12/2024", "Haute"));
        notesList.add(new Note("Courses", "Acheter du pain et du lait", "16/12/2024", "Basse"));

    }
}