package com.example.healthline;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private Button loginButton, registerButton, aboutUsButton;
    private FirebaseFirestore db;
    private FirebaseAuth authen;

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = authen.getCurrentUser();
        if (currentUser != null) {
            startActivity(new Intent(MainActivity.this, homeActivity.class));
            finish();

        }else{
            hospitalAlert();
        }
    }

    private void hospitalAlert(){
        Dialog notice = new Dialog(this);
        notice.requestWindowFeature(Window.FEATURE_NO_TITLE);
        notice.setContentView(R.layout.available_hospitals_warning);
        notice.setCancelable(true);

        Button yes = notice.findViewById(R.id.btnUnderstand);
        yes.setOnClickListener(v -> {notice.dismiss();});

        notice.show();
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        authen = FirebaseAuth.getInstance();

        loginButton = findViewById(R.id.buttonLogin);
        registerButton = findViewById(R.id.buttonRegister);
        aboutUsButton = findViewById(R.id.buttonAboutUs);

        loginButton.setOnClickListener(v -> {
            db.collection("loginInformation")
                    .whereGreaterThanOrEqualTo("email", "a@gmail.com")
                    .whereGreaterThanOrEqualTo("email", "0@gmail.com")
                    .whereLessThanOrEqualTo("email", "z@gmail.com")
                    .whereGreaterThanOrEqualTo("email", "9@gmail.com")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            if (task.getResult() != null && !task.getResult().isEmpty()) {
                                startActivity(new Intent(MainActivity.this, loginActivity.class));
                            } else {
                                Toast.makeText(MainActivity.this,"No accounts found. Please register.",Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(MainActivity.this, registerActivity.class));
                            }
                        } else {
                            Toast.makeText(MainActivity.this,"Error checking accounts",Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        registerButton.setOnClickListener(v -> {startActivity(new Intent(MainActivity.this, registerActivity.class));});

        aboutUsButton.setOnClickListener(v -> {aboutUsDialog();});
    }

    private void aboutUsDialog(){
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.about_us);
        dialog.setCancelable(true);

        Button close = dialog.findViewById(R.id.btnClose);
        close.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}