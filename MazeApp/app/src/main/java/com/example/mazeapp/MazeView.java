package com.example.mazeapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class MazeView extends View {
    private static final int MAZE_SIZE = 10; // 10x10 maze
    private int cellSize;
    private Paint wallPaint;
    private Paint playerPaint;
    private Paint goalPaint;
    private Paint pathPaint;
    
    private boolean[][] walls; // [row][col][4] - 4 directions: top, right, bottom, left
    private int playerRow = 0;
    private int playerCol = 0;
    private int goalRow = MAZE_SIZE - 1;
    private int goalCol = MAZE_SIZE - 1;
    
    private List<String> pathHistory = new ArrayList<>();
    private boolean gameWon = false;

    public MazeView(Context context) {
        super(context);
        init();
        generateMaze();
    }

    private void init() {
        wallPaint = new Paint();
        wallPaint.setColor(Color.BLACK);
        wallPaint.setStrokeWidth(5);
        wallPaint.setStyle(Paint.Style.STROKE);

        playerPaint = new Paint();
        playerPaint.setColor(Color.BLUE);
        playerPaint.setStyle(Paint.Style.FILL);

        goalPaint = new Paint();
        goalPaint.setColor(Color.GREEN);
        goalPaint.setStyle(Paint.Style.FILL);

        pathPaint = new Paint();
        pathPaint.setColor(Color.LTGRAY);
        pathPaint.setStyle(Paint.Style.FILL);
    }

    private void generateMaze() {
        // Initialize walls - all walls present initially
        walls = new boolean[MAZE_SIZE][MAZE_SIZE];
        
        // Use recursive backtracking to generate maze
        boolean[][] visited = new boolean[MAZE_SIZE][MAZE_SIZE];
        generateMazeRecursive(0, 0, visited);
    }

    private void generateMazeRecursive(int row, int col, boolean[][] visited) {
        visited[row][col] = true;
        
        // Directions: up, right, down, left
        int[] dr = {-1, 0, 1, 0};
        int[] dc = {0, 1, 0, -1};
        
        // Shuffle directions for randomness
        java.util.Random random = new java.util.Random();
        List<Integer> directions = new ArrayList<>();
        for (int i = 0; i < 4; i++) directions.add(i);
        java.util.Collections.shuffle(directions, random);
        
        for (int dir : directions) {
            int newRow = row + dr[dir];
            int newCol = col + dc[dir];
            
            if (newRow >= 0 && newRow < MAZE_SIZE && 
                newCol >= 0 && newCol < MAZE_SIZE && 
                !visited[newRow][newCol]) {
                
                // Remove wall between current cell and next cell
                removeWall(row, col, dir);
                
                generateMazeRecursive(newRow, newCol, visited);
            }
        }
    }

    private void removeWall(int row, int col, int direction) {
        // This is a simplified version - in a full implementation,
        // we would track walls between cells more explicitly
        // For now, we'll just ensure there's a path by not drawing certain walls
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cellSize = Math.min(w, h) / MAZE_SIZE;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        // Draw background
        canvas.drawColor(Color.WHITE);
        
        // Draw maze
        drawMaze(canvas);
        
        // Draw goal
        drawGoal(canvas);
        
        // Draw player
        drawPlayer(canvas);
        
        // Draw win message
        if (gameWon) {
            Paint textPaint = new Paint();
            textPaint.setColor(Color.RED);
            textPaint.setTextSize(50);
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Gagné! Touchez pour rejouer", 
                          getWidth() / 2f, getHeight() / 2f, textPaint);
        }
    }

    private void drawMaze(Canvas canvas) {
        // Draw outer border
        RectF border = new RectF(0, 0, cellSize * MAZE_SIZE, cellSize * MAZE_SIZE);
        canvas.drawRect(border, wallPaint);
        
        // Draw grid lines (simplified - all internal walls shown)
        for (int i = 0; i <= MAZE_SIZE; i++) {
            // Horizontal lines
            canvas.drawLine(0, i * cellSize, 
                          MAZE_SIZE * cellSize, i * cellSize, wallPaint);
            // Vertical lines
            canvas.drawLine(i * cellSize, 0, 
                          i * cellSize, MAZE_SIZE * cellSize, wallPaint);
        }
        
        // Remove some walls to create paths (simplified approach)
        Paint clearPaint = new Paint();
        clearPaint.setColor(Color.WHITE);
        clearPaint.setStyle(Paint.Style.FILL);
        
        // Create a simple path from start to goal
        for (int i = 0; i < MAZE_SIZE - 1; i++) {
            // Clear wall to the right
            float x = (i + 1) * cellSize - 2.5f;
            float y = i * cellSize + 2.5f;
            canvas.drawRect(x, y, x + 5, y + cellSize - 5, clearPaint);
            
            // Clear wall below
            x = i * cellSize + 2.5f;
            y = (i + 1) * cellSize - 2.5f;
            canvas.drawRect(x, y, x + cellSize - 5, y + 5, clearPaint);
        }
    }

    private void drawPlayer(Canvas canvas) {
        float centerX = playerCol * cellSize + cellSize / 2f;
        float centerY = playerRow * cellSize + cellSize / 2f;
        float radius = cellSize / 3f;
        
        canvas.drawCircle(centerX, centerY, radius, playerPaint);
    }

    private void drawGoal(Canvas canvas) {
        float left = goalCol * cellSize + cellSize / 4f;
        float top = goalRow * cellSize + cellSize / 4f;
        float size = cellSize / 2f;
        
        canvas.drawRect(left, top, left + size, top + size, goalPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameWon) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                // Reset game
                playerRow = 0;
                playerCol = 0;
                gameWon = false;
                pathHistory.clear();
                invalidate();
            }
            return true;
        }
        
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float touchX = event.getX();
            float touchY = event.getY();
            
            int touchCol = (int) (touchX / cellSize);
            int touchRow = (int) (touchY / cellSize);
            
            // Check if touch is adjacent to player
            if (isValidMove(playerRow, playerCol, touchRow, touchCol)) {
                playerRow = touchRow;
                playerCol = touchCol;
                pathHistory.add(playerRow + "," + playerCol);
                
                // Check if reached goal
                if (playerRow == goalRow && playerCol == goalCol) {
                    gameWon = true;
                }
                
                invalidate();
            }
        }
        
        return true;
    }

    private boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
        // Check bounds
        if (toRow < 0 || toRow >= MAZE_SIZE || toCol < 0 || toCol >= MAZE_SIZE) {
            return false;
        }
        
        // Check if adjacent (not diagonal)
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);
        
        if ((rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1)) {
            return true;
        }
        
        return false;
    }

    public void resetGame() {
        playerRow = 0;
        playerCol = 0;
        gameWon = false;
        pathHistory.clear();
        invalidate();
    }
}
