package id.fikriariansyah.tictactoefikri;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.Switch;

public class SettingsActivity extends Activity {

    private Switch switchSound;
    private Switch switchVibration;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferences = getSharedPreferences(
                "GameSettings",
                MODE_PRIVATE
        );

        switchSound = findViewById(R.id.switchSound);
        switchVibration = findViewById(R.id.switchVibration);

        Button btnSave = findViewById(R.id.btnSaveSettings);
        Button btnBack = findViewById(R.id.btnBackSettings);

        switchSound.setChecked(
                preferences.getBoolean("sound", true)
        );

        switchVibration.setChecked(
                preferences.getBoolean("vibration", true)
        );

        btnSave.setOnClickListener(v -> {

            preferences.edit()
                    .putBoolean("sound", switchSound.isChecked())
                    .putBoolean("vibration", switchVibration.isChecked())
                    .apply();

            setResult(RESULT_OK);
            finish();
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
