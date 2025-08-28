package com.xo68.xyz;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    TextView tvTurn, tvScoreX, tvScoreO;
    Button[][] buttons = new Button[3][3];
    int roundCount = 0;
    boolean playerXTurn = true;
    int scoreX = 0, scoreO = 0;
    String mode;
    boolean isHumanTurn = true;
    Handler handler = new Handler();
    Random random = new Random();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvTurn = findViewById(R.id.tvTurn);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvMode = findViewById(R.id.tvMode);

        mode = getIntent().getStringExtra("mode");

        if (mode.equals("BOT")) {
            tvTitle.setText("Bot vs Human");
            tvMode.setText("Mode: Normal"); // or difficulty
        } else if (mode.equals("TWO_PLAYER")) {
            tvTitle.setText("Two Player Game");
            tvMode.setText(""); // hide mode text
        }

        GridLayout board = findViewById(R.id.gameBoard);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                String buttonID = "btn" + (i * 3 + j + 1);
                int resID = getResources().getIdentifier(buttonID, "id", getPackageName());
                buttons[i][j] = findViewById(resID);
                buttons[i][j].setOnClickListener(this::onButtonClick);
            }
        }

        Button reset = findViewById(R.id.btnReset);
        reset.setOnClickListener(v -> confirmReset());

        tvTurn.setText("Player X's Turn");
    }


    private void onButtonClick(View v) {
        if (!isHumanTurn) return;

        Button clicked = (Button) v;
        if (!clicked.getText().toString().equals("")) return;

        clicked.setText(playerXTurn ? "X" : "O");
        roundCount++;

        if (checkWin()) {
            showWinDialog(playerXTurn ? "Player X" : (mode.equals("BOT") ? "Bot" : "Player O"));
            return;
        }

        if (roundCount == 9) {
            showDraw();
            return;
        }

        playerXTurn = !playerXTurn;
        tvTurn.setText(playerXTurn ? "Player X's Turn" : (mode.equals("BOT") ? "Bot's Turn" : "Player O's Turn"));

        if (mode.equals("BOT") && !playerXTurn) {
            isHumanTurn = false;
            tvTurn.setText("Bot is thinking...");
            handler.postDelayed(this::botMove, 1000); // 2 seconds delay
        }
    }

    private void botMove() {
        // Try to win or block
        if (!tryBotMove("O")) if (!tryBotMove("X")) randomBotMove();

        roundCount++;
        playerXTurn = true;
        isHumanTurn = true;

        if (checkWin()) {
            showWinDialog("Bot");
            return;
        }

        if (roundCount == 9) {
            showDraw();
            return;
        }

        tvTurn.setText("Player X's Turn");
    }

    private boolean tryBotMove(String symbol) {
        // Check rows and columns for possible winning/blocking moves
        for (int i = 0; i < 3; i++) {
            // Rows
            if (countSymbol(buttons[i][0], buttons[i][1], buttons[i][2], symbol)) return true;
            // Columns
            if (countSymbol(buttons[0][i], buttons[1][i], buttons[2][i], symbol)) return true;
        }
        // Diagonals
        if (countSymbol(buttons[0][0], buttons[1][1], buttons[2][2], symbol)) return true;
        if (countSymbol(buttons[0][2], buttons[1][1], buttons[2][0], symbol)) return true;

        return false;
    }

    private boolean countSymbol(Button b1, Button b2, Button b3, String symbol) {
        String t1 = b1.getText().toString();
        String t2 = b2.getText().toString();
        String t3 = b3.getText().toString();

        if (t1.equals(symbol) && t2.equals(symbol) && t3.equals("")) {
            b3.setText("O"); return true;
        }
        if (t1.equals(symbol) && t3.equals(symbol) && t2.equals("")) {
            b2.setText("O"); return true;
        }
        if (t2.equals(symbol) && t3.equals(symbol) && t1.equals("")) {
            b1.setText("O"); return true;
        }
        return false;
    }

    private void randomBotMove() {
        List<Button> empty = new ArrayList<>();
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (buttons[i][j].getText().toString().equals("")) empty.add(buttons[i][j]);
        if (!empty.isEmpty()) empty.get(random.nextInt(empty.size())).setText("O");
    }

    private boolean checkWin() {
        String[][] field = new String[3][3];
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                field[i][j] = buttons[i][j].getText().toString();

        for (int i = 0; i < 3; i++)
            if (!field[i][0].equals("") && field[i][0].equals(field[i][1]) && field[i][0].equals(field[i][2]))
                return true;
        for (int i = 0; i < 3; i++)
            if (!field[0][i].equals("") && field[0][i].equals(field[1][i]) && field[0][i].equals(field[2][i]))
                return true;
        if (!field[0][0].equals("") && field[0][0].equals(field[1][1]) && field[0][0].equals(field[2][2]))
            return true;
        if (!field[0][2].equals("") && field[0][2].equals(field[1][1]) && field[0][2].equals(field[2][0]))
            return true;
        return false;
    }

    private void showWinDialog(String winner) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Game Over")
                .setMessage(winner + " wins!")
                .setPositiveButton("OK", (dialog, which) -> resetBoard())
                .setCancelable(false)
                .show();

        if (winner.equals("Player X")) scoreX++;
        else scoreO++;

        tvScoreX.setText("X: " + scoreX);
        tvScoreO.setText("O: " + scoreO);
    }

    private void showDraw() {
        Toast.makeText(this, "Draw!", Toast.LENGTH_SHORT).show();
        resetBoard();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Game")
                .setMessage("Are you sure you want to reset the game?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    resetBoard();
                    Toast.makeText(this, "Game reset!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void resetBoard() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                buttons[i][j].setText("");

        roundCount = 0;
        playerXTurn = true;
        isHumanTurn = true;
        tvTurn.setText("Player X's Turn");
    }
}
