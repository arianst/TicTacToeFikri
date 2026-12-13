package id.fikriariansyah.tictactoefikri;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.content.Context;

import java.util.ArrayList;
import java.util.Random;

public class GameActivity extends Activity {

    private SharedPreferences gamePreferences;
    private ToneGenerator toneGenerator;
    private Vibrator vibrator;

    private DBHelper dbHelper;

    private Button[] cells = new Button[9];

    private TextView tvStatus;
    private TextView tvScoreX;
    private TextView tvScoreO;
    private TextView tvScoreDraw;

    private char[] board = new char[9];

    private char currentPlayer = 'X';

    private int scoreX = 0;
    private int scoreO = 0;
    private int scoreDraw = 0;

    private boolean gameOver = false;
    private boolean isComputerMode = false;

    private String difficulty = "EASY";

    private final Random random = new Random();

    private final int[][] winningCombinations = {
            {0, 1, 2},
            {3, 4, 5},
            {6, 7, 8},
            {0, 3, 6},
            {1, 4, 7},
            {2, 5, 8},
            {0, 4, 8},
            {2, 4, 6}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        gamePreferences = getSharedPreferences(
                "GameSettings",
                MODE_PRIVATE
        );

        toneGenerator = new ToneGenerator(
                AudioManager.STREAM_MUSIC,
                70
        );

        vibrator = (Vibrator) getSystemService(
                Context.VIBRATOR_SERVICE
        );
        dbHelper = new DBHelper(this);
        isComputerMode = "PVC".equals(
                getIntent().getStringExtra("mode")
        );

        String selectedDifficulty =
                getIntent().getStringExtra("difficulty");

        if (selectedDifficulty != null) {
            difficulty = selectedDifficulty;
        }

        tvStatus = findViewById(R.id.tvStatus);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvScoreDraw = findViewById(R.id.tvScoreDraw);

        int[] cellIds = {
                R.id.cell0, R.id.cell1, R.id.cell2,
                R.id.cell3, R.id.cell4, R.id.cell5,
                R.id.cell6, R.id.cell7, R.id.cell8
        };

        for (int i = 0; i < 9; i++) {

            final int position = i;

            cells[i] = findViewById(cellIds[i]);

            cells[i].setOnClickListener(v ->
                    makeMove(position)
            );
        }

        Button btnResetRound =
                findViewById(R.id.btnResetRound);

        Button btnResetScore =
                findViewById(R.id.btnResetScore);

        Button btnBack =
                findViewById(R.id.btnBack);

        btnResetRound.setOnClickListener(v -> resetRound());

        btnResetScore.setOnClickListener(v -> resetAll());

        btnBack.setOnClickListener(v -> finish());

        resetRound();
        updateScore();
    }

    private void makeMove(int position) {

        if (gameOver || board[position] != '\0') {
            return;
        }

        if (isComputerMode && currentPlayer == 'O') {
            return;
        }

        placeMark(position, currentPlayer);

        if (finishIfEnded()) {

            return;
        }

        if (isComputerMode) {

            currentPlayer = 'O';

            tvStatus.setText("COMPUTER'S TURN");

            computerMove();

        } else {

            currentPlayer =
                    currentPlayer == 'X' ? 'O' : 'X';

            tvStatus.setText(
                    "PLAYER " + currentPlayer + "'S TURN"
            );
        }
    }


    private void placeMark(int position, char player) {

        board[position] = player;

        cells[position].setText(
                String.valueOf(player)
        );

        if (player == 'X') {

            cells[position].setTextColor(
                    getColor(R.color.color_x)
            );

        } else {

            cells[position].setTextColor(
                    getColor(R.color.color_o)
            );
        }
        playFeedback();
    }

    private void computerMove() {

        if (gameOver) {
            return;
        }

        int position;

        if ("HARD".equals(difficulty)) {

            position = findBestMove();

        } else {

            position = findRandomMove();
        }

        if (position == -1) {
            return;
        }

        placeMark(position, 'O');

        if (finishIfEnded()) {
            return;
        }

        currentPlayer = 'X';

        tvStatus.setText("PLAYER X'S TURN");
    }

    private int findRandomMove() {

        ArrayList<Integer> emptyCells = new ArrayList<>();

        for (int i = 0; i < 9; i++) {

            if (board[i] == '\0') {
                emptyCells.add(i);
            }
        }

        if (emptyCells.isEmpty()) {
            return -1;
        }

        return emptyCells.get(
                random.nextInt(emptyCells.size())
        );
    }

    private int findBestMove() {

        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;

        for (int i = 0; i < 9; i++) {

            if (board[i] == '\0') {

                board[i] = 'O';

                int score = minimax(
                        0,
                        false
                );

                board[i] = '\0';

                if (score > bestScore) {

                    bestScore = score;
                    bestMove = i;
                }
            }
        }

        return bestMove;
    }

    private int minimax(int depth, boolean isMaximizing) {

        char result = getResult();

        if (result == 'O') {
            return 10 - depth;
        }

        if (result == 'X') {
            return depth - 10;
        }

        if (result == 'D') {
            return 0;
        }

        if (isMaximizing) {

            int bestScore = Integer.MIN_VALUE;

            for (int i = 0; i < 9; i++) {

                if (board[i] == '\0') {

                    board[i] = 'O';

                    int score = minimax(
                            depth + 1,
                            false
                    );

                    board[i] = '\0';

                    bestScore = Math.max(
                            bestScore,
                            score
                    );
                }
            }

            return bestScore;

        } else {

            int bestScore = Integer.MAX_VALUE;

            for (int i = 0; i < 9; i++) {

                if (board[i] == '\0') {

                    board[i] = 'X';

                    int score = minimax(
                            depth + 1,
                            true
                    );

                    board[i] = '\0';

                    bestScore = Math.min(
                            bestScore,
                            score
                    );
                }
            }

            return bestScore;
        }
    }

    private char getResult() {

        for (int[] combination : winningCombinations) {

            int a = combination[0];
            int b = combination[1];
            int c = combination[2];

            if (board[a] != '\0'
                    && board[a] == board[b]
                    && board[b] == board[c]) {

                return board[a];
            }
        }

        for (char cell : board) {

            if (cell == '\0') {
                return '\0';
            }
        }

        return 'D';
    }


    private boolean finishIfEnded() {

        char result = getResult();

        if (result == 'X' || result == 'O') {

            gameOver = true;

            String resultText;

            if (result == 'X') {

                scoreX++;
                resultText = "PLAYER X WINS!";

            } else {

                scoreO++;

                if (isComputerMode) {

                    resultText = "COMPUTER WINS!";

                } else {

                    resultText = "PLAYER O WINS!";
                }
            }

            tvStatus.setText(resultText);

            saveGameHistory(resultText);

            updateScore();
            disableBoard();

            return true;
        }

        if (result == 'D') {

            gameOver = true;
            scoreDraw++;

            tvStatus.setText("IT'S A DRAW!");

            saveGameHistory("DRAW");

            updateScore();
            disableBoard();

            return true;
        }

        return false;
    }

    private void saveGameHistory(String result) {

        String date = new SimpleDateFormat(
                "dd-MM-yyyy HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        String mode = isComputerMode ? "PvC" : "PvP";

        String selectedDifficulty =
                isComputerMode ? difficulty : "-";

        boolean saved = dbHelper.insertHistory(
                date,
                mode,
                selectedDifficulty,
                result
        );

        if (!saved) {
            tvStatus.setText("Gagal menyimpan riwayat");
        }
    }


    private void disableBoard() {

        for (Button cell : cells) {
            cell.setEnabled(false);
        }
    }

    private void resetRound() {

        for (int i = 0; i < 9; i++) {

            board[i] = '\0';

            cells[i].setText("");
            cells[i].setEnabled(true);
        }

        currentPlayer = 'X';
        gameOver = false;

        tvStatus.setText("PLAYER X'S TURN");
    }

    private void resetAll() {

        scoreX = 0;
        scoreO = 0;
        scoreDraw = 0;

        updateScore();
        resetRound();
    }

    private void updateScore() {

        tvScoreX.setText("X: " + scoreX);
        tvScoreO.setText("O: " + scoreO);
        tvScoreDraw.setText("DRAW: " + scoreDraw);
    }


    private void playFeedback() {

        boolean soundEnabled =
                gamePreferences.getBoolean("sound", true);

        boolean vibrationEnabled =
                gamePreferences.getBoolean("vibration", true);

        if (soundEnabled && toneGenerator != null) {

            toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP,
                    100
            );
        }

        if (vibrationEnabled
                && vibrator != null
                && vibrator.hasVibrator()) {

            vibrator.vibrate(
                    VibrationEffect.createOneShot(
                            70,
                            VibrationEffect.DEFAULT_AMPLITUDE
                    )
            );
        }
    }

    @Override
    protected void onDestroy() {

        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }

        super.onDestroy();
    }
}
