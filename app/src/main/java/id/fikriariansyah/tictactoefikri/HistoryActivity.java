package id.fikriariansyah.tictactoefikri;

import android.app.Activity;
import android.os.Bundle;
import android.database.Cursor;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class HistoryActivity extends Activity {

    private DBHelper dbHelper;
    private ListView listHistory;
    private ArrayList<String> historyList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DBHelper(this);

        listHistory = findViewById(R.id.listHistory);

        Button btnClearHistory =
                findViewById(R.id.btnClearHistory);

        Button btnBackHistory =
                findViewById(R.id.btnBackHistory);

        historyList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                historyList
        );

        listHistory.setAdapter(adapter);

        loadHistory();

        btnClearHistory.setOnClickListener(v -> {

            dbHelper.deleteAllHistory();

            loadHistory();

            Toast.makeText(
                    this,
                    "Riwayat berhasil dihapus",
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnBackHistory.setOnClickListener(v -> finish());
    }

    private void loadHistory() {

        historyList.clear();

        Cursor cursor = dbHelper.getAllHistory();

        try {

            if (cursor.moveToFirst()) {

                do {

                    String date = cursor.getString(
                            cursor.getColumnIndexOrThrow("game_date")
                    );

                    String mode = cursor.getString(
                            cursor.getColumnIndexOrThrow("game_mode")
                    );

                    String difficulty = cursor.getString(
                            cursor.getColumnIndexOrThrow("difficulty")
                    );

                    String result = cursor.getString(
                            cursor.getColumnIndexOrThrow("game_result")
                    );

                    String item =
                            "Tanggal: " + date +
                                    "\nMode: " + mode +
                                    "\nKesulitan: " + difficulty +
                                    "\nHasil: " + result;

                    historyList.add(item);

                } while (cursor.moveToNext());

            } else {

                historyList.add("Belum ada riwayat pertandingan.");
            }

        } finally {

            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }
}
