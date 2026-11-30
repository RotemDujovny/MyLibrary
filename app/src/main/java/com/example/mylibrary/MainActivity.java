package com.example.mylibrary;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import android.content.DialogInterface;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    EditText etBook, etAuthor, etPages, etRead;
    Button btnSave, btnLoad, btnDelete;
    TextView tvTitle, tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        tvTitle = findViewById(R.id.tvTitle);
        etBook = findViewById(R.id.etBook);
        etAuthor = findViewById(R.id.etAuthor);
        etPages = findViewById(R.id.etPages);
        etRead = findViewById(R.id.etRead);
        btnSave = findViewById(R.id.btnSave);
        btnLoad = findViewById(R.id.btnLoad);
        btnDelete = findViewById(R.id.btnDelete);
        tvStatus = findViewById(R.id.tvStatus);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (etBook.getText().toString().trim().isEmpty()) {
                    etBook.setError("נא למלא שם ספר");
                    return;
                }
                if (etAuthor.getText().toString().trim().isEmpty()) {
                    etAuthor.setError("נא למלא שם סופר");
                    return;
                }
                if (etPages.getText().toString().trim().isEmpty()) {
                    etPages.setError("נא למלא מספר עמודים");
                    return;
                }
                int pages = Integer.parseInt(etPages.getText().toString().trim());

                if (etRead.getText().toString().trim().isEmpty()) {
                    etRead.setError("נא למלא כמה עמודים קראת");
                    return;
                }
                int pagesRead = Integer.parseInt(etRead.getText().toString().trim());
                if (pagesRead > pages) {
                    etRead.setError("המספר צריך להיות בין 0 ל-" + pages);
                    return;
                }

                Book book = new Book(
                        etBook.getText().toString(),
                        etAuthor.getText().toString(),
                        pages,
                        pagesRead);

                tvStatus.setText("שומר...");

                db.collection("books").document("current").set(book)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                showProgress(pagesRead, pages, "נשמר בענן");
                                Toast.makeText(MainActivity.this, "הספר נשמר", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                tvStatus.setText("השמירה נכשלה: " + e.getMessage());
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
                                Book book = doc.toObject(Book.class);
                                etBook.setText(book.getTitle());
                                etAuthor.setText(book.getAuthor());
                                Integer pages = book.getPages();
                                Integer pagesRead = book.getPagesRead();
                                etPages.setText(pages != null ? String.valueOf(pages) : "");
                                etRead.setText(pagesRead != null ? String.valueOf(pagesRead) : "");
                                if (pages != null && pagesRead != null) {
                                    showProgress(pagesRead, pages, "נטען מהענן");
                                } else {
                                    tvStatus.setText("נטען מהענן");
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

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // מוחקים רק אחרי אישור
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("מחיקת הספר")
                        .setMessage("למחוק את הספר מהענן?")
                        .setPositiveButton("מחיקה", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteBook();
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .show();
            }
        });
    }

    private void deleteBook() {
        tvStatus.setText("מוחק...");

        db.collection("books").document("current").delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        etBook.setText("");
                        etAuthor.setText("");
                        etPages.setText("");
                        etRead.setText("");
                        tvStatus.setText("הספר נמחק");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("המחיקה נכשלה: " + e.getMessage());
                    }
                });
    }

    // מציג את ההתקדמות אחרי שמירה ואחרי טעינה
    private void showProgress(long pagesRead, long pages, String fallback) {
        if (pages <= 0) {
            tvStatus.setText(fallback);
            return;
        }
        // קודם כופלים ב-100 ואז מחלקים, כדי שחלוקה בשלמים לא תחזיר 0
        long percent = pagesRead * 100 / pages;
        tvStatus.setText("קראת " + pagesRead + " מתוך " + pages + " עמודים (" + percent + "%)");
    }
}
