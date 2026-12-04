package com.example.sudoku;

import android.graphics.Color;
import android.graphics.Typeface;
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
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TableLayout tableLayoutBoard;
    private Spinner spinnerDifficulty;
    private Button btnNewGame;
    private Button btnSolve;
    private Button btnHint;
    private GridLayout gridLayoutNumbers;
    private Button[] numberButtons = new Button[9];
    private Button btnDelete;

    private TextView[][] cellViews = new TextView[9][9];
    private int[][] board = new int[9][9];
    private int[][] initialBoard = new int[9][9];
    private int[][] solvedBoard = new int[9][9];
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int selectedNumber = -1;
    private int hintCount = 0;
    private final int MAX_HINTS = 5;

    private final int[][] EASY_PUZZLE = {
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

    private final int[][] SOLVED_EASY = {
        {5, 3, 4, 6, 7, 8, 9, 1, 2},
        {6, 7, 2, 1, 9, 5, 3, 4, 8},
        {1, 9, 8, 3, 4, 2, 5, 6, 7},
        {8, 5, 9, 7, 6, 1, 4, 2, 3},
        {4, 2, 6, 8, 5, 3, 7, 9, 1},
        {7, 1, 3, 9, 2, 4, 8, 5, 6},
        {9, 6, 1, 5, 3, 7, 2, 8, 4},
        {2, 8, 7, 4, 1, 9, 6, 3, 5},
        {3, 4, 5, 2, 8, 6, 1, 7, 9}
    };
    
    private final int[][] MEDIUM_PUZZLE = {
        {0, 0, 0, 2, 6, 0, 7, 0, 1},
        {6, 8, 0, 0, 7, 0, 0, 9, 0},
        {1, 9, 0, 0, 0, 4, 5, 0, 0},
        {8, 2, 0, 1, 0, 0, 0, 4, 0},
        {0, 0, 4, 6, 0, 2, 9, 0, 0},
        {0, 5, 0, 0, 0, 3, 0, 2, 8},
        {0, 0, 9, 3, 0, 0, 0, 7, 4},
        {0, 4, 0, 0, 5, 0, 0, 3, 6},
        {7, 0, 3, 0, 1, 8, 0, 0, 0}
    };

    private final int[][] SOLVED_MEDIUM = {
        {4, 3, 5, 2, 6, 9, 7, 8, 1},
        {6, 8, 2, 5, 7, 1, 4, 9, 3},
        {1, 9, 7, 8, 3, 4, 5, 6, 2},
        {8, 2, 6, 1, 9, 5, 3, 4, 7},
        {3, 7, 4, 6, 8, 2, 9, 1, 5},
        {9, 5, 1, 7, 4, 3, 6, 2, 8},
        {5, 1, 9, 3, 2, 6, 8, 7, 4},
        {2, 4, 8, 9, 5, 7, 1, 3, 6},
        {7, 6, 3, 4, 1, 8, 2, 5, 9}
    };

    private final int[][] HARD_PUZZLE = {
        {0, 0, 0, 6, 0, 0, 4, 0, 0},
        {7, 0, 0, 0, 0, 3, 6, 0, 0},
        {0, 0, 0, 9, 1, 0, 8, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 5, 0, 1, 8, 0, 0, 0, 3},
        {0, 0, 0, 3, 0, 6, 0, 4, 5},
        {0, 4, 0, 2, 0, 0, 0, 6, 0},
        {9, 0, 3, 0, 0, 0, 0, 0, 0},
        {0, 0, 2, 0, 0, 0, 1, 0, 0}
    };

    private final int[][] SOLVED_HARD = {
        {1, 3, 9, 6, 2, 8, 4, 5, 7},
        {7, 2, 8, 5, 4, 3, 6, 1, 9},
        {5, 6, 4, 9, 1, 7, 8, 3, 2},
        {3, 8, 6, 4, 5, 9, 2, 7, 1},
        {4, 5, 7, 1, 8, 2, 9, 6, 3},
        {2, 9, 1, 3, 7, 6, 5, 4, 8},
        {8, 4, 5, 2, 3, 1, 7, 6, 9},
        {9, 1, 3, 7, 6, 5, 4, 2, 8},
        {6, 7, 2, 8, 9, 4, 1, 9, 5}
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tableLayoutBoard = findViewById(R.id.tableLayoutBoard);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnNewGame = findViewById(R.id.btnNewGame);
        btnSolve = findViewById(R.id.btnSolve);
        btnHint = findViewById(R.id.btnHint);
        gridLayoutNumbers = findViewById(R.id.gridLayoutNumbers);
        btnDelete = findViewById(R.id.btnDelete);

        setupDifficultySpinner();
        setupBoard();
        setupNumberButtons();

        btnNewGame.setOnClickListener(v -> startNewGame());
        btnDelete.setOnClickListener(v -> deleteSelectedCell());
        btnSolve.setOnClickListener(v -> solveBoard());
        btnHint.setOnClickListener(v -> giveHint());
    }

    private void setupDifficultySpinner() {
        String[] difficulties = {"Fácil", "Médio", "Difícil"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);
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
                TableRow.LayoutParams params = new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.MATCH_PARENT,
                        1f
                );

                int rightMargin = (j == 2 || j == 5) ? 6 : 1;
                int bottomMargin = (i == 2 || i == 5) ? 6 : 1;
                params.setMargins(1, 1, rightMargin, bottomMargin);

                cell.setLayoutParams(params);
                cell.setGravity(Gravity.CENTER);
                cell.setTypeface(Typeface.DEFAULT_BOLD);
                cell.setTextSize(22);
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
            if (btn != null) {
                btn.setOnClickListener(v -> {
                    selectedNumber = number;
                    updateSelectedCell();
                });
                numberButtons[i - 1] = btn;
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

            if (!checkMoveValidity(selectedRow, selectedCol)) {
                 cellViews[selectedRow][selectedCol].setTextColor(Color.RED);
            }
        }
    }
    
    private boolean checkMoveValidity(int row, int col) {
        int val = board[row][col];
        for (int i = 0; i < 9; i++) {
            if (i != col && board[row][i] == val) return false;
            if (i != row && board[i][col] == val) return false;
        }
        int startRow = row - row % 3;
        int startCol = col - col % 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if ((i + startRow != row || j + startCol != col) && board[i + startRow][j + startCol] == val) return false;
            }
        }
        return true;
    }

    private void deleteSelectedCell() {
         if (selectedRow != -1 && selectedCol != -1 && initialBoard[selectedRow][selectedCol] == 0) {
            board[selectedRow][selectedCol] = 0;
            cellViews[selectedRow][selectedCol].setText("");
         }
    }

    private void startNewGame() {
        int difficulty = spinnerDifficulty.getSelectedItemPosition();
        hintCount = 0;
        generateSudokuPuzzle(difficulty);
        updateBoardView();
    }

    private void generateSudokuPuzzle(int difficulty) {
        int[][] puzzle;
        int[][] solved;

        if (difficulty == 0) {
            puzzle = EASY_PUZZLE;
            solved = SOLVED_EASY;
        } else if (difficulty == 1) {
            puzzle = MEDIUM_PUZZLE;
            solved = SOLVED_MEDIUM;
        } else {
            puzzle = HARD_PUZZLE;
            solved = SOLVED_HARD;
        }

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                 board[i][j] = puzzle[i][j];
                 initialBoard[i][j] = puzzle[i][j];
                 solvedBoard[i][j] = solved[i][j];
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
                cellViews[i][j].setTypeface(Typeface.DEFAULT_BOLD);
            }
        }
        selectedRow = -1;
        selectedCol = -1;
        selectedNumber = -1;
    }

    private void solveBoard() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                 board[i][j] = solvedBoard[i][j];
                 cellViews[i][j].setTextColor(Color.rgb(0, 150, 136));
                 cellViews[i][j].setText(String.valueOf(board[i][j]));
            }
        }
        Toast.makeText(this, "Jogo Resolvido!", Toast.LENGTH_LONG).show();
    }

    private void giveHint() {
         if (hintCount >= MAX_HINTS) {
             Toast.makeText(this, "Limite de dicas atingido!", Toast.LENGTH_SHORT).show();
             return;
         }
         
         boolean foundCell = false;
         for (int i = 0; i < 9; i++) {
             for (int j = 0; j < 9; j++) {
                 if (board[i][j] == 0) {
                     board[i][j] = solvedBoard[i][j];
                     cellViews[i][j].setText(String.valueOf(board[i][j]));
                     cellViews[i][j].setTextColor(Color.rgb(0, 150, 136));
                     cellViews[i][j].setBackgroundResource(R.drawable.cell_selected_background);
                     hintCount++;
                     Toast.makeText(this, "Dica utilizada! (" + hintCount + "/" + MAX_HINTS + ")", Toast.LENGTH_SHORT).show();
                     foundCell = true;
                     break;
                 }
             }
             if (foundCell) break;
         }
         if (!foundCell) {
              Toast.makeText(this, "Nenhum espaço para dica!", Toast.LENGTH_SHORT).show();
         }
    }
}
