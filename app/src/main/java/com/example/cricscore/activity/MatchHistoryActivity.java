package com.example.cricscore.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cricscore.R;
import com.example.cricscore.dataBase.AppDatabase;
import com.example.cricscore.dataBase.EdgeToEdgeHelper;
import com.example.cricscore.dataTypes.Match;

import java.util.List;

public class MatchHistoryActivity extends AppCompatActivity implements MatchAdapter.OnMatchClickListener {

    private RecyclerView rvHistory;
    private TextView tvEmptyHistory;
    private MatchAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdgeHelper.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_history);
        EdgeToEdgeHelper.applySystemBarPadding(findViewById(R.id.rootMatchHistory), true, true);

        findViewById(R.id.btnBackHistory).setOnClickListener(v -> finish());

        rvHistory = findViewById(R.id.rvHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        
        db = AppDatabase.getDatabase(this);
        
        loadMatches();
    }

    private void loadMatches() {
        new Thread(() -> {
            List<Match> matches = db.matchDao().getAllMatches();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                boolean isEmpty = matches == null || matches.isEmpty();
                tvEmptyHistory.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                rvHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
                if (!isEmpty) {
                    adapter = new MatchAdapter(matches, this);
                    rvHistory.setAdapter(adapter);
                } else {
                    rvHistory.setAdapter(null);
                }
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
