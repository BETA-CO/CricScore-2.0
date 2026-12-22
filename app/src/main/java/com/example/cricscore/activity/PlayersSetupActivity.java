package com.example.cricscore.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cricscore.R;
import com.example.cricscore.dataBase.EdgeToEdgeHelper;
import com.example.cricscore.dataBase.SavedPlayersStore;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PlayersSetupActivity extends AppCompatActivity {

    private String teamA, teamB, commonPlayer;
    private int playerCount, totalOvers;
    private boolean setupForTeamA, enableDotOptions, skipToss, tossWinnerBatsFirst;
    private String playersA;
    private List<EditText> editTexts = new ArrayList<>();
    private final List<Chip> savedChips = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdgeHelper.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_players_setup);
        EdgeToEdgeHelper.applySystemBarPadding(findViewById(R.id.llPlayersHeader), true, false);
        EdgeToEdgeHelper.applySystemBarPadding(findViewById(R.id.scrollPlayersSetup), false, true, true);

        teamA = getIntent().getStringExtra("teamA");
        teamB = getIntent().getStringExtra("teamB");
        commonPlayer = getIntent().getStringExtra("commonPlayer");
        playerCount = getIntent().getIntExtra("playerCount", 11);
        totalOvers = getIntent().getIntExtra("totalOvers", 5);
        setupForTeamA = getIntent().getBooleanExtra("setupForTeamA", true);
        enableDotOptions = getIntent().getBooleanExtra("enableDotOptions", true);
        skipToss = getIntent().getBooleanExtra("skipToss", false);
        tossWinnerBatsFirst = getIntent().getBooleanExtra("tossWinnerBatsFirst", true);
        playersA = getIntent().getStringExtra("playersA");

        // Update labels based on which team we are setting up
        TextView tvTitle = findViewById(R.id.tvEnterPlayersTitle);
        TextView tvSubtitle = findViewById(R.id.tvEnterPlayersSubtitle);

        String currentTeam = setupForTeamA ? teamA : teamB;
        if (tvTitle != null) {
            tvTitle.setText(currentTeam + " Players");
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText("Enter names for " + currentTeam);
        }

        List<String> availableSavedPlayers = getAvailableSavedPlayers();
        setupSavedPlayersCard(availableSavedPlayers);

        LinearLayout fieldsHolder = findViewById(R.id.playerFieldsHolder);

        for (int i = 1; i <= playerCount; i++) {
            TextInputLayout inputLayout = new TextInputLayout(this, null, com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox);
            inputLayout.setHint("Player " + i);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 16);
            inputLayout.setLayoutParams(params);

            MaterialAutoCompleteTextView editText = new MaterialAutoCompleteTextView(inputLayout.getContext());
            editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
            editText.setThreshold(1);
            if (!availableSavedPlayers.isEmpty()) {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, availableSavedPlayers);
                editText.setAdapter(adapter);
            }
            editText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    syncChipStates();
                }
            });
            inputLayout.addView(editText);

            if (fieldsHolder != null) {
                fieldsHolder.addView(inputLayout);
            }
            editTexts.add(editText);
        }

        findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            boolean allFilled = true;
            boolean hasDuplicate = false;
            Set<String> seenLower = new HashSet<>();
            String commonLower = (commonPlayer != null) ? commonPlayer.trim().toLowerCase(Locale.US) : "";

            for (int i = 0; i < editTexts.size(); i++) {
                EditText et = editTexts.get(i);
                String trimmed = et.getText().toString().trim();
                if (trimmed.isEmpty()) {
                    et.setError("Player name required");
                    allFilled = false;
                } else {
                    String lower = trimmed.toLowerCase(Locale.US);
                    if (!commonLower.isEmpty() && lower.equals(commonLower)) {
                        et.setError("Already added as common player");
                        hasDuplicate = true;
                    } else if (!seenLower.add(lower)) {
                        et.setError("Duplicate player name");
                        hasDuplicate = true;
                    }
                }
            }

            if (!allFilled) {
                Toast.makeText(this, "Please fill all player names before continuing", Toast.LENGTH_SHORT).show();
                return;
            }
            if (hasDuplicate) {
                Toast.makeText(this, "Player names in a team must be unique", Toast.LENGTH_SHORT).show();
                return;
            }

            List<String> enteredNames = new ArrayList<>();
            StringBuilder names = new StringBuilder();
            for (int i = 0; i < editTexts.size(); i++) {
                String name = editTexts.get(i).getText().toString().trim();
                enteredNames.add(name);
                names.append(name);
                if (i < editTexts.size() - 1) names.append(",");
            }

            SavedPlayersStore.addPlayersList(this, enteredNames);

            if (setupForTeamA) {
                Intent intent = new Intent(PlayersSetupActivity.this, PlayersSetupActivity.class);
                intent.putExtra("teamA", teamA);
                intent.putExtra("teamB", teamB);
                intent.putExtra("commonPlayer", commonPlayer);
                intent.putExtra("playerCount", playerCount);
                intent.putExtra("totalOvers", totalOvers);
                intent.putExtra("enableDotOptions", enableDotOptions);
                intent.putExtra("setupForTeamA", false);
                intent.putExtra("skipToss", skipToss);
                intent.putExtra("tossWinnerBatsFirst", tossWinnerBatsFirst);
                intent.putExtra("playersA", names.toString());
                startActivity(intent);
                finish();
            } else {
                String finalPlayersA = playersA;
                String finalPlayersB = names.toString();
                
                // Add common player to both teams if specified
                if (commonPlayer != null && !commonPlayer.isEmpty()) {
                    finalPlayersA += "," + commonPlayer;
                    finalPlayersB += "," + commonPlayer;
                }

                int totalPlayersPerTeam = playerCount + (commonPlayer != null && !commonPlayer.isEmpty() ? 1 : 0);

                if (skipToss) {
                    Intent intent = new Intent(PlayersSetupActivity.this, ScoringActivity.class);
                    if (tossWinnerBatsFirst) {
                        intent.putExtra("teamA", teamA);
                        intent.putExtra("teamB", teamB);
                        intent.putExtra("playersA", finalPlayersA);
                        intent.putExtra("playersB", finalPlayersB);
                    } else {
                        intent.putExtra("teamA", teamB);
                        intent.putExtra("teamB", teamA);
                        intent.putExtra("playersA", finalPlayersB);
                        intent.putExtra("playersB", finalPlayersA);
                    }
                    intent.putExtra("commonPlayer", commonPlayer);
                    intent.putExtra("totalOvers", totalOvers);
                    intent.putExtra("enableDotOptions", enableDotOptions);
                    intent.putExtra("maxWicketsA", totalPlayersPerTeam - 1);
                    intent.putExtra("maxWicketsB", totalPlayersPerTeam - 1);
                    startActivity(intent);
                    finish();
                } else {
                    Intent intent = new Intent(PlayersSetupActivity.this, TossActivity.class);
                    intent.putExtra("teamA", teamA);
                    intent.putExtra("teamB", teamB);
                    intent.putExtra("commonPlayer", commonPlayer);
                    intent.putExtra("playerCount", totalPlayersPerTeam);
                    intent.putExtra("totalOvers", totalOvers);
                    intent.putExtra("enableDotOptions", enableDotOptions);
                    intent.putExtra("playersA", finalPlayersA);
                    intent.putExtra("playersB", finalPlayersB);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }

    private List<String> getAvailableSavedPlayers() {
        List<String> allSaved = SavedPlayersStore.getPlayers(this);
        Set<String> excludedLower = new HashSet<>();
        if (!setupForTeamA && playersA != null) {
            for (String p : playersA.split(",")) {
                String trimmed = p.trim();
                if (!trimmed.isEmpty()) {
                    excludedLower.add(trimmed.toLowerCase(Locale.US));
                }
            }
        }
        if (commonPlayer != null && !commonPlayer.trim().isEmpty()) {
            excludedLower.add(commonPlayer.trim().toLowerCase(Locale.US));
        }

        List<String> available = new ArrayList<>();
        for (String p : allSaved) {
            if (!excludedLower.contains(p.trim().toLowerCase(Locale.US))) {
                available.add(p);
            }
        }
        return available;
    }

    private void setupSavedPlayersCard(List<String> availableSavedPlayers) {
        MaterialCardView cvSavedPlayers = findViewById(R.id.cvSavedPlayers);
        ChipGroup chipGroup = findViewById(R.id.chipGroupSavedPlayers);
        if (cvSavedPlayers == null || chipGroup == null) return;

        if (availableSavedPlayers.isEmpty()) {
            cvSavedPlayers.setVisibility(View.GONE);
            return;
        }

        cvSavedPlayers.setVisibility(View.VISIBLE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String playerName : availableSavedPlayers) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_saved_player_chip, chipGroup, false);
            chip.setText(playerName);
            chip.setOnClickListener(v -> onSavedPlayerChipClicked(chip, playerName));
            chipGroup.addView(chip);
            savedChips.add(chip);
        }
    }

    private void onSavedPlayerChipClicked(Chip chip, String playerName) {
        for (EditText et : editTexts) {
            if (et.getText().toString().trim().equalsIgnoreCase(playerName)) {
                et.setText("");
                syncChipStates();
                return;
            }
        }

        for (EditText et : editTexts) {
            if (et.getText().toString().trim().isEmpty()) {
                et.setText(playerName);
                et.setError(null);
                syncChipStates();
                return;
            }
        }

        chip.setChecked(false);
        Toast.makeText(this, "All " + playerCount + " player slots are filled", Toast.LENGTH_SHORT).show();
    }

    private void syncChipStates() {
        Set<String> enteredLower = new HashSet<>();
        for (EditText et : editTexts) {
            String text = et.getText().toString().trim();
            if (!text.isEmpty()) {
                enteredLower.add(text.toLowerCase(Locale.US));
            }
        }
        for (Chip chip : savedChips) {
            String chipName = chip.getText().toString().trim().toLowerCase(Locale.US);
            chip.setChecked(enteredLower.contains(chipName));
        }
    }
}
