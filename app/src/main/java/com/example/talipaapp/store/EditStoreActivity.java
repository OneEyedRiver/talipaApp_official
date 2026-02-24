package com.example.talipaapp.store;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.talipaapp.ApiService;
import com.example.talipaapp.BaseActivity;
import com.example.talipaapp.MenuActivity;
import com.example.talipaapp.R;
import com.example.talipaapp.map.MapActivity;
import com.example.talipaapp.map.MapPickerActivity;
import com.example.talipaapp.network.RetrofitClient;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditStoreActivity extends BaseActivity {

    EditText edtStoreName, edtPhone, edtEmail, edtAddress,
            edtPostalCode, edtCity, edtState,
            edtLatitude, edtLongitude;

    Button btnSubmit, btnReset, btnBack, btnPickLocation;
    ProgressBar progressBar;

    ApiService apiService;
    String token;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setBaseContentView(R.layout.activity_edit_store); // YOUR XML
        setHeaderTitle("Edit Store");

        initViews();
        initApi();
        loadStore();
        setupActions();
    }

    private void initViews() {
        edtStoreName = findViewById(R.id.edtStoreName);
        edtPhone = findViewById(R.id.edtPhone);
        edtEmail = findViewById(R.id.edtEmail);
        edtAddress = findViewById(R.id.edtAddress);
        edtPostalCode = findViewById(R.id.edtPostalCode);
        edtCity = findViewById(R.id.edtCity);
        edtState = findViewById(R.id.edtState);
        edtLatitude = findViewById(R.id.edtLatitude);
        edtLongitude = findViewById(R.id.edtLongitude);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnReset = findViewById(R.id.btnReset);
        btnBack = findViewById(R.id.btnBack);
        btnPickLocation = findViewById(R.id.btnPickLocation);

        progressBar = findViewById(R.id.progressBar);
    }

    private void initApi() {
        SharedPreferences prefs =
                getSharedPreferences("com.example.talipaapp", MODE_PRIVATE);
        token = prefs.getString("token", null);

        apiService = RetrofitClient.getInstance().create(ApiService.class);
    }

    // 🔹 LOAD STORE (GET)
    private void loadStore() {
        progressBar.setVisibility(View.VISIBLE);

        apiService.showStore("Bearer " + token)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call,
                                           Response<JsonObject> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            JsonObject s = response.body();

                            edtStoreName.setText(s.get("store_name").getAsString());
                            edtPhone.setText(s.get("phone_number").getAsString());
                            edtEmail.setText(s.get("email").getAsString());
                            edtAddress.setText(s.get("store_address").getAsString());
                            edtPostalCode.setText(s.get("postal_code").getAsString());
                            edtCity.setText(s.get("city").getAsString());
                            edtState.setText(s.get("state").getAsString());
                            edtLatitude.setText(s.get("latitude").getAsString());
                            edtLongitude.setText(s.get("longitude").getAsString());
                        } else {
                            Toast.makeText(EditStoreActivity.this,
                                    "Failed to load store",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(EditStoreActivity.this,
                                "Network error",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // 🔹 BUTTON ACTIONS
    private void setupActions() {

        btnSubmit.setOnClickListener(v -> updateStore());

        btnReset.setOnClickListener(v -> loadStore());

        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(this, SellActivity.class));
            finish();
        });
        btnPickLocation.setOnClickListener(v -> {
            double lat = 14.6042;
            double lon = 120.9822;

            if (!edtLatitude.getText().toString().isEmpty()) {
                lat = Double.parseDouble(edtLatitude.getText().toString());
            }
            if (!edtLongitude.getText().toString().isEmpty()) {
                lon = Double.parseDouble(edtLongitude.getText().toString());
            }

            Intent intent = new Intent(EditStoreActivity.this, MapPickerActivity.class);
            intent.putExtra("latitude", lat);
            intent.putExtra("longitude", lon);
            startActivityForResult(intent, 101);
        });




    }

    // 🔹 UPDATE STORE (PUT)
    private void updateStore() {
        progressBar.setVisibility(View.VISIBLE);

        JsonObject body = new JsonObject();
        body.addProperty("store_name", edtStoreName.getText().toString());
        body.addProperty("store_phoneNumber", edtPhone.getText().toString());
        body.addProperty("store_email", edtEmail.getText().toString());
        body.addProperty("store_address", edtAddress.getText().toString());
        body.addProperty("store_postalCode", edtPostalCode.getText().toString());
        body.addProperty("store_city", edtCity.getText().toString());
        body.addProperty("store_state", edtState.getText().toString());
        body.addProperty("latitude", edtLatitude.getText().toString());
        body.addProperty("longitude", edtLongitude.getText().toString());

        apiService.updateStore("Bearer " + token, body)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call,
                                           Response<JsonObject> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful()) {
                            Toast.makeText(EditStoreActivity.this,
                                    "Store updated successfully",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(EditStoreActivity.this,
                                    "Validation failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(EditStoreActivity.this,
                                "Network error",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            double lat = data.getDoubleExtra("latitude", 0);
            double lon = data.getDoubleExtra("longitude", 0);
            edtLatitude.setText(String.valueOf(lat));
            edtLongitude.setText(String.valueOf(lon));
        }
    }



}
