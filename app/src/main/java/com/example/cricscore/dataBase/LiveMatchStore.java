package com.example.cricscore.dataBase;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.cricscore.activity.ScoringActivity;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Persists an in-progress live match draft so scoring survives screen rotation and process death.
 */
public final class LiveMatchStore {

    private static final String PREFS_NAME = "cricscore_live_match";
    private static final String KEY_DRAFT_JSON = "live_draft_json";
    private static final Gson GSON = new Gson();

    public static class Draft {
        public String teamA;
        public String teamB;
        public String commonPlayer;
        public List<String> playersA = new ArrayList<>();
        public List<String> playersB = new ArrayList<>();
        public int totalOvers;
        public int maxWicketsA;
        public int maxWicketsB;
        public int initialTotalOvers;
        public int initialMaxWicketsA;
        public int initialMaxWicketsB;
        public boolean enableDotOptions = true;

        public int scoreA;
        public int wicketsA;
        public int ballsA;
        public int scoreB;
        public int wicketsB;
        public int ballsB;
        public boolean isInnings1 = true;

        public boolean isSuperOver;
        public int mainScoreA;
        public int mainWicketsA;
        public int mainBallsA;
        public int mainScoreB;
        public int mainWicketsB;
        public int mainBallsB;
        public ArrayList<ScoringActivity.PlayerStats> mainStatsA;
        public ArrayList<ScoringActivity.PlayerStats> mainStatsB;

        public String currentStriker = "Select";
        public String currentNonStriker = "Select";
        public String currentBowler = "Select";

        public Map<String, Integer> batsmanRuns = new HashMap<>();
        public Map<String, Integer> playerBallsPlayed = new HashMap<>();
        public Map<String, Integer> batsmanFours = new HashMap<>();
        public Map<String, Integer> batsmanSixes = new HashMap<>();
        public Map<String, String> playerDismissal = new HashMap<>();

        public Map<String, Integer> bowlerRunsMap = new HashMap<>();
        public Map<String, Integer> bowlerWicketsMap = new HashMap<>();
        public Map<String, Integer> bowlerBallsMap = new HashMap<>();
        public Map<String, Integer> bowlerMaidensMap = new HashMap<>();

        public Map<String, Integer> fielderCatches = new HashMap<>();
        public Map<String, Integer> fielderStumpings = new HashMap<>();
        public Map<String, Integer> fielderRunOuts = new HashMap<>();

        public List<String> currentOverHistory = new ArrayList<>();
        public int currentOverRuns;
        public boolean currentOverHasExtras;

        public Set<String> outPlayers = new HashSet<>();
        public Set<String> battedPlayers = new HashSet<>();
        public Map<String, Integer> retiredAtWickets = new HashMap<>();
        public List<ScoringActivity.ScoreState> history = new ArrayList<>();

        public Draft() {
        }
    }

    private LiveMatchStore() {
    }

    public static void saveDraft(Context context, Draft draft) {
        if (draft == null || draft.teamA == null || draft.teamB == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_DRAFT_JSON, GSON.toJson(draft)).apply();
    }

    public static Draft loadDraft(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_DRAFT_JSON, null);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            Draft draft = GSON.fromJson(json, Draft.class);
            if (draft == null || draft.teamA == null || draft.teamB == null) {
                return null;
            }
            return draft;
        } catch (Exception e) {
            return null;
        }
    }

    public static void clearDraft(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_DRAFT_JSON).apply();
    }
}
