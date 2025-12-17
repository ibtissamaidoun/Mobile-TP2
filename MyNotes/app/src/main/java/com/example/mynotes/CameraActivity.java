package com.example.mynotes;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CameraActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA = 100;
    private static final int REQUEST_GALLERY = 101;
    private static final int PERMISSION_CAMERA = 200;
    private static final int PERMISSION_STORAGE = 201;

    private ImageView ivCapturedImage;
    private Button btnCapturePhoto, btnViewGallery, btnSavePhoto, btnBack;
    private TextView tvInstruction;

    private Bitmap capturedBitmap;
    private String currentPhotoPath;
    private boolean hasImage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        initializeViews();
        setupListeners();
    }

    private void initializeViews() {
        ivCapturedImage = findViewById(R.id.ivCapturedImage);
        btnCapturePhoto = findViewById(R.id.btnCapturePhoto);
        btnViewGallery = findViewById(R.id.btnViewGallery);
        btnSavePhoto = findViewById(R.id.btnSavePhoto);
        btnBack = findViewById(R.id.btnBack);
        tvInstruction = findViewById(R.id.tvInstruction);
    }

    private void setupListeners() {
        btnCapturePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkCameraPermission()) {
                    openCamera();
                } else {
                    requestCameraPermission();
                }
            }
        });

        btnViewGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkStoragePermission()) {
                    openGallery();
                } else {
                    requestStoragePermission();
                }
            }
        });

        btnSavePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hasImage && capturedBitmap != null) {
                    saveImageAndReturn();
                } else {
                    Toast.makeText(CameraActivity.this,
                            "Aucune image à sauvegarder", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hasImage) {
                    showExitConfirmation();
                } else {
                    finish();
                }
            }
        });
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                Manifest.permission.CAMERA)) {
            new AlertDialog.Builder(this)
                    .setTitle("Permission Caméra")
                    .setMessage("Cette application a besoin d'accéder à la caméra pour capturer des photos.")
                    .setPositiveButton("OK", (dialog, which) -> {
                        ActivityCompat.requestPermissions(CameraActivity.this,
                                new String[]{Manifest.permission.CAMERA}, PERMISSION_CAMERA);
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, PERMISSION_CAMERA);
        }
    }

    private boolean checkStoragePermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestStoragePermission() {
        String permission;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        ActivityCompat.requestPermissions(this,
                new String[]{permission}, PERMISSION_STORAGE);
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(cameraIntent, REQUEST_CAMERA);
        } else {
            Toast.makeText(this, "Caméra non disponible sur cet appareil",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryIntent.setType("image/*");
        if (galleryIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(galleryIntent, REQUEST_GALLERY);
        } else {
            Toast.makeText(this, "Galerie non disponible", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_CAMERA && data != null) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    capturedBitmap = (Bitmap) extras.get("data");
                    displayImage(capturedBitmap);
                }
            } else if (requestCode == REQUEST_GALLERY && data != null) {
                Uri selectedImageUri = data.getData();
                try {
                    capturedBitmap = MediaStore.Images.Media.getBitmap(
                            getContentResolver(), selectedImageUri);
                    displayImage(capturedBitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Erreur lors du chargement de l'image",
                            Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void displayImage(Bitmap bitmap) {
        if (bitmap != null) {
            ivCapturedImage.setImageBitmap(bitmap);
            tvInstruction.setVisibility(View.GONE);
            btnSavePhoto.setVisibility(View.VISIBLE);
            hasImage = true;
            Toast.makeText(this, "Image chargée avec succès", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Sauvegarde l'image ET retourne à AddNoteActivity avec le chemin
     */
    private void saveImageAndReturn() {
        try {
            // Créer un nom de fichier unique
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss",
                    Locale.getDefault()).format(new Date());
            String fileName = "NOTE_IMG_" + timeStamp + ".jpg";

            // Obtenir le dossier de stockage
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (storageDir != null && !storageDir.exists()) {
                storageDir.mkdirs();
            }

            // Créer le fichier
            File imageFile = new File(storageDir, fileName);
            currentPhotoPath = imageFile.getAbsolutePath();

            // Sauvegarder l'image
            FileOutputStream fos = new FileOutputStream(imageFile);
            capturedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
            fos.close();

            // Notifier la galerie
            notifyGallery(imageFile);

            // Retourner le chemin de la photo à AddNoteActivity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("photoPath", currentPhotoPath);
            setResult(RESULT_OK, resultIntent);

            Toast.makeText(this, "Photo sauvegardée avec succès !", Toast.LENGTH_SHORT).show();

            // Fermer l'activité et retourner
            finish();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this,
                    "Erreur lors de la sauvegarde : " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void notifyGallery(File file) {
        Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        Uri contentUri = Uri.fromFile(file);
        mediaScanIntent.setData(contentUri);
        sendBroadcast(mediaScanIntent);
    }

    private void showExitConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Quitter")
                .setMessage("Voulez-vous quitter sans sauvegarder la photo ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    // Quitter sans sauvegarder
                    setResult(RESULT_CANCELED);
                    finish();
                })
                .setNegativeButton("Non", null)
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission caméra accordée", Toast.LENGTH_SHORT).show();
                openCamera();
            } else {
                Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PERMISSION_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission stockage accordée", Toast.LENGTH_SHORT).show();
                openGallery();
            } else {
                Toast.makeText(this, "Permission stockage refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (hasImage) {
            showExitConfirmation();
        } else {
            super.onBackPressed();
        }
    }
}