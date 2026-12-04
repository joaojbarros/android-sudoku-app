package com.example.sudoku;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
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
    private Button btnSolve;
    private Button btnHint;
    private Button btnNewGame;
    private GridLayout numberPad;

    private int[][] board = new int[9][9];
    private int[][] solvedBoard = new int[9][9];
    private boolean[][] isGiven = new boolean[9][9];
    private TextView[][] cellViews = new TextView[9][9];
    private TextView selectedCell = null;
    private int selectedRow = -1;
    private int selectedCol = -1;

    private int hintCount = 5;
    private final String[] hints = {
            "Observe linhas, colunas e blocos 3x3.",
            "Elimine números já presentes na mesma linha.",
            "Um número só pode aparecer uma vez por bloco.",
            "Use o método da exclusão para encontrar a única opção.",
            "Verifique as células com menos possibilidades.",
            "Atenção aos números mais frequentes no tabuleiro!"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tableLayoutBoard = findViewById(R.id.tableLayoutBoard);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnSolve = findViewById(R.id.btnSolve);
        btnHint = findViewById(R.id.btnHint);
        btnNewGame = findViewById(R.id.btnNewGame);
        numberPad = findViewById(R.id.numberPad);

        setupDifficultySpinner();
        setupBoard();
        setupNumberButtons();

        btnNewGame.setOnClickListener(v -> startNewGame());
        btnSolve.setOnClickListener(v -> solveGame());
        btnHint.setOnClickListener(v -> giveHint());

        startNewGame();
    }

    private void setupDifficultySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.difficulties, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);
    }

    private void setupBoard() {
        tableLayoutBoard.removeAllViews();
        tableLayoutBoard.setPadding(8, 8, 8, 8);
        tableLayoutBoard.setBackgroundColor(Color.parseColor("#1E2A38")); // Dark board background

        for (int i = 0; i < 9; i++) {
            TableRow row = new TableRow(this);
            row.setLayoutParams(new TableLayout.LayoutParams(
                    TableLayout.LayoutParams.MATCH_PARENT, 0, 1f));

            for (int j = 0; j < 9; j++) {
                TextView cell = new TextView(this);
                
                TableRow.LayoutParams params = new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.MATCH_PARENT,
                        1f
                );
                
                int rightMargin = (j == 2 || j == 5) ? 8 : 2;
                params.setMargins(2, 2, rightMargin, 2);
                
                cell.setLayoutParams(params);
                cell.setGravity(Gravity.CENTER);
                cell.setTextSize(26);
                cell.setTypeface(Typeface.DEFAULT_BOLD);
                cell.setClickable(true);

                updateCellBackground(cell, false, false, i, j);

                final int r = i;
                final int c = j;
                cell.setOnClickListener(v -> selectCell(cell, r, c));

                cellViews[i][j] = cell;
                row.addView(cell);
            }
            
            TableLayout.LayoutParams rowParams = new TableLayout.LayoutParams(
                    TableLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            if (i == 2 || i == 5) {
                rowParams.setMargins(0, 0, 0, 8);
            } else {
                rowParams.setMargins(0, 0, 0, 2);
            }
            row.setLayoutParams(rowParams);

            tableLayoutBoard.addView(row);
        }
    }

    private void updateCellBackground(TextView cell, boolean isSelected, boolean isFixed, int row, int col) {
        GradientDrawable border = new GradientDrawable();
        border.setShape(GradientDrawable.RECTANGLE);
        border.setStroke(2, Color.parseColor("#2C3E50"));

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        
        if (isSelected) {
            bg.setColor(Color.parseColor("#3498DB")); // Bright blue for selected
            cell.setTextColor(Color.WHITE);
        } else if (isFixed) {
            bg.setColor(Color.parseColor("#2C3E50")); // Dark grey for fixed numbers
            cell.setTextColor(Color.parseColor("#BDC3C7"));
        } else {
            bg.setColor(Color.parseColor("#34495E")); // Medium grey for empty/user cells
            cell.setTextColor(Color.parseColor("#1ABC9C")); // Teal for user input
        }

        Drawable[] layers = {bg, border};
        LayerDrawable layerDrawable = new LayerDrawable(layers);
        
        layerDrawable.setLayerInset(1, 4, 4, 4, 4); 

        cell.setBackground(layerDrawable);
    }

    private void setupNumberButtons() {
        numberPad.removeAllViews();
        numberPad.setColumnCount(5); 

        int[] buttonColors = {
                Color.parseColor("#E74C3C"), Color.parseColor("#E67E22"),
                Color.parseColor("#F1C40F"), Color.parseColor("#2ECC71"),
                Color.parseColor("#1ABC9C"), Color.parseColor("#3498DB"),
                Color.parseColor("#9B59B6"), Color.parseColor("#34495E"),
                Color.parseColor("#7F8C8D")
        };

        for (int i = 1; i <= 9; i++) {
            Button btn = new Button(this);
            btn.setText(String.valueOf(i));
            
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.MATCH_PARENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(4, 4, 4, 4);
            btn.setLayoutParams(params);
            
            btn.setBackgroundColor(buttonColors[i-1]);
            btn.setTextColor(Color.WHITE);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setTextSize(24);
            final int number = i;
            btn.setOnClickListener(v -> setNumber(number));
            numberPad.addView(btn);
        }

        Button btnErase = new Button(this);
        btnErase.setText("C");
        GridLayout.LayoutParams eraseParams = new GridLayout.LayoutParams();
        eraseParams.width = 0;
        eraseParams.height = GridLayout.LayoutParams.MATCH_PARENT;
        eraseParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        eraseParams.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        eraseParams.setMargins(4, 4, 4, 4);
        btnErase.setLayoutParams(eraseParams);
        btnErase.setBackgroundColor(Color.parseColor("#95A5A6"));
        btnErase.setTextColor(Color.WHITE);
        btnErase.setTypeface(Typeface.DEFAULT_BOLD);
        btnErase.setTextSize(24);
        btnErase.setOnClickListener(v -> setNumber(0));
        numberPad.addView(btnErase);
    }

    private void selectCell(TextView cell, int row, int col) {
        if (selectedCell != null) {
            updateCellBackground(selectedCell, false, isGiven[selectedRow][selectedCol], selectedRow, selectedCol);
        }

        selectedCell = cell;
        selectedRow = row;
        selectedCol = col;

        updateCellBackground(selectedCell, true, isGiven[row][col], row, col);
    }

    private void setNumber(int number) {
        if (selectedRow != -1 && selectedCol != -1 && !isGiven[selectedRow][selectedCol]) {
            board[selectedRow][selectedCol] = number;
            selectedCell.setText(number == 0 ? "" : String.valueOf(number));
            animateNumberInput(selectedCell);
            
            if (number != 0 && !isValid(board, selectedRow, selectedCol, number)) {
                selectedCell.setTextColor(Color.RED);
            } else if (number != 0) {
                selectedCell.setTextColor(Color.parseColor("#1ABC9C"));
            }
        }
    }

    private void animateNumberInput(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1.0f, 1.3f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1.0f, 1.3f, 1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleX, scaleY);
        animatorSet.setDuration(250);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.start();
    }

    private void animateWin() {
        AnimatorSet winSet = new AnimatorSet();
        List<ObjectAnimator> animators = new ArrayList<>();
        
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                TextView cell = cellViews[i][j];
                ObjectAnimator bounceY = ObjectAnimator.ofFloat(cell, "translationY", 0f, -30f, 0f);
                bounceY.setDuration(1000);
                bounceY.setInterpolator(new BounceInterpolator());
                bounceY.setStartDelay((i + j) * 30);
                animators.add(bounceY);
                
                ObjectAnimator rotate = ObjectAnimator.ofFloat(cell, "rotation", 0f, 360f, 0f);
                rotate.setDuration(1000);
                rotate.setStartDelay((i + j) * 30);
                animators.add(rotate);
            }
        }
        winSet.playTogether(animators.toArray(new ObjectAnimator[0]));
        winSet.start();
    }

    private void startNewGame() {
        int diff = spinnerDifficulty.getSelectedItemPosition();
        generateNewGame(diff);
        updateBoardUI();
    }

    private void generateNewGame(int difficulty) {
        Random random = new Random();
        board = new int[9][9];
        solvedBoard = new int[9][9];
        isGiven = new boolean[9][9];

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                board[i][j] = 0;
            }
        }
        fillBoard(board);

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                solvedBoard[i][j] = board[i][j];
            }
        }

        int removeCount = 30 + (difficulty * 15); 
        while (removeCount > 0) {
            int r = random.nextInt(9);
            int c = random.nextInt(9);
            if (board[r][c] != 0) {
                board[r][c] = 0;
                isGiven[r][c] = false;
                removeCount--;
            }
        }

        for(int i=0; i<9; i++) {
            for(int j=0; j<9; j++) {
                if(board[i][j] != 0) {
                    isGiven[i][j] = true;
                } else {
                    isGiven[i][j] = false;
                }
            }
        }
    }

    private void updateBoardUI() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = board[i][j];
                cellViews[i][j].setText(val == 0 ? "" : String.valueOf(val));
                updateCellBackground(cellViews[i][j], false, isGiven[i][j], i, j);
            }
        }
    }

    private boolean fillBoard(int[][] board) {
        Random random = new Random();
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (board[row][col] == 0) {
                    List<Integer> nums = new ArrayList<>();
                    for (int n = 1; n <= 9; n++) nums.add(n);
                    Collections.shuffle(nums);

                    for (int num : nums) {
                        if (isValid(board, row, col, num)) {
                            board[row][col] = num;
                            if (fillBoard(board)) return true;
                            board[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isValid(int[][] board, int row, int col, int num) {
        for (int i = 0; i < 9; i++) {
            if (board[row][i] == num && i != col) return false;
            if (board[i][col] == num && i != row) return false;
        }
        int startRow = row - row % 3;
        int startCol = col - col % 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i + startRow][j + startCol] == num && (i + startRow != row || j + startCol != col))
                    return false;
            }
        }
        return true;
    }

    private void solveGame() {
        if (solvedBoard != null) {
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    board[i][j] = solvedBoard[i][j];
                }
            }
            updateBoardUI();
            animateWin();
        }
    }

    private void giveHint() {
        if (hintCount > 0) {
            Random random = new Random();
            hintCount--;
            String randomHint = hints[random.nextInt(hints.length)];
            Toast.makeText(this, "Dica: " + randomHint, Toast.LENGTH_LONG).show();
            btnHint.setText("Dica (" + hintCount + ")");
        } else {
            Toast.makeText(this, "Sem mais dicas disponíveis!", Toast.LENGTH_SHORT).show();
        }
    }
}
