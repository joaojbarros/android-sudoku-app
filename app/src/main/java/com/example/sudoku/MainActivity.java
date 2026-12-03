package com.example.sudoku;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TableLayout tableLayoutBoard;
    private Spinner spinnerDifficulty;
    private Button btnNewGame;
    private GridLayout gridLayoutNumbers;
    private Button[] numberButtons = new Button[9];
    private Button btnDelete;

    private TextView[][] cellViews = new TextView[9][9];
    private int[][] board = new int[9][9];
    private int[][] initialBoard = new int[9][9];
    private int selectedRow = -1;
    private int selectedCol = -1;

    private int selectedNumber = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tableLayoutBoard = findViewById(R.id.tableLayoutBoard);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnNewGame = findViewById(R.id.btnNewGame);
        gridLayoutNumbers = findViewById(R.id.gridLayoutNumbers);
        btnDelete = findViewById(R.id.btnDelete);

        setupDifficultySpinner();
        setupBoard();
        setupNumberButtons();

        btnNewGame.setOnClickListener(v -> startNewGame());
        btnDelete.setOnClickListener(v -> deleteSelectedCell());
    }

    private void setupDifficultySpinner() {
        String[] difficulties = {"Fácil", "Médio", "Difícil"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);
    private void setupBoard() {
        tableLayoutBoard.removeAllViews();
        tableLayoutBoard.setWeightSum(9f);

        for (int i = 0; i < 9; i++) {
            TableRow tableRow = new TableRow(this);
            tableRow.setLayoutParams(new TableLayout.LayoutParams(
                    TableLayout.LayoutParams.MATCH_PARENT,
                    TableLayout.LayoutParams.MATCH_PARENT,
                    1f
            ));
            tableRow.setGravity(Gravity.CENTER);

            for (int j = 0; j < 9; j++) {
                TextView cell = new TextView(this);
                cell.setLayoutParams(new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.MATCH_PARENT,
                        1f
                ));
                cell.setGravity(Gravity.CENTER);
                cell.setTextSize(20);
                cell.setTextColor(Color.BLACK);
                cell.setBackgroundResource(R.drawable.cell_background);
                cell.setPadding(0, 0, 0, 0);

                final int row = i;
                final int col = j;
                cell.setOnClickListener(v -> selectCell(row, col));

                cellViews[i][j] = cell;
                tableRow.addView(cell);
            }
            tableLayoutBoard.addView(tableRow);
        }
    }

    private void setupNumberButtons() {
        for (int i = 1; i <= 9; i++) {
            int resId = getResources().getIdentifier("btn" + i, "id", getPackageName());
            Button btn = findViewById(resId);
            final int number = i;
            btn.setOnClickListener(v -> {
                selectedNumber = number;
                updateSelectedCell();
            });
            numberButtons[i - 1] = btn;
        }
    }

    private void selectCell(int row, int col) {
        if (initialBoard[row][col] != 0) {
            return;
        }

        if (selectedRow != -1 && selectedCol != -1) {
            cellViews[selectedRow][selectedCol].setBackgroundResource(R.drawable.cell_background);
        }

        selectedRow = row;
        selectedCol = col;
        cellViews[selectedRow][selectedCol].setBackgroundResource(R.drawable.cell_selected_background);
    }

    private void updateSelectedCell() {
        if (selectedRow != -1 && selectedCol != -1 && selectedNumber != -1) {
            board[selectedRow][selectedCol] = selectedNumber;
            cellViews[selectedRow][selectedCol].setText(String.valueOf(selectedNumber));
            cellViews[selectedRow][selectedCol].setTextColor(Color.BLUE);

            if (isValidSudoku()) {
                 Toast.makeText(this, "Correto", Toast.LENGTH_SHORT).show();
            } else {
                 cellViews[selectedRow][selectedCol].setTextColor(Color.RED);
                 Toast.makeText(this, "Incorreto", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteSelectedCell() {
         if (selectedRow != -1 && selectedCol != -1) {
            board[selectedRow][selectedCol] = 0;
            cellViews[selectedRow][selectedCol].setText("");
         }
    }

    private void startNewGame() {
        int difficulty = spinnerDifficulty.getSelectedItemPosition();
        generateSudokuPuzzle(difficulty);
        updateBoardView();
    }

    private void generateSudokuPuzzle(int difficulty) {
        int[][] mockBoard = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                 board[i][j] = mockBoard[i][j];
                 initialBoard[i][j] = mockBoard[i][j];
            }
        }
    }

    private void updateBoardView() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] != 0) {
                    cellViews[i][j].setText(String.valueOf(board[i][j]));
                    if (initialBoard[i][j] != 0) {
                        cellViews[i][j].setTextColor(Color.BLACK);
                    } else {
                        cellViews[i][j].setTextColor(Color.BLUE);
                    }
                } else {
                    cellViews[i][j].setText("");
                }
                cellViews[i][j].setBackgroundResource(R.drawable.cell_background);
            }
        }
        selectedRow = -1;
        selectedCol = -1;
        selectedNumber = -1;
    }

    private boolean isValidSudoku() {
        return true;
    }
    }
    private void setupBoard() {
        tableLayoutBoard.removeAllViews();
        tableLayoutBoard.setWeightSum(9f);

        for (int i = 0; i < 9; i++) {
            TableRow tableRow = new TableRow(this);
            tableRow.setLayoutParams(new TableLayout.LayoutParams(
                    TableLayout.LayoutParams.MATCH_PARENT,
                    TableLayout.LayoutParams.MATCH_PARENT,
                    1f
            ));
            tableRow.setGravity(Gravity.CENTER);

            for (int j = 0; j < 9; j++) {
                TextView cell = new TextView(this);
                cell.setLayoutParams(new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.MATCH_PARENT,
                        1f
                ));
                cell.setGravity(Gravity.CENTER);
                cell.setTextSize(20);
                cell.setTextColor(Color.BLACK);
                cell.setBackgroundResource(R.drawable.cell_background);
                cell.setPadding(0, 0, 0, 0);

                final int row = i;
                final int col = j;
                cell.setOnClickListener(v -> selectCell(row, col));

                cellViews[i][j] = cell;
                tableRow.addView(cell);
            }
            tableLayoutBoard.addView(tableRow);
        }
    }

    private void setupNumberButtons() {
        for (int i = 1; i <= 9; i++) {
            int resId = getResources().getIdentifier("btn" + i, "id", getPackageName());
            Button btn = findViewById(resId);
            final int number = i;
            btn.setOnClickListener(v -> {
                selectedNumber = number;
                updateSelectedCell();
            });
            numberButtons[i - 1] = btn;
    }
}
        }
    }

    private void selectCell(int row, int col) {
        if (initialBoard[row][col] != 0) {
            return;
        }

        if (selectedRow != -1 && selectedCol != -1) {
            cellViews[selectedRow][selectedCol].setBackgroundResource(R.drawable.cell_background);
        }

        selectedRow = row;
        selectedCol = col;
        cellViews[selectedRow][selectedCol].setBackgroundResource(R.drawable.cell_selected_background);
    }

    private void updateSelectedCell() {
        if (selectedRow != -1 && selectedCol != -1 && selectedNumber != -1) {
            board[selectedRow][selectedCol] = selectedNumber;
            cellViews[selectedRow][selectedCol].setText(String.valueOf(selectedNumber));
            cellViews[selectedRow][selectedCol].setTextColor(Color.BLUE);

            if (isValidSudoku()) {
                 Toast.makeText(this, "Correto", Toast.LENGTH_SHORT).show();
            } else {
                 cellViews[selectedRow][selectedCol].setTextColor(Color.RED);
                 Toast.makeText(this, "Incorreto", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteSelectedCell() {
         if (selectedRow != -1 && selectedCol != -1) {
            board[selectedRow][selectedCol] = 0;
            cellViews[selectedRow][selectedCol].setText("");
         }
    }

    private void startNewGame() {
        int difficulty = spinnerDifficulty.getSelectedItemPosition();
        generateSudokuPuzzle(difficulty);
        updateBoardView();
    }

    private void generateSudokuPuzzle(int difficulty) {
        int[][] mockBoard = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                 board[i][j] = mockBoard[i][j];
                 initialBoard[i][j] = mockBoard[i][j];
            }
        }
    }

    private void updateBoardView() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board[i][j] != 0) {
                    cellViews[i][j].setText(String.valueOf(board[i][j]));
                    if (initialBoard[i][j] != 0) {
                        cellViews[i][j].setTextColor(Color.BLACK);
                    } else {
                        cellViews[i][j].setTextColor(Color.BLUE);
                    }
                } else {
                    cellViews[i][j].setText("");
                }
                cellViews[i][j].setBackgroundResource(R.drawable.cell_background);
            }
        }
        selectedRow = -1;
        selectedCol = -1;
        selectedNumber = -1;
    }

    private boolean isValidSudoku() {
        return true;
    }