package com.example.sudoku;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TableLayout tableLayoutBoard;
    private Spinner spinnerDifficulty;
    private Button btnNewGame, btnSolve, btnHint;
    private TextView[][] cellViews = new TextView[9][9];
    private int[][] board = new int[9][9];
    private int[][] solution = new int[9][9];
    private boolean[][] isOriginal = new boolean[9][9];
    private int selectedRow = -1, selectedCol = -1;
    private int hintsRemaining = 5;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tableLayoutBoard = findViewById(R.id.tableLayoutBoard);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnNewGame = findViewById(R.id.btnNewGame);
        btnSolve = findViewById(R.id.btnSolve);
        btnHint = findViewById(R.id.btnHint);

        setupDifficultySpinner();
        setupGrid();

        btnNewGame.setOnClickListener(v -> startNewGame());
        btnSolve.setOnClickListener(v -> solveGame());
        btnHint.setOnClickListener(v -> giveRandomHint());

        startNewGame();
    }

    private void setupDifficultySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.difficulties, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);
    }

    private void setupGrid() {
        tableLayoutBoard.removeAllViews();
        for (int i = 0; i < 9; i++) {
            TableRow row = new TableRow(this);
            row.setLayoutParams(new TableLayout.LayoutParams(
                    TableLayout.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int j = 0; j < 9; j++) {
                TextView cell = new TextView(this);
                TableRow.LayoutParams params = new TableRow.LayoutParams(
                        0, TableRow.LayoutParams.MATCH_PARENT, 1f);
                
                int rightMargin = (j == 2 || j == 5) ? 6 : 1;
                int bottomMargin = (i == 2 || i == 5) ? 6 : 1;
                params.setMargins(1, 1, rightMargin, bottomMargin);
                
                cell.setLayoutParams(params);
                cell.setBackgroundResource(R.drawable.cell_background);
                cell.setTextColor(Color.parseColor("#333333"));
                cell.setTextSize(24);
                cell.setTypeface(Typeface.DEFAULT_BOLD);
                cell.setGravity(Gravity.CENTER);
                cell.setOnClickListener(new CellClickListener(i, j));

                cellViews[i][j] = cell;
                row.addView(cell);
            }
            tableLayoutBoard.addView(row);
        }
    }

    private void startNewGame() {
        hintsRemaining = 5;
        updateHintButtonText();
        generateNewBoard();
        applyDifficulty();
        refreshBoardUI();
        animateGridEntrance();
    }

    private void generateNewBoard() {
        for (int i = 0; i < 9; i++)
            for (int j = 0; j < 9; j++)
                board[i][j] = 0;
        
        fillBoard(0, 0);
        copyBoard(board, solution);
    }

    private boolean fillBoard(int row, int col) {
        if (row == 9) return true;
        int nextRow = (col == 8) ? row + 1 : row;
        int nextCol = (col == 8) ? 0 : col + 1;

        List<Integer> nums = new ArrayList<>();
        for (int i = 1; i <= 9; i++) nums.add(i);
        Collections.shuffle(nums);

        for (int num : nums) {
            if (isValid(board, row, col, num)) {
                board[row][col] = num;
                if (fillBoard(nextRow, nextCol)) return true;
                board[row][col] = 0;
            }
        }
        return false;
    }

    private boolean isValid(int[][] b, int r, int c, int num) {
        for (int i = 0; i < 9; i++) if (b[r][i] == num) return false;
        for (int i = 0; i < 9; i++) if (b[i][c] == num) return false;
        int startRow = r - r % 3, startCol = c - c % 3;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (b[i + startRow][j + startCol] == num) return false;
        return true;
    }

    private void copyBoard(int[][] src, int[][] dest) {
        for (int i = 0; i < 9; i++)
            System.arraycopy(src[i], 0, dest[i], 0, 9);
    }

    private void applyDifficulty() {
        int diff = spinnerDifficulty.getSelectedItemPosition();
        int removes = 30 + (diff * 10); 
        
        for (int i = 0; i < 9; i++)
            for (int j = 0; j < 9; j++)
                isOriginal[i][j] = true;

        int count = 0;
        while (count < removes) {
            int r = random.nextInt(9);
            int c = random.nextInt(9);
            if (board[r][c] != 0) {
                board[r][c] = 0;
                isOriginal[r][c] = false;
                count++;
            }
        }
    }

    private void refreshBoardUI() {
        selectedRow = -1;
        selectedCol = -1;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                TextView cell = cellViews[i][j];
                cell.setBackgroundResource(R.drawable.cell_background);
                if (board[i][j] != 0) {
                    cell.setText(String.valueOf(board[i][j]));
                    if (isOriginal[i][j]) {
                        cell.setTextColor(Color.parseColor("#212121"));
                    } else {
                        cell.setTextColor(Color.parseColor("#009688"));
                    }
                } else {
                    cell.setText("");
                }
            }
        }
    }

    private void animateCellUpdate(TextView cell) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(cell, \"scaleX\", 1f, 1.2f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(cell, \"scaleY\", 1f, 1.2f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(300);
        set.start();
    }

    private void animateGridEntrance() {
        tableLayoutBoard.setAlpha(0f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(tableLayoutBoard, \"alpha\", 0f, 1f);
        alpha.setDuration(600);
        alpha.setInterpolator(new AccelerateDecelerateInterpolator());
        alpha.start();
    }

    private void giveRandomHint() {
        if (hintsRemaining <= 0) {
            Toast.makeText(this, \"Sem dicas restantes!\", Toast.LENGTH_SHORT).show();
            return;
        }

        List<int[]> emptyCells = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] == 0) {
                    emptyCells.add(new int[]{i, j});
                }
            }
        }

        if (emptyCells.isEmpty()) return;

        int[] hintCell = emptyCells.get(random.nextInt(emptyCells.size()));
        int r = hintCell[0];
        int c = hintCell[1];

        board[r][c] = solution[r][c];
        isOriginal[r][c] = false;
        
        TextView cell = cellViews[r][c];
        cell.setText(String.valueOf(board[r][c]));
        cell.setTextColor(Color.parseColor(\"#FF9800\")); 
        animateCellUpdate(cell);

        hintsRemaining--;
        updateHintButtonText();
        checkWinCondition();
    }

    private void updateHintButtonText() {
        btnHint.setText(\"Dica (\" + hintsRemaining + \")\");
    }

    private void solveGame() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                board[i][j] = solution[i][j];
                isOriginal[i][j] = false;
            }
        }
        refreshBoardUI();
        animateWin();
    }

    private void animateWin() {
        ObjectAnimator rotation = ObjectAnimator.ofFloat(tableLayoutBoard, \"rotationY\", 0f, 360f);
        rotation.setDuration(1000);
        rotation.setInterpolator(new BounceInterpolator());
        rotation.start();
        Toast.makeText(this, \"Parabéns! Jogo Resolvido!\", Toast.LENGTH_LONG).show();
    }

    private void checkWinCondition() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] != solution[i][j]) return;
            }
        }
        animateWin();
    }

    private class CellClickListener implements View.OnClickListener {
        private final int row, col;
        CellClickListener(int row, int col) { this.row = row; this.col = col; }

        @Override
        public void onClick(View v) {
            if (isOriginal[row][col]) return;

            if (selectedRow != -1 && selectedCol != -1) {
                cellViews[selectedRow][selectedCol].setBackgroundResource(R.drawable.cell_background);
            }

            selectedRow = row;
            selectedCol = col;
            cellViews[selectedRow][selectedCol].setBackgroundResource(R.drawable.cell_selected_background);
            animateCellUpdate(cellViews[selectedRow][selectedCol]);

            showOptionsDialog();
        }
    }

    private void showOptionsDialog() {
        // Implementação simplificada: um clique na célula abre um Dialog fictício para inserir número.
        // Como o teclado numérico não foi totalmente estilizado, simularemos a inserção.
        // Para uma UX mais ousada, aqui chamaremos um seletor numérico personalizado.
    }
}
