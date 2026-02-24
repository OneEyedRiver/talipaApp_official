package com.example.talipaapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.talipaapp.network.RetrofitClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegisterActivity extends BaseActivity {
    EditText edt_firstName, edt_lastName, edt_userName, edt_email,edt_phone, edt_password, edt_passwordConfirmation;
    ProgressBar progressBar;

    CheckBox cb_showPassword , cb_privacy, cb_terms;
    TextView  tv_privacy, tv_terms;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        progressBar = findViewById(R.id.progressBar);
        cb_showPassword = findViewById(R.id.cb_showPassword);



        edt_firstName= findViewById(R.id.edt_fname);
        edt_lastName= findViewById(R.id.edt_lname);
        edt_userName= findViewById(R.id.edt_uname);
        edt_email= findViewById(R.id.edt_email);
        edt_phone=findViewById(R.id.edt_phone);
        edt_password= findViewById(R.id.edt_password);
        edt_passwordConfirmation= findViewById(R.id.edt_passwordConfirmation);

        //terms and condition
        cb_privacy = findViewById(R.id.cb_privacy);
        cb_terms = findViewById(R.id.cb_terms);
        tv_privacy = findViewById(R.id.tv_privacy);
        tv_terms = findViewById(R.id.tv_terms);



        Button btn_register= findViewById(R.id.btn_register);
        Button btn_back= findViewById(R.id.btn_back);


        btn_register.setOnClickListener(v -> {
            if(!cb_privacy.isChecked() || !cb_terms.isChecked()){
                Toast.makeText(this, "Please accept Privacy Policy and Terms & Conditions", Toast.LENGTH_SHORT).show();
                return;
            }

            regUser();

        });

        btn_back.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        });

        cb_showPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                edt_password.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                edt_passwordConfirmation.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                edt_password.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                edt_passwordConfirmation.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }

            // Keep cursor at end
            edt_password.setSelection(edt_password.getText().length());
            edt_passwordConfirmation.setSelection(edt_passwordConfirmation.getText().length());
        });



        tv_privacy.setOnClickListener(v -> {

            String privacyText =
                    "PRIVACY POLICY\n\n" +
                            "Effective Date: 2/18/26 \n\n" +
                            "1. Information We Collect:\n" +
                            "- Account info: name, email, phone number\n" +
                            "- Location data: to show nearby markets and shops\n" +
                            "- Usage data: app interactions and preferences\n\n" +
                            "2. How We Use Your Data:\n" +
                            "- To provide app services\n" +
                            "- To improve user experience\n" +
                            "- To communicate updates or support\n\n" +
                            "3. Sharing Your Data:\n" +
                            "- We do NOT sell your data\n" +
                            "- Shared with shopkeepers only for transactions\n" +
                            "- Anonymized data may be used for analytics\n\n" +
                            "4. Data Security:\n" +
                            "- Industry-standard measures protect your data\n" +
                            "- You are responsible for keeping login credentials secure\n\n" +
                            "5. Your Rights:\n" +
                            "- Access, correct, or request deletion of your data\n" +
                            "- You can disable location services (some features may be limited)\n\n" +
                            "By using TalipaApp, you agree to this policy.";

            showPolicyDialog("Privacy Policy", privacyText);
        });



        tv_terms.setOnClickListener(v -> {

            String termsText =
                    "TERMS & CONDITIONS\n\n" +
                            "Effective Date: 2/18/26 \n\n" +
                            "1. Using TalipaApp:\n" +
                            "- Users must be at least 13 years old\n" +
                            "- Provide accurate information when creating an account\n\n" +
                            "2. User Responsibilities:\n" +
                            "- Do not post false or misleading information\n" +
                            "- Respect other users and shopkeepers\n" +
                            "- You are responsible for activity under your account\n\n" +
                            "3. Products and Transactions:\n" +
                            "- TalipaApp connects buyers and vendors\n" +
                            "- We are not responsible for product disputes or payments\n\n" +
                            "4. GPS and Location:\n" +
                            "- Location may be used to show nearby markets and shops\n" +
                            "- You can disable location access, but some features may not work\n\n" +
                            "5. Intellectual Property:\n" +
                            "- All content and logos are owned by TalipaApp\n" +
                            "- Do not copy or distribute without permission\n\n" +
                            "6. Limitation of Liability:\n" +
                            "- App provided \"as is\"; we are not liable for damages or disputes\n\n" +
                            "7. Changes to Terms:\n" +
                            "- We may update terms anytime; changes posted in app\n\n" +
                            "By using TalipaApp, you agree to these terms.";

            showPolicyDialog("Terms & Conditions", termsText);
        });


    }
    void showPolicyDialog(String title, String content){

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle(title);

        View view = getLayoutInflater().inflate(R.layout.dialog_policy, null);
        TextView tvContent = view.findViewById(R.id.tv_policyContent);

        tvContent.setText(content);

        builder.setView(view);
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    void regUser(){
        progressBar.setVisibility(View.VISIBLE);
        String f_name, l_name, username, email, phone_number, password, password_confirmation;
        f_name=edt_firstName.getText().toString();
        l_name=edt_lastName.getText().toString();
        username=edt_userName.getText().toString();
        email=edt_email.getText().toString();
        phone_number=edt_phone.getText().toString();

        password=edt_password.getText().toString();
        password_confirmation=edt_passwordConfirmation.getText().toString();
        boolean accepted_terms = cb_terms.isChecked();
        boolean accepted_privacy = cb_privacy.isChecked();


        ApiService apiService= RetrofitClient.getInstance().create(ApiService.class);



       User user = new User(f_name, l_name, username, email, phone_number,password,password_confirmation, accepted_terms, accepted_privacy);
        Call<ResponseBody> call=apiService.postRegister(user);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                progressBar.setVisibility(View.GONE);
                if(response.isSuccessful() && response.body() != null){
                    try {
                        String res = response.body().string();

                        JSONObject jsonObject = new JSONObject(res);
                        String statuz = jsonObject.getString("Status");

                        switch (statuz) {
                            case "error":
                                // "message" might be object or string
                                Object messageObj = jsonObject.get("message");
                                StringBuilder errorBuilder = new StringBuilder();

                                if (messageObj instanceof JSONObject) {
                                    JSONObject jsonErrors = (JSONObject) messageObj;

                                    if (jsonErrors.has("username")) {
                                        String usernameError = jsonErrors.getJSONArray("username").getString(0);
                                        errorBuilder.append(usernameError).append("\n");
                                    }
                                    if (jsonErrors.has("email")) {
                                        String phoneError = jsonErrors.getJSONArray("email").getString(0);
                                        errorBuilder.append(phoneError).append("\n");
                                    }

                                    if (jsonErrors.has("phone_number")) {
                                        String phoneError = jsonErrors.getJSONArray("phone_number").getString(0);
                                        errorBuilder.append(phoneError).append("\n");
                                    }
                                    if (jsonErrors.has("password")) {
                                        String phoneError = jsonErrors.getJSONArray("password").getString(0);
                                        errorBuilder.append(phoneError).append("\n");
                                    }

                                } else {
                                    // Plain string
                                    errorBuilder.append(messageObj.toString());
                                }

                                Toast.makeText(getApplicationContext(), errorBuilder.toString().trim(), Toast.LENGTH_SHORT).show();
                                break;

                            case "Success":
                                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                                Toast.makeText(getApplicationContext(), "Account Created!", Toast.LENGTH_SHORT).show();
                                finish();
                                break;
                        }

                    } catch (IOException | JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Parsing error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }



                }
                else{
                    Toast.makeText(getApplicationContext(), "Error please try again", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {

                progressBar.setVisibility(View.GONE);
                Toast.makeText(getApplicationContext(), "Error:" + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();


            }
        });
    }
}