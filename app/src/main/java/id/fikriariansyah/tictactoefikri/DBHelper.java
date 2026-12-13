package id.fikriariansyah.tictactoefikri;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tic_tac_toe.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_HISTORY = "game_history";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_HISTORY + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_date TEXT, " +
                "game_mode TEXT, " +
                "difficulty TEXT, " +
                "game_result TEXT)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        onCreate(db);
    }

    public boolean insertHistory(
            String date,
            String mode,
            String difficulty,
            String result
    ) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("game_date", date);
        values.put("game_mode", mode);
        values.put("difficulty", difficulty);
        values.put("game_result", result);

        long inserted = db.insert(
                TABLE_HISTORY,
                null,
                values
        );

        return inserted != -1;
    }

    public Cursor getAllHistory() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_HISTORY +
                        " ORDER BY id DESC",
                null
        );
    }

    public void deleteAllHistory() {

        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_HISTORY, null, null);
    }
}
