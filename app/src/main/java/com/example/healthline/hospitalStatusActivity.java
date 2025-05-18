package com.example.healthline;

import android.app.Dialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class hospitalStatusActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private RecyclerView recyclerView;
    private statusAdapter adapter;
    private Spinner hospitalSpinner;
    private Dialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hospital_status);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.statusRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        hospitalSpinner = findViewById(R.id.departmentSpinner);

        progressDialog = new Dialog(this);
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setContentView(R.layout.loading_progressbar);
        progressDialog.setCancelable(false);

        loadHospitals();
    }

    private void loadHospitals() {
        showLoadingDialog();
        db.collection("hospitals").get()
                .addOnCompleteListener(task -> {
                    dismissLoadingDialog();
                    if (task.isSuccessful()) {
                        List<String> hospitals = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            hospitals.add(doc.getString("name"));
                        }
                        setupHospitalSpinner(hospitals);
                    } else {
                        Toast.makeText(this, "Failed to load hospitals", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupHospitalSpinner(List<String> hospitals) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hospitals);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        hospitalSpinner.setAdapter(adapter);

        hospitalSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadDepartments(hospitals.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Toast.makeText(hospitalStatusActivity.this, "Failed to load hospitals", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void loadDepartments(String hospitalName) {
        db.collection("hospitals")
                .whereEqualTo("name", hospitalName)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        String hospitalId = task.getResult().getDocuments().get(0).getId();
                        fetchDepartmentData(hospitalId);
                    }
                });
    }

    private void fetchDepartmentData(String hospitalId) {
        showLoadingDialog();
        db.collection("hospitals")
                .document(hospitalId)
                .collection("departments")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        List<Status> departments = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : querySnapshot) {
                            String departmentName = doc.getString("departmentName");
                            String doctorName = doc.getString("doctorName");
                            Long currentQueue = doc.getLong("currentQueue");
                            boolean isOpen = doc.getBoolean("isOpen");
                            if (currentQueue == null) {
                                currentQueue = 0L;
                            }
                            departments.add(new Status(departmentName, doctorName, currentQueue.intValue(), isOpen));
                        }
                        adapter = new statusAdapter(departments);
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(hospitalStatusActivity.this, "No departments found for this hospital", Toast.LENGTH_SHORT).show();
                    }
                    dismissLoadingDialog();
                })
                .addOnFailureListener(e -> {
                    dismissLoadingDialog();
                    Toast.makeText(hospitalStatusActivity.this, "Failed to load departments: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoadingDialog() {
        if (!progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    private void dismissLoadingDialog() {
        if (progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}

