package com.example.mazeapp;

import android.os.Bundle;
import android.app.Activity;

public class MainActivity extends Activity {
    private MazeView mazeView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mazeView = new MazeView(this);
        setContentView(mazeView);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }
}
