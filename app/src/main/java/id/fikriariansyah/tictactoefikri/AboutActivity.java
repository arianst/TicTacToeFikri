package id.fikriariansyah.tictactoefikri;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;

public class AboutActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Button btnBack = findViewById(R.id.btnBackAbout);

        btnBack.setOnClickListener(v -> finish());
    }
}
