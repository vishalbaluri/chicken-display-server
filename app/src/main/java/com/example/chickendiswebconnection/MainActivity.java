package com.example.chickendiswebconnection;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputFilter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Callback;
import okhttp3.Call;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Response;
import pl.droidsonroids.gif.GifImageView;

/** @noinspection ALL*/
public class MainActivity extends AppCompatActivity {

    // === 🔒 Secure placeholders (replace locally only) ===
    private static final String FIREBASE_API_KEY = "AIzaSyD3z4ZoT9KkjvOdenk0k6desuSlkfM7Ql4";
    private static final String FIREBASE_EMAIL = "chickendisplay1@gmail.com";
    private static final String FIREBASE_PASSWORD = "chicken@1234";

    private List<EditText> editTexts;
    private List<EditText> editTextList21to32;
    private final String prefsKey = "ESP32_DATA";

    // OkHttp client
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button buttonSend = findViewById(R.id.buttonSend);
        Button buttonClear = findViewById(R.id.buttonClear);
        Button buttonWifi = findViewById(R.id.buttonWifi);
        Button buttonSave = findViewById(R.id.buttonSave);
        EditText inputNumber = findViewById(R.id.inputNumber);
        Button setButton = findViewById(R.id.setButton);
        GifImageView gifImageView = findViewById(R.id.gifImageView);

        buttonWifi.setOnClickListener(v ->
                startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)));

        // ==== Initialize editTexts (rows 1–12) ====
        editTexts = new ArrayList<>();
        int[] editTextIds = {R.id.editText1, R.id.editText2, R.id.editText3, R.id.editText4, R.id.editText5,
                R.id.editText6, R.id.editText7, R.id.editText8, R.id.editText9, R.id.editText10, R.id.editText11,
                R.id.editText12};

        for (int id : editTextIds)
        {
            EditText editText = findViewById(id);
            editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(5)}); // total 5 characters including '.'
            setupEditTextWatcher(editText);
            editTexts.add(editText);
        }


        // ==== Rows 21–32 ====
        editTextList21to32 = new ArrayList<>();
        int[] editTextIds21to40 = {
                R.id.editText21, R.id.editText22, R.id.editText23, R.id.editText24, R.id.editText25,
                R.id.editText26, R.id.editText27, R.id.editText28, R.id.editText29, R.id.editText30,
                R.id.editText31, R.id.editText32
        };
        for (int id : editTextIds21to40) {
            editTextList21to32.add(findViewById(id));
        }

        // ==== Save & Restore secondary rows ====
        SharedPreferences prefs = getSharedPreferences("EDIT_TEXT_DATA", MODE_PRIVATE);
        buttonSave.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            for (int i = 0; i < editTextList21to32.size(); i++) {
                String value = editTextList21to32.get(i).getText().toString().trim();
                editor.putString("text" + (21 + i), value);
            }
            editor.apply();
            Toast.makeText(this, "Data saved!", Toast.LENGTH_SHORT).show();
        });
        for (int i = 0; i < editTextList21to32.size(); i++) {
            editTextList21to32.get(i).setText(prefs.getString("text" + (21 + i), ""));
        }

        // ==== Manage visible rows ====
        int savedCount = prefs.getInt("visible_row_count", 12);
        inputNumber.setText(String.valueOf(savedCount));
        updateVisibleRows(savedCount);
        setButton.setOnClickListener(v -> {
            String input = inputNumber.getText().toString().trim();
            if (input.isEmpty()) {
                Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show();
                return;
            }
            int count;
            try {
                count = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (count < 1 || count > 12) {
                Toast.makeText(this, "Enter between 1–12", Toast.LENGTH_SHORT).show();
                return;
            }
            updateVisibleRows(count);
            prefs.edit().putInt("visible_row_count", count).apply();
            Toast.makeText(this, count + " rows visible", Toast.LENGTH_SHORT).show();
        });

        loadSavedData();
        setupSaveButtonWatcher();

        buttonSend.setOnClickListener(v -> sendDataToFirebase());
        buttonClear.setOnClickListener(v -> clearDisplay());
    }

    private void updateVisibleRows(int count) {
        for (int i = 1; i <= 12; i++) {
            @SuppressLint("DiscouragedApi")
            int rowId = getResources().getIdentifier("row" + i, "id", getPackageName());
            LinearLayout row = findViewById(rowId);
            if (row != null) {
                row.setVisibility(i <= count ? View.VISIBLE : View.GONE);
                setChildrenEnabled(row, i <= count);
            }
        }
    }

    private void setChildrenEnabled(ViewGroup layout, boolean enabled) {
        for (int i = 0; i < layout.getChildCount(); i++)
            layout.getChildAt(i).setEnabled(enabled);
    }

    private void setupEditTextWatcher(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override public void afterTextChanged(Editable s) {
                String text = s.toString();

                // Avoid recursion from setText()
                editText.removeTextChangedListener(this);

                // Allow only one decimal point
                if (text.indexOf('.') != text.lastIndexOf('.')) {
                    Toast.makeText(MainActivity.this, "Only one decimal point allowed", Toast.LENGTH_SHORT).show();
                    text = text.substring(0, text.lastIndexOf('.'));
                }

                // Limit total length to 5 characters (including decimal point)
                if (text.length() > 5) {
                    Toast.makeText(MainActivity.this, "Max 5 digits allowed", Toast.LENGTH_SHORT).show();
                    text = text.substring(0, 5);
                }

                // Update text if modified
                if (!text.equals(s.toString())) {
                    editText.setText(text);
                    editText.setSelection(text.length());
                }

                editText.addTextChangedListener(this);
            }
        });
    }


    // ==== Login to Firebase Auth (REST API) ====
    private void loginToFirebase(FirebaseAuthCallback callback) {
        String url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + FIREBASE_API_KEY;
        JSONObject json = new JSONObject();
        try {
            json.put("email", MainActivity.FIREBASE_EMAIL);
            json.put("password", MainActivity.FIREBASE_PASSWORD);
            json.put("returnSecureToken", true);
        } catch (JSONException e) { e.printStackTrace(); }

        RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json"));
        Request request = new Request.Builder().url(url).post(body).build();

        client.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
            @Override public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful()) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show());
                    return;
                }
                try {
                    JSONObject resp = new JSONObject(response.body().string());
                    callback.onSuccess(resp.getString("idToken"));
                } catch (JSONException e) { e.printStackTrace(); }
            }
        });
    }

    interface FirebaseAuthCallback { void onSuccess(String idToken); }

    // ==== Send data to Firebase Realtime Database ====
    private void sendDataToFirebase() {
        loginToFirebase(idToken -> {
            JSONObject json = new JSONObject();
            try {
                for (int i = 0; i < editTexts.size(); i++) {
                    String value = editTexts.get(i).getText().toString().trim();
                    json.put("v" + (i + 1), value.isEmpty() ? " " : value);
                }
            } catch (JSONException e) { e.printStackTrace(); }

            String url = "https://chicken-display-project-dbf6c-default-rtdb.asia-southeast1.firebasedatabase.app/data.json?auth=" + idToken;
            RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json"));
            Request request = new Request.Builder().url(url).put(body).build();

            client.newCall(request).enqueue(new Callback() {
                @Override public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
                @Override public void onResponse(@NonNull Call call, @NonNull Response response) {
                    runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(MainActivity.this, "Data written to Server!", Toast.LENGTH_SHORT).show();
                            saveData();
                        } else {
                            Toast.makeText(MainActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        });
    }

    private void clearDisplay() {
        for (EditText et : editTexts) et.setText("");
        Toast.makeText(MainActivity.this, "All fields cleared.", Toast.LENGTH_SHORT).show();
    }

    private void setupSaveButtonWatcher() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {}
        };
        for (EditText editText : editTexts) editText.addTextChangedListener(watcher);
    }

    private void saveData() {
        SharedPreferences prefs = getSharedPreferences(prefsKey, MODE_PRIVATE);
        prefs.edit().clear().apply();
        SharedPreferences.Editor editor = prefs.edit();
        for (int i = 0; i < editTexts.size(); i++) {
            String value = editTexts.get(i).getText().toString().trim();
            if (!value.isEmpty()) editor.putString("v" + (i + 1), value);
        }
        editor.apply();
    }

    private void loadSavedData() {
        SharedPreferences prefs = getSharedPreferences(prefsKey, MODE_PRIVATE);
        for (int i = 0; i < editTexts.size(); i++) {
            editTexts.get(i).setText(prefs.getString("v" + (i + 1), ""));
        }
    }
}
