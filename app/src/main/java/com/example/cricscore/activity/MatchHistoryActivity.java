package com.example.cricscore.activity;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cricscore.R;
import com.example.cricscore.dataBase.AppDatabase;
import com.example.cricscore.dataTypes.Match;

import java.util.List;

public class MatchHistoryActivity extends AppCompatActivity implements MatchAdapter.OnMatchClickListener {

    private RecyclerView rvHistory;
    private MatchAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_history);

        findViewById(R.id.btnBackHistory).setOnClickListener(v -> finish());

        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        
        db = AppDatabase.getDatabase(this);
        
        loadMatches();
    }

    private void loadMatches() {
        new Thread(() -> {
            List<Match> matches = db.matchDao().getAllMatches();
            runOnUiThread(() -> {
                adapter = new MatchAdapter(matches, this);
                rvHistory.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    public void onMatchClick(Match match) {
        ResultActivity.openMatchDetail(this, match);
    }

    @Override
    public void onDeleteClick(Match match) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Match")
                .setMessage("Are you sure you want to delete this match history?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        db.matchDao().delete(match);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Match deleted", Toast.LENGTH_SHORT).show();
                            loadMatches();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
