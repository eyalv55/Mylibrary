package com.example.mylibrary;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    EditText etBook, etAuthor, etPages, etRead;
    TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                });

        db = FirebaseFirestore.getInstance();

        Button btnSave = findViewById(R.id.btnSave);
        Button btnLoad = findViewById(R.id.btnLoad);
        etBook = findViewById(R.id.etBook);
        etAuthor = findViewById(R.id.etAuthor);
        etPages = findViewById(R.id.etPages);
        etRead = findViewById(R.id.etRead);
        tvStatus = findViewById(R.id.tvStatus);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pagesText = etPages.getText().toString();
                String readText = etRead.getText().toString();

                String book = etBook.getText().toString();
                if (book.isEmpty()) {
                    etBook.setError("חובה למלא שם ספר");
                    etBook.requestFocus();
                    return;
                }

                String author = etAuthor.getText().toString();
                if (author.isEmpty()) {
                    etAuthor.setError("חובה למלא שם סופר");
                    etAuthor.requestFocus();
                    return;
                }

                if (pagesText.isEmpty()) {
                    etPages.setError("חובה למלא מספר עמודים");
                    etPages.requestFocus();
                    return;
                }
                if (readText.isEmpty()) {
                    etRead.setError("חובה למלא מספר עמודים שנקראו");
                    etRead.requestFocus();
                    return;
                }
                int read = Integer.parseInt(readText);

                int pages = Integer.parseInt(pagesText);
                if(read > pages)
                {
                    etRead.setError("מספר העמודים שנקראו לא יכול להיות גדול ממספר העמודים בספר");
                    return;

                }
                {

                }

                Map<String, Object> bookData = new HashMap<>();
                bookData.put("title", book);
                bookData.put("author", author);
                bookData.put("pages", pages);
                bookData.put("pagesRead",read);

                tvStatus.setText("שומר...");

                db.collection("books").document("current").set(bookData)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                tvStatus.setText("נשמר בענן");
                                Toast.makeText(
                                        MainActivity.this,
                                        "הספר נשמר",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                tvStatus.setText(
                                        "השמירה נכשלה: " + e.getMessage()
                                );
                            }
                        });
            }
        });
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvStatus.setText("טוען...");

                db.collection("books").document("current").get()
                        .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot doc) {
                                if (!doc.exists()) {
                                    tvStatus.setText("עוד אין ספר שמור");
                                    return;
                                }
                                etBook.setText(doc.getString("title"));
                                etAuthor.setText(doc.getString("author"));
                                tvStatus.setText("נטען מהענן");
                                Long pages = doc.getLong("pages");
                                if (pages != null) {
                                    etPages.setText(String.valueOf(pages));
                                } else {
                                    etPages.setText("");
                                }
                                Long read = doc.getLong("pagesRead");
                                {
                                    if(read != null)
                                    {
                                        etRead.setText(String.valueOf(read));
                                    }
                                    else {
                                        etRead.setText("");
                                    }
                                }
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                            }
                        });
            }
        });

    }
    private void showProgress(long pagesRead, long pages) {
        long percent = pagesRead * 100 / pages;
        tvStatus.setText("קראת " + pagesRead + " מתוך " + pages + " עמודים (" + percent + "%)");
    }
}