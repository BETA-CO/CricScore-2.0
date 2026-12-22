package com.example.cricscore.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cricscore.MainActivity;
import com.example.cricscore.R;
import com.example.cricscore.dataBase.AppDatabase;
import com.example.cricscore.dataBase.EdgeToEdgeHelper;
import com.example.cricscore.dataBase.LiveMatchStore;
import com.example.cricscore.dataTypes.Match;
import com.google.android.material.color.MaterialColors;
import com.google.gson.Gson;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ScoringActivity extends AppCompatActivity {

    private String teamA, teamB, commonPlayer;
    private List<String> playersA = new ArrayList<>(), playersB = new ArrayList<>();
    private int totalOvers;
    private int maxWicketsA, maxWicketsB;
    private int initialTotalOvers, initialMaxWicketsA, initialMaxWicketsB;
    private boolean enableDotOptions;
    
    private int scoreA = 0, wicketsA = 0, ballsA = 0;
    private int scoreB = 0, wicketsB = 0, ballsB = 0;
    private boolean isInnings1 = true;
    
    // Super Over tracking
    private boolean isSuperOver = false;
    private int mainScoreA, mainWicketsA, mainBallsA;
    private int mainScoreB, mainWicketsB, mainBallsB;
    private ArrayList<PlayerStats> mainStatsA, mainStatsB;

    private String currentStriker = "Select";
    private String currentNonStriker = "Select";
    private String currentBowler = "Select";

    private Map<String, Integer> batsmanRuns = new HashMap<>();
    private Map<String, Integer> playerBallsPlayed = new HashMap<>();
    private Map<String, Integer> batsmanFours = new HashMap<>();
    private Map<String, Integer> batsmanSixes = new HashMap<>();
    private Map<String, String> playerDismissal = new HashMap<>(); 

    private Map<String, Integer> bowlerRunsMap = new HashMap<>();
    private Map<String, Integer> bowlerWicketsMap = new HashMap<>();
    private Map<String, Integer> bowlerBallsMap = new HashMap<>();
    private Map<String, Integer> bowlerMaidensMap = new HashMap<>();
    
    private Map<String, Integer> fielderCatches = new HashMap<>();
    private Map<String, Integer> fielderStumpings = new HashMap<>();
    private Map<String, Integer> fielderRunOuts = new HashMap<>();

    private List<String> currentOverHistory = new ArrayList<>();
    private int currentOverRuns = 0;
    private boolean currentOverHasExtras = false; 
    
    private Set<String> outPlayers = new HashSet<>();
    private Set<String> battedPlayers = new HashSet<>();
    private Map<String, Integer> retiredAtWickets = new HashMap<>();

    private TextView tvCurrentInnings, tvScore, tvOvers, tvRunRate, tvStriker, tvNonStriker, tvBowler, tvOverRunsCircle, tvTargetStatus;
    private LinearLayout llThisOverBalls;
    private HorizontalScrollView hsvThisOver;
    private AppDatabase db;
    private AlertDialog endMatchDialog;
    private boolean isMatchSaving = false;
    private boolean isMatchClosing = false;

    public static class PlayerStats implements Serializable {
        public String name;
        public int runs;
        public int balls;
        public int fours;
        public int sixes;
        public String dismissal; 
        public boolean isOut;
        public int bowlingRuns;
        public int bowlingBalls;
        public int wickets;
        public int maidens;
        public int catches;
        public int stumpings;
        public int runOuts;

        public PlayerStats() {
            this.dismissal = "DNB";
        }

        public PlayerStats(String name) {
            this.name = name;
            this.dismissal = "DNB";
        }
    }

    public static class ScoreState {
        public int sA, wA, bA, sB, wB, bB;
        public boolean inn1;
        public String striker, nonStriker, bowler;
        public Map<String, Integer> bRuns, ballsPlayed, bFours, bSixes;
        public Map<String, Integer> boRuns, boWickets, boBalls, boMaidens;
        public Map<String, Integer> fCatches, fStumpings, fRunOuts;
        public List<String> overHistory;
        public Set<String> outPlayers;
        public Set<String> battedPlayers;
        public Map<String, Integer> retiredAtWickets;
        public Map<String, String> dismissals;
        public int cOverRuns;
        public boolean cOverHasExtras;

        public ScoreState() {
        }

        public ScoreState(int sA, int wA, int bA, int sB, int wB, int bB, boolean inn1, 
                   String striker, String nonStriker, String bowler,
                   Map<String, Integer> bRuns, Map<String, Integer> ballsPlayed, Map<String, Integer> bFours, Map<String, Integer> bSixes,
                   Map<String, Integer> boRuns, Map<String, Integer> boWickets, Map<String, Integer> boBalls, Map<String, Integer> boMaidens,
                   Map<String, Integer> fCatches, Map<String, Integer> fStumpings, Map<String, Integer> fRunOuts,
                   List<String> overHistory, Set<String> outPlayers, Set<String> battedPlayers, Map<String, Integer> retiredAtWickets, Map<String, String> dismissals, int cOverRuns, boolean cOverHasExtras) {
            this.sA = sA; this.wA = wA; this.bA = bA;
            this.sB = sB; this.wB = wB; this.bB = bB;
            this.inn1 = inn1;
            this.striker = striker;
            this.nonStriker = nonStriker;
            this.bowler = bowler;
            this.bRuns = new HashMap<>(bRuns);
            this.ballsPlayed = new HashMap<>(ballsPlayed);
            this.bFours = new HashMap<>(bFours);
            this.bSixes = new HashMap<>(bSixes);
            this.boRuns = new HashMap<>(boRuns);
            this.boWickets = new HashMap<>(boWickets);
            this.boBalls = new HashMap<>(boBalls);
            this.boMaidens = new HashMap<>(boMaidens);
            this.fCatches = new HashMap<>(fCatches);
            this.fStumpings = new HashMap<>(fStumpings);
            this.fRunOuts = new HashMap<>(fRunOuts);
            this.overHistory = new ArrayList<>(overHistory);
            this.outPlayers = new HashSet<>(outPlayers);
            this.battedPlayers = new HashSet<>(battedPlayers);
            this.retiredAtWickets = new HashMap<>(retiredAtWickets);
            this.dismissals = new HashMap<>(dismissals);
            this.cOverRuns = cOverRuns;
            this.cOverHasExtras = cOverHasExtras;
        }
    }
    private List<ScoreState> history = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdgeHelper.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scoring);
        EdgeToEdgeHelper.applySystemBarPadding(findViewById(R.id.rootScoring), true, true);

        boolean shouldRestore = getIntent().getBooleanExtra("resumeDraft", false)
                || (savedInstanceState != null && savedInstanceState.getBoolean("restore_from_draft", false));

        if (shouldRestore) {
            LiveMatchStore.Draft draft = LiveMatchStore.loadDraft(this);
            if (draft != null) {
                applyDraft(draft);
            } else {
                initFromIntent();
            }
        } else {
            initFromIntent();
        }

        if (teamA == null || teamB == null) {
            finish();
            return;
        }

        db = AppDatabase.getDatabase(this);

        tvCurrentInnings = findViewById(R.id.tvCurrentInnings);
        tvScore = findViewById(R.id.tvScore);
        tvOvers = findViewById(R.id.tvOvers);
        tvRunRate = findViewById(R.id.tvRunRate);
        tvStriker = findViewById(R.id.tvStriker);
        tvNonStriker = findViewById(R.id.tvNonStriker);
        tvBowler = findViewById(R.id.tvBowler);
        tvOverRunsCircle = findViewById(R.id.tvOverRunsCircle);
        llThisOverBalls = findViewById(R.id.llThisOverBalls);
        hsvThisOver = findViewById(R.id.hsvThisOver);
        tvTargetStatus = findViewById(R.id.tvTargetStatus);

        tvStriker.setOnClickListener(v -> showPlayerPicker(0));
        tvNonStriker.setOnClickListener(v -> showPlayerPicker(1));
        tvBowler.setOnClickListener(v -> showPlayerPicker(2));

        findViewById(R.id.btnSwap).setOnClickListener(v -> {
            if (currentStriker.equals("Select") || currentNonStriker.equals("Select")) {
                Toast.makeText(this, "Select both batters first", Toast.LENGTH_SHORT).show();
                return;
            }
            saveState();
            rotateStrike();
            updateUI();
        });

        updateUI();
        setupButtons();

        findViewById(R.id.btnFinishInnings).setOnClickListener(v -> {
            if (isInnings1) {
                new AlertDialog.Builder(this)
                        .setTitle("Finish Innings?")
                        .setMessage("Are you sure you want to end the first innings?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            saveState();
                            startSecondInnings();
                        })
                        .setNegativeButton("No", null)
                        .show();
            } else {
                new AlertDialog.Builder(this)
                        .setTitle("Finish Match?")
                        .setMessage("Are you sure you want to end the match?")
                        .setPositiveButton("Yes", (dialog, which) -> saveMatch())
                        .setNegativeButton("No", null)
                        .show();
            }
        });

        findViewById(R.id.btnUndo).setOnClickListener(v -> undo());
        findViewById(R.id.btnStopMatch).setOnClickListener(v -> showStopMatchDialog());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showEndMatchOnBackDialog();
            }
        });
        
        // Hide 1D and 2D buttons if option is disabled
        if (!enableDotOptions) {
            findViewById(R.id.btn1D).setVisibility(View.GONE);
            findViewById(R.id.btn2D).setVisibility(View.GONE);
        }

        if (shouldRestore && !isInnings1 && scoreA == scoreB && !isSuperOver
                && (wicketsB >= maxWicketsB || ballsB >= totalOvers * 6)) {
            showSuperOverDialog();
        }
    }

    private void showEndMatchOnBackDialog() {
        if (endMatchDialog != null && endMatchDialog.isShowing()) {
            return;
        }
        endMatchDialog = new AlertDialog.Builder(this)
                .setTitle("End Match?")
                .setMessage("Do you want to end the match? All current progress will be lost.")
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, which) -> exitToHome())
                .setNegativeButton("No", null)
                .show();
    }

    private void showStopMatchDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Match?")
                .setMessage("Are you sure you want to stop this match? All current progress will be lost and no data will be saved.")
                .setPositiveButton("Stop Match", (dialog, which) -> exitToHome())
                .setNegativeButton("Continue Scoring", null)
                .show();
    }

    private void exitToHome() {
        isMatchClosing = true;
        LiveMatchStore.clearDraft(this);
        Intent intent = new Intent(ScoringActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void initFromIntent() {
        teamA = getIntent().getStringExtra("teamA");
        teamB = getIntent().getStringExtra("teamB");
        commonPlayer = getIntent().getStringExtra("commonPlayer");
        String pA = getIntent().getStringExtra("playersA");
        String pB = getIntent().getStringExtra("playersB");
        totalOvers = getIntent().getIntExtra("totalOvers", 5);
        maxWicketsA = getIntent().getIntExtra("maxWicketsA", 10);
        maxWicketsB = getIntent().getIntExtra("maxWicketsB", 10);
        initialTotalOvers = totalOvers;
        initialMaxWicketsA = maxWicketsA;
        initialMaxWicketsB = maxWicketsB;
        enableDotOptions = getIntent().getBooleanExtra("enableDotOptions", true);

        playersA = parsePlayers(pA, teamA, maxWicketsA + 1);
        playersB = parsePlayers(pB, teamB, maxWicketsB + 1);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (!isMatchSaving && !isMatchClosing && teamA != null && teamB != null) {
            saveLiveDraft();
            outState.putBoolean("restore_from_draft", true);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!isMatchSaving && !isMatchClosing && teamA != null && teamB != null) {
            saveLiveDraft();
        }
    }

    private void saveLiveDraft() {
        if (isMatchSaving || isMatchClosing || teamA == null || teamB == null) return;
        LiveMatchStore.saveDraft(this, buildDraft());
    }

    private LiveMatchStore.Draft buildDraft() {
        LiveMatchStore.Draft d = new LiveMatchStore.Draft();
        d.teamA = teamA;
        d.teamB = teamB;
        d.commonPlayer = commonPlayer;
        d.playersA = new ArrayList<>(playersA);
        d.playersB = new ArrayList<>(playersB);
        d.totalOvers = totalOvers;
        d.maxWicketsA = maxWicketsA;
        d.maxWicketsB = maxWicketsB;
        d.initialTotalOvers = initialTotalOvers;
        d.initialMaxWicketsA = initialMaxWicketsA;
        d.initialMaxWicketsB = initialMaxWicketsB;
        d.enableDotOptions = enableDotOptions;

        d.scoreA = scoreA;
        d.wicketsA = wicketsA;
        d.ballsA = ballsA;
        d.scoreB = scoreB;
        d.wicketsB = wicketsB;
        d.ballsB = ballsB;
        d.isInnings1 = isInnings1;

        d.isSuperOver = isSuperOver;
        d.mainScoreA = mainScoreA;
        d.mainWicketsA = mainWicketsA;
        d.mainBallsA = mainBallsA;
        d.mainScoreB = mainScoreB;
        d.mainWicketsB = mainWicketsB;
        d.mainBallsB = mainBallsB;
        d.mainStatsA = mainStatsA != null ? new ArrayList<>(mainStatsA) : null;
        d.mainStatsB = mainStatsB != null ? new ArrayList<>(mainStatsB) : null;

        d.currentStriker = currentStriker;
        d.currentNonStriker = currentNonStriker;
        d.currentBowler = currentBowler;

        d.batsmanRuns = new HashMap<>(batsmanRuns);
        d.playerBallsPlayed = new HashMap<>(playerBallsPlayed);
        d.batsmanFours = new HashMap<>(batsmanFours);
        d.batsmanSixes = new HashMap<>(batsmanSixes);
        d.playerDismissal = new HashMap<>(playerDismissal);

        d.bowlerRunsMap = new HashMap<>(bowlerRunsMap);
        d.bowlerWicketsMap = new HashMap<>(bowlerWicketsMap);
        d.bowlerBallsMap = new HashMap<>(bowlerBallsMap);
        d.bowlerMaidensMap = new HashMap<>(bowlerMaidensMap);

        d.fielderCatches = new HashMap<>(fielderCatches);
        d.fielderStumpings = new HashMap<>(fielderStumpings);
        d.fielderRunOuts = new HashMap<>(fielderRunOuts);

        d.currentOverHistory = new ArrayList<>(currentOverHistory);
        d.currentOverRuns = currentOverRuns;
        d.currentOverHasExtras = currentOverHasExtras;

        d.outPlayers = new HashSet<>(outPlayers);
        d.battedPlayers = new HashSet<>(battedPlayers);
        d.retiredAtWickets = new HashMap<>(retiredAtWickets);
        d.history = new ArrayList<>(history);
        return d;
    }

    private void applyDraft(LiveMatchStore.Draft d) {
        teamA = d.teamA;
        teamB = d.teamB;
        commonPlayer = d.commonPlayer;
        playersA = d.playersA != null ? new ArrayList<>(d.playersA) : new ArrayList<>();
        playersB = d.playersB != null ? new ArrayList<>(d.playersB) : new ArrayList<>();
        totalOvers = d.totalOvers;
        maxWicketsA = d.maxWicketsA;
        maxWicketsB = d.maxWicketsB;
        initialTotalOvers = d.initialTotalOvers;
        initialMaxWicketsA = d.initialMaxWicketsA;
        initialMaxWicketsB = d.initialMaxWicketsB;
        enableDotOptions = d.enableDotOptions;

        scoreA = d.scoreA;
        wicketsA = d.wicketsA;
        ballsA = d.ballsA;
        scoreB = d.scoreB;
        wicketsB = d.wicketsB;
        ballsB = d.ballsB;
        isInnings1 = d.isInnings1;

        isSuperOver = d.isSuperOver;
        mainScoreA = d.mainScoreA;
        mainWicketsA = d.mainWicketsA;
        mainBallsA = d.mainBallsA;
        mainScoreB = d.mainScoreB;
        mainWicketsB = d.mainWicketsB;
        mainBallsB = d.mainBallsB;
        mainStatsA = d.mainStatsA != null ? new ArrayList<>(d.mainStatsA) : null;
        mainStatsB = d.mainStatsB != null ? new ArrayList<>(d.mainStatsB) : null;

        currentStriker = d.currentStriker != null ? d.currentStriker : "Select";
        currentNonStriker = d.currentNonStriker != null ? d.currentNonStriker : "Select";
        currentBowler = d.currentBowler != null ? d.currentBowler : "Select";

        batsmanRuns = d.batsmanRuns != null ? new HashMap<>(d.batsmanRuns) : new HashMap<>();
        playerBallsPlayed = d.playerBallsPlayed != null ? new HashMap<>(d.playerBallsPlayed) : new HashMap<>();
        batsmanFours = d.batsmanFours != null ? new HashMap<>(d.batsmanFours) : new HashMap<>();
        batsmanSixes = d.batsmanSixes != null ? new HashMap<>(d.batsmanSixes) : new HashMap<>();
        playerDismissal = d.playerDismissal != null ? new HashMap<>(d.playerDismissal) : new HashMap<>();

        bowlerRunsMap = d.bowlerRunsMap != null ? new HashMap<>(d.bowlerRunsMap) : new HashMap<>();
        bowlerWicketsMap = d.bowlerWicketsMap != null ? new HashMap<>(d.bowlerWicketsMap) : new HashMap<>();
        bowlerBallsMap = d.bowlerBallsMap != null ? new HashMap<>(d.bowlerBallsMap) : new HashMap<>();
        bowlerMaidensMap = d.bowlerMaidensMap != null ? new HashMap<>(d.bowlerMaidensMap) : new HashMap<>();

        fielderCatches = d.fielderCatches != null ? new HashMap<>(d.fielderCatches) : new HashMap<>();
        fielderStumpings = d.fielderStumpings != null ? new HashMap<>(d.fielderStumpings) : new HashMap<>();
        fielderRunOuts = d.fielderRunOuts != null ? new HashMap<>(d.fielderRunOuts) : new HashMap<>();

        currentOverHistory = d.currentOverHistory != null ? new ArrayList<>(d.currentOverHistory) : new ArrayList<>();
        currentOverRuns = d.currentOverRuns;
        currentOverHasExtras = d.currentOverHasExtras;

        outPlayers = d.outPlayers != null ? new HashSet<>(d.outPlayers) : new HashSet<>();
        battedPlayers = d.battedPlayers != null ? new HashSet<>(d.battedPlayers) : new HashSet<>();
        retiredAtWickets = d.retiredAtWickets != null ? new HashMap<>(d.retiredAtWickets) : new HashMap<>();
        history = d.history != null ? new ArrayList<>(d.history) : new ArrayList<>();
    }

    private String getPlayerKey(String playerName, boolean isTeamA) {
        return (isTeamA ? "A:" : "B:") + playerName;
    }

    private void startSecondInnings() {
        isInnings1 = false;
        currentStriker = "Select";
        currentNonStriker = "Select";
        currentBowler = "Select";
        currentOverHistory.clear();
        currentOverRuns = 0;
        currentOverHasExtras = false;
        outPlayers.clear();
        battedPlayers.clear();
        retiredAtWickets.clear();
        updateUI();
        Toast.makeText(this, "Target: " + (scoreA + 1), Toast.LENGTH_LONG).show();
    }

    private void saveState() {
        history.add(new ScoreState(scoreA, wicketsA, ballsA, scoreB, wicketsB, ballsB, isInnings1, 
                currentStriker, currentNonStriker, currentBowler, batsmanRuns, playerBallsPlayed, batsmanFours, batsmanSixes,
                bowlerRunsMap, bowlerWicketsMap, bowlerBallsMap, bowlerMaidensMap, 
                fielderCatches, fielderStumpings, fielderRunOuts,
                currentOverHistory, outPlayers, battedPlayers, retiredAtWickets, playerDismissal, currentOverRuns, currentOverHasExtras));
        if (history.size() > 50) history.remove(0);
    }

    private void undo() {
        if (!history.isEmpty()) {
            ScoreState last = history.remove(history.size() - 1);
            scoreA = last.sA; wicketsA = last.wA; ballsA = last.bA;
            scoreB = last.sB; wicketsB = last.wB; ballsB = last.bB;
            isInnings1 = last.inn1;
            currentStriker = last.striker;
            currentNonStriker = last.nonStriker;
            currentBowler = last.bowler;
            batsmanRuns = new HashMap<>(last.bRuns);
            playerBallsPlayed = new HashMap<>(last.ballsPlayed);
            batsmanFours = new HashMap<>(last.bFours);
            batsmanSixes = new HashMap<>(last.bSixes);
            bowlerRunsMap = new HashMap<>(last.boRuns);
            bowlerWicketsMap = new HashMap<>(last.boWickets);
            bowlerBallsMap = new HashMap<>(last.boBalls);
            bowlerMaidensMap = new HashMap<>(last.boMaidens);
            fielderCatches = new HashMap<>(last.fCatches);
            fielderStumpings = new HashMap<>(last.fStumpings);
            fielderRunOuts = new HashMap<>(last.fRunOuts);
            currentOverHistory = new ArrayList<>(last.overHistory);
            outPlayers = new HashSet<>(last.outPlayers);
            battedPlayers = new HashSet<>(last.battedPlayers);
            retiredAtWickets = new HashMap<>(last.retiredAtWickets);
            playerDismissal = new HashMap<>(last.dismissals);
            currentOverRuns = last.cOverRuns;
            currentOverHasExtras = last.cOverHasExtras;
            updateUI();
        } else {
            Toast.makeText(this, "Nothing to undo", Toast.LENGTH_SHORT).show();
        }
    }

    private List<String> parsePlayers(String pStr, String teamName, int count) {
        List<String> result = new ArrayList<>();
        if (pStr != null && !pStr.trim().isEmpty()) {
            String[] names = pStr.split(",");
            for (String name : names) {
                if (!name.trim().isEmpty()) {
                    result.add(name.trim());
                }
            }
        }
        while (result.size() < count) {
            result.add(teamName + " Player " + (result.size() + 1));
        }
        return result;
    }

    private void showPlayerPicker(int type) {
        List<String> pool;
        boolean isPoolTeamA;
        if (isInnings1) {
            pool = (type == 2) ? playersB : playersA;
            isPoolTeamA = (type != 2);
        } else {
            pool = (type == 2) ? playersA : playersB;
            isPoolTeamA = (type == 2);
        }
        
        List<String> available = new ArrayList<>();
        List<String> displayNames = new ArrayList<>();
        int currentWickets = isInnings1 ? wicketsA : wicketsB;
        
        for (String p : pool) {
            String pKey = getPlayerKey(p, isPoolTeamA);
            if (type == 2) {
                available.add(p);
                int runs = bowlerRunsMap.getOrDefault(pKey, 0);
                int wkts = bowlerWicketsMap.getOrDefault(pKey, 0);
                displayNames.add(p + " (" + wkts + "-" + runs + ")");
            } else {
                boolean isRetired = retiredAtWickets.containsKey(pKey);
                boolean canReturn = isRetired && currentWickets > retiredAtWickets.get(pKey);
                if (!outPlayers.contains(pKey) && !p.equals(currentStriker) && !p.equals(currentNonStriker) && (!isRetired || canReturn)) {
                    available.add(p);
                    displayNames.add(isRetired ? p + " (Retired)" : p);
                }
            }
        }

        if (available.isEmpty()) {
            Toast.makeText(this, "No players available", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] displayArray = displayNames.toArray(new String[0]);
        String title = (type == 0) ? "Select Striker" : (type == 1) ? "Select Non-Striker" : "Select Bowler";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(displayArray, (dialog, which) -> {
                    saveState();
                    String selected = available.get(which);
                    if (type == 0 || type == 1) {
                        String pKey = getPlayerKey(selected, isPoolTeamA);
                        battedPlayers.add(pKey);
                        retiredAtWickets.remove(pKey);
                        if ("Retired Out".equals(playerDismissal.get(pKey))) {
                            playerDismissal.remove(pKey);
                        }
                    }
                    if (type == 0) currentStriker = selected;
                    else if (type == 1) currentNonStriker = selected;
                    else {
                        currentBowler = selected;
                    }
                    updateUI();
                })
                .show();
    }

    private void setupButtons() {
        findViewById(R.id.btn0).setOnClickListener(v -> addRuns(0));
        findViewById(R.id.btn1).setOnClickListener(v -> addRuns(1));
        findViewById(R.id.btn2).setOnClickListener(v -> addRuns(2));
        findViewById(R.id.btn3).setOnClickListener(v -> addRuns(3));
        findViewById(R.id.btn4).setOnClickListener(v -> addRuns(4));
        findViewById(R.id.btn6).setOnClickListener(v -> addRuns(6));
        findViewById(R.id.btn1D).setOnClickListener(v -> addDotWithRuns(1));
        findViewById(R.id.btn2D).setOnClickListener(v -> addDotWithRuns(2));
        findViewById(R.id.btnWicket).setOnClickListener(v -> handleWicketClick());
        findViewById(R.id.btnWide).setOnClickListener(v -> showWideDialog());
        findViewById(R.id.btnNoBall).setOnClickListener(v -> showNoBallDialog());
    }

    private void addDotWithRuns(int runs) {
        if (!checkPlayersSelected()) return;
        saveState();
        
        String bKey = getPlayerKey(currentStriker, isInnings1);
        String boKey = getPlayerKey(currentBowler, !isInnings1);

        batsmanRuns.put(bKey, batsmanRuns.getOrDefault(bKey, 0) + runs);
        playerBallsPlayed.put(bKey, playerBallsPlayed.getOrDefault(bKey, 0) + 1);
        bowlerRunsMap.put(boKey, bowlerRunsMap.getOrDefault(boKey, 0) + runs);
        bowlerBallsMap.put(boKey, bowlerBallsMap.getOrDefault(boKey, 0) + 1);
        currentOverRuns += runs;
        
        currentOverHistory.add(runs + "D");

        if (isInnings1) {
            scoreA += runs;
            ballsA++;
            checkOverEnd(ballsA);
            checkInningsEnd();
        } else {
            scoreB += runs;
            ballsB++;
            checkOverEnd(ballsB);
            checkMatchEnd();
        }
        updateUI();
    }

    private void showNoBallDialog() {
        if (!checkPlayersSelected()) return;
        String[] options = enableDotOptions
                ? new String[]{"NB (Only)", "NB + 1 Run", "NB + 2 Runs", "NB + 3 Runs", "NB + 4 Runs", "NB + 6 Runs", "NB + 1D", "NB + 2D"}
                : new String[]{"NB (Only)", "NB + 1 Run", "NB + 2 Runs", "NB + 3 Runs", "NB + 4 Runs", "NB + 6 Runs"};
        int[] runValues = enableDotOptions
                ? new int[]{0, 1, 2, 3, 4, 6, 1, 2}
                : new int[]{0, 1, 2, 3, 4, 6};
        boolean[] isDotValues = enableDotOptions
                ? new boolean[]{false, false, false, false, false, false, true, true}
                : new boolean[]{false, false, false, false, false, false};

        new AlertDialog.Builder(this)
                .setTitle("No Ball Extras")
                .setItems(options, (dialog, which) -> {
                    handleNoBall(runValues[which], isDotValues[which]);
                })
                .show();
    }

    private void handleNoBall(int extraRuns, boolean isDotRun) {
        saveState();
        int totalRunsForBall = 1 + extraRuns; 
        
        String bKey = getPlayerKey(currentStriker, isInnings1);
        String boKey = getPlayerKey(currentBowler, !isInnings1);

        if (extraRuns > 0) {
            batsmanRuns.put(bKey, batsmanRuns.getOrDefault(bKey, 0) + extraRuns);
            if (!isDotRun) {
                if (extraRuns == 4) batsmanFours.put(bKey, batsmanFours.getOrDefault(bKey, 0) + 1);
                if (extraRuns == 6) batsmanSixes.put(bKey, batsmanSixes.getOrDefault(bKey, 0) + 1);
                if (extraRuns % 2 != 0) rotateStrike();
            }
        }
        
        bowlerRunsMap.put(boKey, bowlerRunsMap.getOrDefault(boKey, 0) + totalRunsForBall);
        currentOverRuns += totalRunsForBall;
        currentOverHasExtras = true;
        
        String suffix = extraRuns > 0 ? "+" + extraRuns + (isDotRun ? "D" : "") : "";
        currentOverHistory.add("NB" + suffix);

        if (isInnings1) {
            scoreA += totalRunsForBall;
            checkInningsEnd();
        } else {
            scoreB += totalRunsForBall;
            checkMatchEnd();
        }
        updateUI();
    }

    private void showWideDialog() {
        if (!checkPlayersSelected()) return;
        String[] options = {"Wide (Only)", "Wide + 1 Run", "Wide + 2 Runs", "Wide + 3 Runs", "Wide + 4 Runs"};
        int[] runValues = {0, 1, 2, 3, 4};
        
        new AlertDialog.Builder(this)
                .setTitle("Wide Extras")
                .setItems(options, (dialog, which) -> {
                    addExtra("WD", 1 + runValues[which]);
                })
                .show();
    }

    private void handleWicketClick() {
        if (!checkPlayersSelected()) return;
        
        String[] options = {"Striker: " + currentStriker, "Non-Striker: " + currentNonStriker};
        new AlertDialog.Builder(this)
                .setTitle("Who got out?")
                .setItems(options, (dialog, which) -> {
                    String playerOut = (which == 0) ? currentStriker : currentNonStriker;
                    showDismissalTypeDialog(playerOut, which == 0);
                })
                .show();
    }

    private void showDismissalTypeDialog(String playerName, boolean isStrikerOut) {
        String[] types = {"Bowled", "Caught", "LBW", "Run Out", "Stumped", "Hit Wicket", "Retired Out"};
        new AlertDialog.Builder(this)
                .setTitle("How was " + playerName + " out?")
                .setItems(types, (dialog, which) -> {
                    String howOut = types[which];
                    if ("Retired Out".equals(howOut)) {
                        processRetiredOut(playerName, isStrikerOut);
                    } else {
                        showFielderPicker(playerName, isStrikerOut, howOut);
                    }
                })
                .show();
    }

    private void processRetiredOut(String playerName, boolean isStrikerOut) {
        if (!hasEligibleReplacementBatter(playerName)) {
            Toast.makeText(this, "No eligible batter available to replace " + playerName, Toast.LENGTH_SHORT).show();
            return;
        }
        saveState();
        String pKey = getPlayerKey(playerName, isInnings1);
        int currentWickets = isInnings1 ? wicketsA : wicketsB;
        retiredAtWickets.put(pKey, currentWickets);
        playerDismissal.put(pKey, "Retired Out");

        if (isStrikerOut) currentStriker = "Select";
        else currentNonStriker = "Select";

        updateUI();
        Toast.makeText(this, playerName + " retired out (can return after 1 wicket)", Toast.LENGTH_SHORT).show();
        showPlayerPicker(isStrikerOut ? 0 : 1);
    }

    private boolean hasEligibleReplacementBatter(String retiringPlayer) {
        List<String> pool = isInnings1 ? playersA : playersB;
        int currentWickets = isInnings1 ? wicketsA : wicketsB;
        for (String p : pool) {
            if (p.equals(retiringPlayer) || p.equals(currentStriker) || p.equals(currentNonStriker)) {
                continue;
            }
            String pKey = getPlayerKey(p, isInnings1);
            if (outPlayers.contains(pKey)) continue;
            if (retiredAtWickets.containsKey(pKey) && currentWickets <= retiredAtWickets.get(pKey)) {
                continue;
            }
            return true;
        }
        return false;
    }

    private void showFielderPicker(String playerOutName, boolean isStrikerOut, String type) {
        if (!type.equals("Caught") && !type.equals("Stumped") && !type.equals("Run Out")) {
            processWicket(playerOutName, isStrikerOut, type + " b " + currentBowler, null);
            return;
        }

        List<String> fieldingTeam = isInnings1 ? playersB : playersA;
        String[] fielders = fieldingTeam.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("Select Fielder/Keeper")
                .setItems(fielders, (dialog, which) -> {
                    String fielderName = fielders[which];
                    String desc = type + " (" + fielderName + ") b " + currentBowler;
                    if (type.equals("Run Out")) desc = "Run Out (" + fielderName + ")";
                    processWicket(playerOutName, isStrikerOut, desc, fielderName);
                })
                .show();
    }

    private void processWicket(String playerOutName, boolean isStrikerOut, String dismissalDesc, String fielderName) {
        saveState();
        String pKey = getPlayerKey(playerOutName, isInnings1);
        String boKey = getPlayerKey(currentBowler, !isInnings1);

        if (!dismissalDesc.contains("Run Out")) {
            bowlerWicketsMap.put(boKey, bowlerWicketsMap.getOrDefault(boKey, 0) + 1);
        }
        
        if (fielderName != null) {
            String fKey = getPlayerKey(fielderName, !isInnings1);
            if (dismissalDesc.contains("Caught")) fielderCatches.put(fKey, fielderCatches.getOrDefault(fKey, 0) + 1);
            else if (dismissalDesc.contains("Stumped")) fielderStumpings.put(fKey, fielderStumpings.getOrDefault(fKey, 0) + 1);
            else if (dismissalDesc.contains("Run Out")) fielderRunOuts.put(fKey, fielderRunOuts.getOrDefault(fKey, 0) + 1);
        }
        
        outPlayers.add(pKey);
        playerDismissal.put(pKey, dismissalDesc);
        playerBallsPlayed.put(pKey, playerBallsPlayed.getOrDefault(pKey, 0) + 1);
        bowlerBallsMap.put(boKey, bowlerBallsMap.getOrDefault(boKey, 0) + 1);
        
        currentOverHistory.add("W");

        boolean wasInnings1 = isInnings1;
        if (isInnings1) {
            wicketsA++;
            ballsA++;
            if (isStrikerOut) currentStriker = "Select";
            else currentNonStriker = "Select";
            checkOverEnd(ballsA);
            checkInningsEnd();
        } else {
            wicketsB++;
            ballsB++;
            if (isStrikerOut) currentStriker = "Select";
            else currentNonStriker = "Select";
            checkOverEnd(ballsB);
            checkMatchEnd();
        }
        updateUI();
        
        if (wasInnings1 == isInnings1 && !isMatchSaving) {
            int currentWickets = isInnings1 ? wicketsA : wicketsB;
            int maxWickets = isInnings1 ? maxWicketsA : maxWicketsB;
            int currentBalls = isInnings1 ? ballsA : ballsB;
            if (currentWickets < maxWickets && currentBalls < totalOvers * 6) {
                showPlayerPicker(isStrikerOut ? 0 : 1);
            }
        }
    }

    private boolean checkPlayersSelected() {
        if (currentStriker.equals("Select") || currentNonStriker.equals("Select") || currentBowler.equals("Select")) {
            Toast.makeText(this, "Select players first!", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void addRuns(int runs) {
        if (!checkPlayersSelected()) return;
        saveState();
        
        String bKey = getPlayerKey(currentStriker, isInnings1);
        String boKey = getPlayerKey(currentBowler, !isInnings1);

        batsmanRuns.put(bKey, batsmanRuns.getOrDefault(bKey, 0) + runs);
        playerBallsPlayed.put(bKey, playerBallsPlayed.getOrDefault(bKey, 0) + 1);
        if (runs == 4) batsmanFours.put(bKey, batsmanFours.getOrDefault(bKey, 0) + 1);
        if (runs == 6) batsmanSixes.put(bKey, batsmanSixes.getOrDefault(bKey, 0) + 1);
        
        bowlerRunsMap.put(boKey, bowlerRunsMap.getOrDefault(boKey, 0) + runs);
        bowlerBallsMap.put(boKey, bowlerBallsMap.getOrDefault(boKey, 0) + 1);
        currentOverRuns += runs;
        
        currentOverHistory.add(String.valueOf(runs));

        if (isInnings1) {
            scoreA += runs;
            ballsA++;
            if (runs % 2 != 0) rotateStrike();
            checkOverEnd(ballsA);
            checkInningsEnd();
        } else {
            scoreB += runs;
            ballsB++;
            if (runs % 2 != 0) rotateStrike();
            checkOverEnd(ballsB);
            checkMatchEnd();
        }
        updateUI();
    }

    private void addExtra(String type, int runs) {
        if (!checkPlayersSelected()) return;
        saveState();
        
        String boKey = getPlayerKey(currentBowler, !isInnings1);
        bowlerRunsMap.put(boKey, bowlerRunsMap.getOrDefault(boKey, 0) + runs);
        currentOverRuns += runs;
        currentOverHasExtras = true;
        currentOverHistory.add(type + (runs > 1 ? "+" + (runs - 1) : ""));
        if ((runs - 1) % 2 != 0) rotateStrike();

        if (isInnings1) {
            scoreA += runs;
        } else {
            scoreB += runs;
            checkMatchEnd();
        }
        updateUI();
    }

    private void rotateStrike() {
        String temp = currentStriker;
        currentStriker = currentNonStriker;
        currentNonStriker = temp;
    }

    private void checkOverEnd(int totalBalls) {
        if (totalBalls > 0 && totalBalls % 6 == 0) {
            String boKey = getPlayerKey(currentBowler, !isInnings1);
            if (currentOverRuns == 0 && !currentOverHasExtras) {
                bowlerMaidensMap.put(boKey, bowlerMaidensMap.getOrDefault(boKey, 0) + 1);
            }
            currentOverRuns = 0;
            currentOverHasExtras = false;

            if (totalBalls < totalOvers * 6) {
                rotateStrike();
                currentBowler = "Select";
                currentOverHistory.clear();
                Toast.makeText(this, "Over Complete! New bowler.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void checkInningsEnd() {
        if (wicketsA >= maxWicketsA || ballsA >= totalOvers * 6) {
            startSecondInnings();
        }
    }

    private void checkMatchEnd() {
        if (scoreB > scoreA) {
            saveMatch();
        } else if (wicketsB >= maxWicketsB || ballsB >= totalOvers * 6) {
            if (scoreA == scoreB && !isSuperOver) {
                showSuperOverDialog();
            } else {
                saveMatch();
            }
        }
    }

    private void showSuperOverDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Match Drawn!")
                .setMessage("Scores are level! Would you like to play a Super Over (1 Over) to decide the winner?")
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, which) -> startSuperOver())
                .setNegativeButton("No", (dialog, which) -> saveMatch())
                .show();
    }

    private void startSuperOver() {
        // CAPTURE MAIN MATCH STATS BEFORE RESET
        mainStatsA = getDetailedStats(playersA, true);
        mainStatsB = getDetailedStats(playersB, false);
        
        mainScoreA = scoreA; mainWicketsA = wicketsA; mainBallsA = ballsA;
        mainScoreB = scoreB; mainWicketsB = wicketsB; mainBallsB = ballsB;
        
        // RULE: The team that batted first in main match should bat SECOND in Super Over.
        // So we swap teams now so Team B (who was Team 2) starts as Team 1 in Super Over.
        String tempT = teamA; teamA = teamB; teamB = tempT;
        List<String> tempP = playersA; playersA = playersB; playersB = tempP;
        int tempMaxW = initialMaxWicketsA; initialMaxWicketsA = initialMaxWicketsB; initialMaxWicketsB = tempMaxW;
        
        // Swap main match data to stay aligned with new team labels for ResultActivity
        int tempS = mainScoreA; mainScoreA = mainScoreB; mainScoreB = tempS;
        int tempW = mainWicketsA; mainWicketsA = mainWicketsB; mainWicketsB = tempW;
        int tempB = mainBallsA; mainBallsA = mainBallsB; mainBallsB = tempB;
        
        ArrayList<PlayerStats> tempStats = mainStatsA;
        mainStatsA = mainStatsB;
        mainStatsB = tempStats;

        isSuperOver = true;
        isInnings1 = true;
        totalOvers = 1;
        maxWicketsA = 2; 
        maxWicketsB = 2;
        
        // RESET GAME STATE FOR SUPER OVER (Stats are now 0)
        scoreA = 0; wicketsA = 0; ballsA = 0;
        scoreB = 0; wicketsB = 0; ballsB = 0;
        
        currentStriker = "Select";
        currentNonStriker = "Select";
        currentBowler = "Select";
        currentOverHistory.clear();
        currentOverRuns = 0;
        currentOverHasExtras = false;
        outPlayers.clear();
        battedPlayers.clear();
        retiredAtWickets.clear();
        history.clear();
        
        // CLEAR STAT MAPS FOR SUPER OVER
        batsmanRuns.clear();
        playerBallsPlayed.clear();
        batsmanFours.clear();
        batsmanSixes.clear();
        playerDismissal.clear();
        bowlerRunsMap.clear();
        bowlerWicketsMap.clear();
        bowlerBallsMap.clear();
        bowlerMaidensMap.clear();
        fielderCatches.clear();
        fielderStumpings.clear();
        fielderRunOuts.clear();
        
        updateUI();
        Toast.makeText(this, "SUPER OVER STARTED!", Toast.LENGTH_SHORT).show();
    }

    private void updateUI() {
        String inningsTitle = isSuperOver ? "SUPER OVER: " : "";
        if (isInnings1) {
            tvCurrentInnings.setText(inningsTitle + teamA + " Batting");
            tvScore.setText(scoreA + "/" + wicketsA);
            tvOvers.setText("Overs: " + getOvers(ballsA) + " / " + totalOvers);
            tvRunRate.setText("CRR: " + String.format(Locale.US, "%.2f", getRunRate(scoreA, ballsA)));
            tvTargetStatus.setVisibility(View.GONE);
        } else {
            tvCurrentInnings.setText(inningsTitle + teamB + " Batting (Target: " + (scoreA + 1) + ")");
            tvScore.setText(scoreB + "/" + wicketsB);
            tvOvers.setText("Overs: " + getOvers(ballsB) + " / " + totalOvers);
            tvRunRate.setText("CRR: " + String.format(Locale.US, "%.2f", getRunRate(scoreB, ballsB)));
            
            int runsNeeded = (scoreA + 1) - scoreB;
            int ballsRemaining = (totalOvers * 6) - ballsB;
            
            if (runsNeeded > 0) {
                tvTargetStatus.setText(runsNeeded + " runs needed from " + ballsRemaining + " balls");
                tvTargetStatus.setVisibility(View.VISIBLE);
            } else {
                tvTargetStatus.setVisibility(View.GONE);
            }
        }

        String sKey = getPlayerKey(currentStriker, isInnings1);
        String nsKey = getPlayerKey(currentNonStriker, isInnings1);
        String boKey = getPlayerKey(currentBowler, !isInnings1);

        tvStriker.setText("Striker: " + currentStriker + (currentStriker.equals("Select") ? "" : " (" + batsmanRuns.getOrDefault(sKey, 0) + ")"));
        tvNonStriker.setText("Non-Striker: " + currentNonStriker + (currentNonStriker.equals("Select") ? "" : " (" + batsmanRuns.getOrDefault(nsKey, 0) + ")"));
        tvBowler.setText("Bowler: " + currentBowler + (currentBowler.equals("Select") ? "" : " (" + bowlerWicketsMap.getOrDefault(boKey, 0) + "-" + bowlerRunsMap.getOrDefault(boKey, 0) + ")"));
        tvOverRunsCircle.setText(String.valueOf(currentOverRuns));

        updateThisOverCircles();
        
        boolean enabled = !currentStriker.equals("Select") && !currentNonStriker.equals("Select") && !currentBowler.equals("Select");
        findViewById(R.id.btn0).setEnabled(enabled);
        findViewById(R.id.btn1).setEnabled(enabled);
        findViewById(R.id.btn2).setEnabled(enabled);
        findViewById(R.id.btn3).setEnabled(enabled);
        findViewById(R.id.btn4).setEnabled(enabled);
        findViewById(R.id.btn6).setEnabled(enabled);
        findViewById(R.id.btn1D).setEnabled(enabled);
        findViewById(R.id.btn2D).setEnabled(enabled);
        findViewById(R.id.btnWicket).setEnabled(enabled);
        findViewById(R.id.btnWide).setEnabled(enabled);
        findViewById(R.id.btnNoBall).setEnabled(enabled);

        saveLiveDraft();
    }

    private void updateThisOverCircles() {
        llThisOverBalls.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int sizePx = Math.round(28 * density);
        int padHPx = Math.round(6 * density);
        int marginPx = Math.round(6 * density);

        int defaultBg = MaterialColors.getColor(llThisOverBalls, com.google.android.material.R.attr.colorSurfaceVariant);
        int defaultFg = MaterialColors.getColor(llThisOverBalls, android.R.attr.textColorPrimary);
        int primaryBg = MaterialColors.getColor(llThisOverBalls, androidx.appcompat.R.attr.colorPrimary);
        int primaryFg = MaterialColors.getColor(llThisOverBalls, com.google.android.material.R.attr.colorOnPrimary);
        int wicketBg = MaterialColors.getColor(llThisOverBalls, com.google.android.material.R.attr.colorSecondary);
        int wicketFg = MaterialColors.getColor(llThisOverBalls, com.google.android.material.R.attr.colorOnSecondary);

        for (String ball : currentOverHistory) {
            TextView tvBall = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    sizePx
            );
            lp.setMarginEnd(marginPx);
            tvBall.setLayoutParams(lp);
            tvBall.setMinimumWidth(sizePx);
            tvBall.setPadding(padHPx, 0, padHPx, 0);
            tvBall.setGravity(Gravity.CENTER);
            tvBall.setText(ball);
            tvBall.setTextSize(11f);
            tvBall.setTypeface(Typeface.DEFAULT_BOLD);
            tvBall.setBackgroundResource(R.drawable.bg_over_ball_circle);

            if ("W".equals(ball)) {
                tvBall.setBackgroundTintList(ColorStateList.valueOf(wicketBg));
                tvBall.setTextColor(wicketFg);
            } else if ("4".equals(ball) || "6".equals(ball)) {
                tvBall.setBackgroundTintList(ColorStateList.valueOf(primaryBg));
                tvBall.setTextColor(primaryFg);
            } else {
                tvBall.setBackgroundTintList(ColorStateList.valueOf(defaultBg));
                tvBall.setTextColor(defaultFg);
            }

            llThisOverBalls.addView(tvBall);
        }

        hsvThisOver.post(() -> hsvThisOver.fullScroll(View.FOCUS_RIGHT));
    }

    private String getOvers(int totalBalls) {
        int overs = totalBalls / 6;
        int balls = totalBalls % 6;
        return overs + "." + balls;
    }

    private double getRunRate(int runs, int totalBalls) {
        if (totalBalls == 0) return 0.0;
        return (runs * 6.0) / totalBalls;
    }

    private void saveMatch() {
        if (isMatchSaving) return;
        isMatchSaving = true;
        String winner;
        if (scoreB > scoreA) winner = teamB;
        else if (scoreA > scoreB) winner = teamA;
        else winner = "Draw";

        if (isSuperOver && !winner.equals("Draw")) {
            winner += " (Super Over)";
        }

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        int finalScoreA = isSuperOver ? mainScoreA : scoreA;
        int finalWicketsA = isSuperOver ? mainWicketsA : wicketsA;
        double finalOversA = Double.parseDouble(getOvers(isSuperOver ? mainBallsA : ballsA));

        int finalScoreB = isSuperOver ? mainScoreB : scoreB;
        int finalWicketsB = isSuperOver ? mainWicketsB : wicketsB;
        double finalOversB = Double.parseDouble(getOvers(isSuperOver ? mainBallsB : ballsB));

        ArrayList<PlayerStats> statsA, statsB;
        ArrayList<PlayerStats> superStatsA = null, superStatsB = null;

        if (isSuperOver) {
            statsA = mainStatsA;
            statsB = mainStatsB;
            superStatsA = getDetailedStats(playersA, true);
            superStatsB = getDetailedStats(playersB, false);
        } else {
            statsA = getDetailedStats(playersA, true);
            statsB = getDetailedStats(playersB, false);
        }
        
        Gson gson = new Gson();
        String statsAJson = gson.toJson(statsA);
        String statsBJson = gson.toJson(statsB);

        Match match = new Match(teamA, teamB, finalScoreA, finalWicketsA, finalOversA,
                                finalScoreB, finalWicketsB, finalOversB, winner, date,
                                statsAJson, statsBJson);
        
        if (isSuperOver) {
            match.hasSuperOver = true;
            match.superScoreA = scoreA;
            match.superWicketsA = wicketsA;
            match.superScoreB = scoreB;
            match.superWicketsB = wicketsB;
            match.superStatsAJson = gson.toJson(superStatsA);
            match.superStatsBJson = gson.toJson(superStatsB);
        }

        String finalWinner = winner;
        ArrayList<PlayerStats> finalStatsA = statsA;
        ArrayList<PlayerStats> finalStatsB = statsB;
        ArrayList<PlayerStats> finalSuperStatsA = superStatsA;
        ArrayList<PlayerStats> finalSuperStatsB = superStatsB;

        new Thread(() -> {
            db.matchDao().insert(match);
            LiveMatchStore.clearDraft(ScoringActivity.this);
            runOnUiThread(() -> {
                Intent intent = new Intent(ScoringActivity.this, ResultActivity.class);
                intent.putExtra("winner", finalWinner);
                intent.putExtra("teamA", teamA);
                intent.putExtra("teamB", teamB);
                intent.putExtra("scoreA", finalScoreA);
                intent.putExtra("wicketsA", finalWicketsA);
                intent.putExtra("oversA", finalOversA);
                intent.putExtra("scoreB", finalScoreB);
                intent.putExtra("wicketsB", finalWicketsB);
                intent.putExtra("oversB", finalOversB);
                intent.putExtra("statsA", finalStatsA);
                intent.putExtra("statsB", finalStatsB);
                intent.putExtra("canRematch", true);
                intent.putExtra("playersA", TextUtils.join(",", playersA));
                intent.putExtra("playersB", TextUtils.join(",", playersB));
                intent.putExtra("commonPlayer", commonPlayer);
                intent.putExtra("totalOvers", initialTotalOvers);
                intent.putExtra("maxWicketsA", initialMaxWicketsA);
                intent.putExtra("maxWicketsB", initialMaxWicketsB);
                intent.putExtra("enableDotOptions", enableDotOptions);
                if (isSuperOver) {
                    intent.putExtra("hasSuperOver", true);
                    intent.putExtra("superScoreA", scoreA);
                    intent.putExtra("superWicketsA", wicketsA);
                    intent.putExtra("superScoreB", scoreB);
                    intent.putExtra("superWicketsB", wicketsB);
                    intent.putExtra("superStatsA", finalSuperStatsA);
                    intent.putExtra("superStatsB", finalSuperStatsB);
                }
                startActivity(intent);
                finish();
            });
        }).start();
    }

    private ArrayList<PlayerStats> getDetailedStats(List<String> players, boolean isTeamA) {
        ArrayList<PlayerStats> stats = new ArrayList<>();
        for (String name : players) {
            String pKey = getPlayerKey(name, isTeamA);
            PlayerStats ps = new PlayerStats(name);
            
            ps.runs = batsmanRuns.getOrDefault(pKey, 0);
            ps.balls = playerBallsPlayed.getOrDefault(pKey, 0);
            ps.fours = batsmanFours.getOrDefault(pKey, 0);
            ps.sixes = batsmanSixes.getOrDefault(pKey, 0);
            ps.isOut = outPlayers.contains(pKey);
            ps.dismissal = playerDismissal.getOrDefault(pKey, (battedPlayers.contains(pKey) || ps.balls > 0 || ps.runs > 0) ? "Not Out" : "DNB");

            ps.bowlingRuns = bowlerRunsMap.getOrDefault(pKey, 0);
            ps.bowlingBalls = bowlerBallsMap.getOrDefault(pKey, 0);
            ps.wickets = bowlerWicketsMap.getOrDefault(pKey, 0);
            ps.maidens = bowlerMaidensMap.getOrDefault(pKey, 0);
            
            ps.catches = fielderCatches.getOrDefault(pKey, 0);
            ps.stumpings = fielderStumpings.getOrDefault(pKey, 0);
            ps.runOuts = fielderRunOuts.getOrDefault(pKey, 0);

            stats.add(ps);
        }
        return stats;
    }
}
