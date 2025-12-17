package com.example.mynotes;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import android.net.Uri;
import java.io.File;


import androidx.appcompat.app.AppCompatActivity;

import com.example.mynotes.Model.Note;

public class DetailsNoteActivity extends AppCompatActivity {

    private TextView tvDetailTitle, tvDetailDate, tvDetailPriority, tvDetailDescription;
    private ImageView ivDetailPhoto;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_note);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailPriority = findViewById(R.id.tvDetailPriority);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        ivDetailPhoto = findViewById(R.id.ivDetailPhoto);
        btnBack = findViewById(R.id.btnBack);

        Note note = (Note) getIntent().getSerializableExtra("note");

        if (note != null) {
            tvDetailTitle.setText(note.getNom());
            tvDetailDate.setText(note.getDate());
            tvDetailPriority.setText(note.getPriorite());
            tvDetailDescription.setText(note.getDescription());

            // Couleur priorité (ton code existant)
            int color;
            switch (note.getPriorite().toLowerCase()) {
                case "haute":
                    color = Color.parseColor("#FF5252");
                    break;
                case "moyenne":
                    color = Color.parseColor("#FFA726");
                    break;
                case "basse":
                    color = Color.parseColor("#66BB6A");
                    break;
                default:
                    color = Color.parseColor("#9E9E9E");
                    break;
            }
            tvDetailPriority.setBackgroundColor(color);

            // ✅ AFFICHER LA PHOTO
            String photoPath = note.getPhotoPath();
            if (photoPath != null && !photoPath.isEmpty()) {

                // Cas 1 : Uri (content://...)
                if (photoPath.startsWith("content://")) {
                    ivDetailPhoto.setImageURI(Uri.parse(photoPath));
                    ivDetailPhoto.setVisibility(View.VISIBLE);
                }
                // Cas 2 : chemin fichier (/storage/...)
                else {
                    File imgFile = new File(photoPath);
                    if (imgFile.exists()) {
                        ivDetailPhoto.setImageURI(Uri.fromFile(imgFile));
                        ivDetailPhoto.setVisibility(View.VISIBLE);
                    }
                }
            }
        }

        btnBack.setOnClickListener(v -> finish());
    }
}
