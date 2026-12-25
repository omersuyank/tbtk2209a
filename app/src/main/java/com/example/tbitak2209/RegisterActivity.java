package com.example.tbitak2209;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    private EditText fullName, emailText, phoneNumber, passwordText, teacherInviteCode;
    private RadioGroup roleGroup;
    private RadioButton radioStudent, radioTeacher;
    private Button registerButton;

    private static final String REGISTER_URL = "http://10.33.41.243:8000/Session/register";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Bileşenleri Tanımlama
        fullName = findViewById(R.id.fullName);
        emailText = findViewById(R.id.emailText);
        phoneNumber = findViewById(R.id.phoneNumber);
        passwordText = findViewById(R.id.passwordText);
        teacherInviteCode = findViewById(R.id.teacherInviteCode);
        roleGroup = findViewById(R.id.roleGroup);
        radioStudent = findViewById(R.id.radioStudent);
        radioTeacher = findViewById(R.id.radioTeacher);
        registerButton = findViewById(R.id.registerButton);

        // Rol Seçimine Göre Eğitmen Davet Kodunu Gizleme / Gösterme
        roleGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioTeacher) {
                teacherInviteCode.setVisibility(View.VISIBLE);
            } else {
                teacherInviteCode.setVisibility(View.GONE);
            }
        });

        // Kayıt Ol Butonu İşlevi
        registerButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String fullNameText = fullName.getText().toString().trim();
        String[] nameParts = fullNameText.split(" ", 2);
        String name = nameParts[0];
        String surname = (nameParts.length > 1) ? nameParts[1] : "";
        String email = emailText.getText().toString().trim();
        String phone = phoneNumber.getText().toString().trim();
        String password = passwordText.getText().toString().trim();
        String inviteCode = teacherInviteCode.getText().toString().trim();
        boolean isTeacher = radioTeacher.isChecked();

        // Zorunlu Alan Kontrolleri
        if (name.isEmpty() || surname.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Eğitmenler İçin Davet Kodu Kontrolü
        if (isTeacher && inviteCode.isEmpty()) {
            Toast.makeText(this, "Eğitmen kaydı için davet kodu gereklidir!", Toast.LENGTH_SHORT).show();
            return;
        }

        // JSON Objesi Oluşturma
        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("name", name);
            requestBody.put("surname", surname);
            requestBody.put("email", email);
            requestBody.put("phone", phone);
            requestBody.put("password", password);

            if (isTeacher) {
                requestBody.put("invite_code", inviteCode);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        // API'ye Kayıt Talebi Gönderme
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                REGISTER_URL,
                requestBody,
                response -> {
                    try {
                        String message = response.getString("message");
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();

                        // Kayıt başarılı ise giriş ekranına yönlendir
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(RegisterActivity.this, "Yanıtlama hatası!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("API_ERROR", error.toString());
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String errorMessage = new String(error.networkResponse.data);
                            JSONObject errorJson = new JSONObject(errorMessage);
                            String message = errorJson.optString("error", "Bilinmeyen hata oluştu!");
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(RegisterActivity.this, "Sunucu hatası!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(RegisterActivity.this, "Sunucuya bağlanılamadı!", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        queue.add(jsonObjectRequest);
    }
}
