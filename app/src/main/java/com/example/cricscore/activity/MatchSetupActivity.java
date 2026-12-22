package com.example.cricscore.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cricscore.R;
import com.example.cricscore.dataBase.EdgeToEdgeHelper;
import com.example.cricscore.dataBase.SavedPlayersStore;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class MatchSetupActivity extends AppCompatActivity {

    private TextInputEditText etTeamA, etTeamB, etPlayerCount, etTotalOvers;
    private MaterialAutoCompleteTextView etCommonPlayer;
    private MaterialCheckBox cbEnableDotOptions;
    private boolean fromTossOnly;
    private RadioGroup rgTossDecision;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdgeHelper.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_setup);
        EdgeToEdgeHelper.applySystemBarPadding(findViewById(R.id.appBarMatchSetup), true, false);
        EdgeToEdgeHelper.applySystemBarPadding(findViewById(R.id.scrollMatchSetup), false, true, true);

        MaterialToolbar toolbar = findViewById(R.id.toolbarMatchSetup);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTeamA = findViewById(R.id.etTeamA);
        etTeamB = findViewById(R.id.etTeamB);
        etPlayerCount = findViewById(R.id.etPlayerCount);
        etTotalOvers = findViewById(R.id.etTotalOvers);
        etCommonPlayer = findViewById(R.id.etCommonPlayer);
        cbEnableDotOptions = findViewById(R.id.cbEnableDotOptions);
        rgTossDecision = findViewById(R.id.rgTossDecision);

        fromTossOnly = getIntent().getBooleanExtra("fromTossOnly", false);
        String tossResult = getIntent().getStringExtra("tossResult");
        if (fromTossOnly) {
            findViewById(R.id.cvTossInfoBanner).setVisibility(View.VISIBLE);
            findViewById(R.id.llTossWinnerChoice).setVisibility(View.VISIBLE);
            TextView tvTossInfoTitle = findViewById(R.id.tvTossInfoTitle);
            if (tossResult != null && !tossResult.isEmpty()) {
                tvTossInfoTitle.setText("Toss Completed (" + tossResult + ")");
            }
            TextInputLayout tilTeamA = findViewById(R.id.tilTeamA);
            tilTeamA.setHint("Team A Name (Toss Winning Team)");
        }

        setupCommonPlayerAutocomplete();

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            String teamA = etTeamA.getText().toString().trim();
            String teamB = etTeamB.getText().toString().trim();
            String pCountStr = etPlayerCount.getText().toString().trim();
            String oversStr = etTotalOvers.getText().toString().trim();
            String commonPlayer = etCommonPlayer.getText().toString().trim();
            boolean enableDotOptions = cbEnableDotOptions.isChecked();

            if (teamA.isEmpty() || teamB.isEmpty() || pCountStr.isEmpty() || oversStr.isEmpty()) {
                Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
                return;
            }

            if (teamA.equalsIgnoreCase(teamB)) {
                etTeamB.setError("Team names must be different");
                Toast.makeText(this, "Team A and Team B must have different names", Toast.LENGTH_SHORT).show();
                return;
            }

            int playerCount;
            int totalOvers;
            try {
                playerCount = Integer.parseInt(pCountStr);
                totalOvers = Integer.parseInt(oversStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter valid numbers for players and overs", Toast.LENGTH_SHORT).show();
                return;
            }

            if (playerCount < 2) {
                etPlayerCount.setError("Minimum 2 players required");
                Toast.makeText(this, "Minimum 2 players required per team", Toast.LENGTH_SHORT).show();
                return;
            }

            if (totalOvers < 1) {
                etTotalOvers.setError("Minimum 1 over required");
                Toast.makeText(this, "Total overs must be at least 1", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!commonPlayer.isEmpty()) {
                SavedPlayersStore.addPlayer(this, commonPlayer);
            }

            boolean tossWinnerBatsFirst = !fromTossOnly || rgTossDecision.getCheckedRadioButtonId() != R.id.rbBowlFirst;

            Intent intent = new Intent(MatchSetupActivity.this, PlayersSetupActivity.class);
            intent.putExtra("teamA", teamA);
            intent.putExtra("teamB", teamB);
            intent.putExtra("playerCount", playerCount);
            intent.putExtra("totalOvers", totalOvers);
            intent.putExtra("commonPlayer", commonPlayer);
            intent.putExtra("enableDotOptions", enableDotOptions);
            intent.putExtra("setupForTeamA", true);
            intent.putExtra("skipToss", fromTossOnly);
            intent.putExtra("tossWinnerBatsFirst", tossWinnerBatsFirst);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupCommonPlayerAutocomplete();
    }

    private void setupCommonPlayerAutocomplete() {
        List<String> savedPlayers = SavedPlayersStore.getPlayers(this);
        if (!savedPlayers.isEmpty()) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, savedPlayers);
            etCommonPlayer.setAdapter(adapter);
        }
    }
}
