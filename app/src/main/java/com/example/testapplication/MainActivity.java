package com.example.testapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.clevertap.android.sdk.CleverTapAPI;
import com.clevertap.android.sdk.variables.callbacks.FetchVariablesCallback;

import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private EditText editTextKey, editTextValue;
    private Button buttonSubmit;
    private CleverTapAPI cleverTapDefaultInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cleverTapDefaultInstance = CleverTapAPI.getDefaultInstance(this);

        editTextKey = findViewById(R.id.editTextKey);
        editTextValue = findViewById(R.id.editTextValue);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleButtonClick(
                        editTextKey.getText().toString().trim(),
                        editTextValue.getText().toString().trim()
                );
            }
        });
    }

    private void handleButtonClick(String key, String value) {
        if (key.isEmpty() || value.isEmpty()) {
            showToast("Please enter both key and value.");
            return;
        }

        // Push user property to CleverTap
        HashMap<String, Object> profileUpdate = new HashMap<>();
        profileUpdate.put(key, value);
        cleverTapDefaultInstance.pushProfile(profileUpdate);

        // Fetch variables from CleverTap
        cleverTapDefaultInstance.fetchVariables(new FetchVariablesCallback() {
            @Override
            public void onVariablesFetched(boolean isSuccess) {
                if (isSuccess) {
                    Object variable = cleverTapDefaultInstance.getVariableValue("page-testimonials-image");
                    String variableValue = variable != null ? variable.toString() : "Not available";

                    Log.d("Variable Value", "page-testimonials-image = " + variableValue);

                    showToast("Fetched: " + variableValue);
                } else {
                    Log.e("UserPropertyCreation", "Failed to fetch variables");
                    showToast("Failed to fetch variables.");
                }
            }
        });
    }

    private void showToast(String message) {
        runOnUiThread(() ->
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show()
        );
    }
}
