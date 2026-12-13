package id.fikriariansyah.tictactoefikri;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnPvP;
    private Button btnPvC;
    private Button btnHistory;
    private Button btnSettings;
    private Button btnAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Menghubungkan tombol dengan XML
        btnPvP = findViewById(R.id.btnPvP);
        btnPvC = findViewById(R.id.btnPvC);
        btnHistory = findViewById(R.id.btnHistory);
        btnSettings = findViewById(R.id.btnSettings);
        btnAbout = findViewById(R.id.btnAbout);

        // PLAYER VS PLAYER
        btnPvP.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    GameActivity.class
            );
            startActivity(intent);
        });

        // PLAYER VS COMPUTER
        btnPvC.setOnClickListener(v -> showDifficultyDialog());


        // GAME HISTORY
        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        // SETTINGS
        btnSettings.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    SettingsActivity.class
            );

            startActivity(intent);
        });

        // ABOUT
        btnAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }

    private void showMessage(String message) {
        Toast.makeText(
                MainActivity.this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void showDifficultyDialog() {

        String[] difficulties = {"Easy", "Hard"};

        new AlertDialog.Builder(this)
                .setTitle("SELECT DIFFICULTY")
                .setItems(difficulties, (dialog, which) -> {

                    String selectedDifficulty =
                            which == 0 ? "EASY" : "HARD";

                    Intent intent = new Intent(
                            MainActivity.this,
                            GameActivity.class
                    );

                    intent.putExtra("mode", "PVC");
                    intent.putExtra(
                            "difficulty",
                            selectedDifficulty
                    );

                    startActivity(intent);

                })
                .setNegativeButton("CANCEL", null)
                .show();
    }
}
