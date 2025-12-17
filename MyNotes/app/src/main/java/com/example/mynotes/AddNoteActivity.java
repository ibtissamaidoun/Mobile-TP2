package com.example.mynotes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mynotes.Model.Note;
import com.google.android.material.textfield.TextInputEditText;

public class AddNoteActivity extends AppCompatActivity {

    private static final int REQUEST_PHOTO = 200;

    private TextInputEditText etNoteName;
    private TextInputEditText etNoteDescription;
    private DatePicker datePickerNote;
    private Spinner spinnerPriority;
    private Button btnSave;
    private Button btnCancel;
    private Button btnAddPhoto;
    private String photoPath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        // Initialiser les vues
        etNoteName = findViewById(R.id.etNoteName);
        etNoteDescription = findViewById(R.id.etNoteDescription);
        datePickerNote = findViewById(R.id.datePickerNote);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnAddPhoto = findViewById(R.id.btnAddPhoto);

        // Configurer le Spinner pour les priorités
        setupPrioritySpinner();

        // Gérer le clic sur le bouton Enregistrer
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });

        // Gérer le clic sur le bouton Annuler
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Gérer le clic sur le bouton Ajouter Photo
        btnAddPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ouvrir CameraActivity
                Intent intent = new Intent(AddNoteActivity.this, CameraActivity.class);
                startActivityForResult(intent, REQUEST_PHOTO);
            }
        });
    }

    private void setupPrioritySpinner() {
        String[] priorities = {"Basse", "Moyenne", "Haute"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);
        spinnerPriority.setSelection(1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_PHOTO && resultCode == RESULT_OK && data != null) {
            // Récupérer le chemin de la photo
            photoPath = data.getStringExtra("photoPath");

            if (photoPath != null && !photoPath.isEmpty()) {
                // Mettre à jour le bouton pour indiquer qu'une photo est ajoutée
                btnAddPhoto.setText("📷 Photo ajoutée ✓");
                btnAddPhoto.setBackgroundTintList(
                        getResources().getColorStateList(android.R.color.holo_green_dark)
                );
                Toast.makeText(this, "Photo ajoutée avec succès", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_PHOTO && resultCode == RESULT_CANCELED) {
            // L'utilisateur a annulé sans sauvegarder
            Toast.makeText(this, "Ajout de photo annulé", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveNote() {
        // Récupérer les valeurs
        String nom = etNoteName.getText().toString().trim();
        String description = etNoteDescription.getText().toString().trim();
        String priorite = spinnerPriority.getSelectedItem().toString();

        // Récupérer la date du DatePicker
        int day = datePickerNote.getDayOfMonth();
        int month = datePickerNote.getMonth() + 1;
        int year = datePickerNote.getYear();
        String date = String.format("%02d/%02d/%d", day, month, year);

        // Validation
        if (nom.isEmpty()) {
            etNoteName.setError("Le titre est obligatoire");
            etNoteName.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etNoteDescription.setError("La description est obligatoire");
            etNoteDescription.requestFocus();
            return;
        }

        // Créer la nouvelle note
        Note newNote = new Note(nom, description, date, priorite);

        // Ajouter le chemin de la photo si elle existe
        if (photoPath != null && !photoPath.isEmpty()) {
            newNote.setPhotoPath(photoPath);
        }

        // Retourner la note à l'activité précédente
        Intent resultIntent = new Intent();
        resultIntent.putExtra("newNote", newNote);
        setResult(RESULT_OK, resultIntent);

        Toast.makeText(this, "Note enregistrée avec succès", Toast.LENGTH_SHORT).show();
        finish();
    }
}