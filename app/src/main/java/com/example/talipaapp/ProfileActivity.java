package com.example.talipaapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.talipaapp.R;
import com.example.talipaapp.network.RetrofitClient;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import retrofit2.Call;

public class ProfileActivity extends BaseActivity {

//    TextView txtName, txtUsername, txtEmail, txtPhone, txtRole;
EditText txtName, txtUsername, txtEmail, txtPhone, txtRole;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setBaseContentView(R.layout.activity_profile);
        initBottomNavigation(R.id.nav_home);
        txtName = findViewById(R.id.txtName);
        txtUsername = findViewById(R.id.txtUsername);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        txtRole = findViewById(R.id.txtRole);

        fetchUserInfo();
        Button btn_back= findViewById(R.id.btn_back);


        btn_back.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), MenuActivity.class));
            finish();
        });
    }

    private void fetchUserInfo() {

        SharedPreferences prefs =
                getSharedPreferences("com.example.talipaapp", MODE_PRIVATE);

        String token = prefs.getString("token", null);

        if (token == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService    apiService = RetrofitClient.getInstance().create(ApiService.class);


        Call<JsonObject> call =
                apiService.getUserInfo("Bearer " + token);

        call.enqueue(new retrofit2.Callback<com.google.gson.JsonObject>() {
            @Override
            public void onResponse(
                    Call<com.google.gson.JsonObject> call,
                    retrofit2.Response<com.google.gson.JsonObject> response
            ) {

                if (response.isSuccessful() && response.body() != null) {
                    displayUser(response.body());
                } else if (response.code() == 401) {
                    Toast.makeText(ProfileActivity.this,
                            "Session expired. Please login again.",
                            Toast.LENGTH_SHORT).show();


                } else {
                    Toast.makeText(ProfileActivity.this,
                            "Failed to load profile",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(
                    Call<com.google.gson.JsonObject> call,
                    Throwable t
            ) {
                Toast.makeText(ProfileActivity.this,
                        "Network error",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayUser(com.google.gson.JsonObject user) {

        String fullName =
                user.get("f_name").getAsString() + " " +
                        user.get("l_name").getAsString();

        txtName.setText(fullName);
        txtUsername.setText(user.get("username").getAsString());
        txtEmail.setText(user.get("email").getAsString());
        txtPhone.setText(user.get("phone_number").getAsString());

        boolean isSeller = user.get("is_seller").getAsInt() == 1;
        boolean isAdmin = user.get("is_admin").getAsInt() == 1;

        if (isAdmin) {
            txtRole.setText("Admin");
        } else if (isSeller) {
            txtRole.setText("Seller");
        } else {
            txtRole.setText("User");
        }
    }

}
