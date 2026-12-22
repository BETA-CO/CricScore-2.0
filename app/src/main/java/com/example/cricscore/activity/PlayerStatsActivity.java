package com.example.cricscore.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cricscore.R;
import com.example.cricscore.dataBase.AppDatabase;
import com.example.cricscore.dataBase.EdgeToEdgeHelper;
import com.example.cricscore.dataBase.SavedPlayersStore;
import com.example.cricscore.dataTypes.Match;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlayerStatsActivity extends AppCompatActivity {

    private static class MatchAppearance {
        final Match match;
        final String teamName;
        final ScoringActivity.PlayerStats stats;
        final boolean isSuperOver;

        MatchAppearance(Match match, String teamName, ScoringActivity.PlayerStats stats, boolean isSuperOver) {
            this.match = match;
            this.teamName = teamName;
            this.stats = stats;
            this.isSuperOver = isSuperOver;
        }
    }

    private String playerName;
    private List<String> knownNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdgeHelper.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_stats);
        EdgeToEdgeHelper.applySystemBarPadding(findViewById(R.id.scrollPlayerStats), true, true);

        playerName = getIntent().getStringExtra("playerName");
        if (playerName == null || playerName.trim().isEmpty()) {
            finish();
            return;
        }

        knownNames = SavedPlayersStore.getKnownNamesForPlayer(this, playerName);
        List<String> earlierNames = SavedPlayersStore.getEarlierNamesForPlayer(this, playerName);

        TextView tvName = findViewById(R.id.tvPlayerStatsName);
        tvName.setText(playerName);

        TextView tvAliases = findViewById(R.id.tvPlayerStatsAliases);
        if (!earlierNames.isEmpty()) {
            tvAliases.setText("Earlier: " + TextUtils.join(", ", earlierNames));
            tvAliases.setVisibility(View.VISIBLE);
        } else {
            tvAliases.setVisibility(View.GONE);
        }

        findViewById(R.id.btnBackFromPlayerStats).setOnClickListener(v -> finish());

        loadPlayerStats();
    }

    private void loadPlayerStats() {
        new Thread(() -> {
            List<Match> allMatches = AppDatabase.getDatabase(this).matchDao().getAllMatches();
            Gson gson = new Gson();
            Type listType = TypeToken.getParameterized(ArrayList.class, ScoringActivity.PlayerStats.class).getType();

            int matchesPlayed = 0;
            int innings = 0;
            int outs = 0;
            int totalRuns = 0;
            int totalBalls = 0;
            int total4s = 0;
            int total6s = 0;
            int highScore = 0;
            boolean highScoreNotOut = false;

            int totalBowlBalls = 0;
            int totalBowlRuns = 0;
            int totalMaidens = 0;
            int totalWickets = 0;
            int bestWickets = -1;
            int bestRuns = Integer.MAX_VALUE;

            int totalCatches = 0;
            int totalStumpings = 0;
            int totalRunOuts = 0;

            List<MatchAppearance> appearances = new ArrayList<>();

            if (allMatches != null) {
                for (Match match : allMatches) {
                    boolean playedInMatch = false;

                    ScoringActivity.PlayerStats statsA = findPlayerStats(gson.fromJson(match.statsAJson, listType), knownNames);
                    ScoringActivity.PlayerStats statsB = findPlayerStats(gson.fromJson(match.statsBJson, listType), knownNames);

                    if (statsA != null) {
                        playedInMatch = true;
                        appearances.add(new MatchAppearance(match, match.teamA, statsA, false));
                    }
                    if (statsB != null) {
                        playedInMatch = true;
                        appearances.add(new MatchAppearance(match, match.teamB, statsB, false));
                    }

                    if (playedInMatch) {
                        matchesPlayed++;
                    }

                    for (ScoringActivity.PlayerStats ps : new ScoringActivity.PlayerStats[]{statsA, statsB}) {
                        if (ps == null) continue;
                        if (didBat(ps)) {
                            innings++;
                            totalRuns += ps.runs;
                            totalBalls += ps.balls;
                            total4s += ps.fours;
                            total6s += ps.sixes;
                            boolean isNotOut = !ps.isOut && !"Retired Out".equals(ps.dismissal);
                            if (ps.isOut) {
                                outs++;
                            }
                            if (ps.runs > highScore || (ps.runs == highScore && isNotOut && !highScoreNotOut)) {
                                highScore = ps.runs;
                                highScoreNotOut = isNotOut;
                            }
                        }

                        totalBowlBalls += ps.bowlingBalls;
                        totalBowlRuns += ps.bowlingRuns;
                        totalMaidens += ps.maidens;
                        totalWickets += ps.wickets;
                        if (ps.bowlingBalls > 0) {
                            if (ps.wickets > bestWickets || (ps.wickets == bestWickets && ps.bowlingRuns < bestRuns)) {
                                bestWickets = ps.wickets;
                                bestRuns = ps.bowlingRuns;
                            }
                        }

                        totalCatches += ps.catches;
                        totalStumpings += ps.stumpings;
                        totalRunOuts += ps.runOuts;
                    }

                    if (match.hasSuperOver) {
                        ScoringActivity.PlayerStats superA = findPlayerStats(gson.fromJson(match.superStatsAJson, listType), knownNames);
                        ScoringActivity.PlayerStats superB = findPlayerStats(gson.fromJson(match.superStatsBJson, listType), knownNames);
                        if (superA != null && hasAnyActivity(superA)) {
                            appearances.add(new MatchAppearance(match, match.teamA, superA, true));
                        }
                        if (superB != null && hasAnyActivity(superB)) {
                            appearances.add(new MatchAppearance(match, match.teamB, superB, true));
                        }
                    }
                }
            }

            final int fMatches = matchesPlayed;
            final int fInnings = innings;
            final int fOuts = outs;
            final int fRuns = totalRuns;
            final int fBalls = totalBalls;
            final int f4s = total4s;
            final int f6s = total6s;
            final int fHighScore = highScore;
            final boolean fHighScoreNotOut = highScoreNotOut;
            final int fBowlBalls = totalBowlBalls;
            final int fBowlRuns = totalBowlRuns;
            final int fMaidens = totalMaidens;
            final int fWickets = totalWickets;
            final int fBestWickets = bestWickets;
            final int fBestRuns = bestRuns;
            final int fCatches = totalCatches;
            final int fStumpings = totalStumpings;
            final int fRunOuts = totalRunOuts;

            runOnUiThread(() -> renderStats(
                    fMatches, fInnings, fOuts, fRuns, fBalls, f4s, f6s, fHighScore, fHighScoreNotOut,
                    fBowlBalls, fBowlRuns, fMaidens, fWickets, fBestWickets, fBestRuns,
                    fCatches, fStumpings, fRunOuts, appearances
            ));
        }).start();
    }

    private void renderStats(
            int matchesPlayed, int innings, int outs, int runs, int balls, int fours, int sixes,
            int highScore, boolean highScoreNotOut,
            int bowlBalls, int bowlRuns, int maidens, int wickets, int bestWickets, int bestRuns,
            int catches, int stumpings, int runOuts,
            List<MatchAppearance> appearances
    ) {
        TextView tvSummary = findViewById(R.id.tvPlayerMatchesSummary);
        tvSummary.setText(matchesPlayed == 1 ? "1 Match Played" : matchesPlayed + " Matches Played");

        View cvEmpty = findViewById(R.id.cvNoPlayerMatches);
        View llCareer = findViewById(R.id.llCareerSection);

        if (appearances.isEmpty()) {
            cvEmpty.setVisibility(View.VISIBLE);
            llCareer.setVisibility(View.GONE);
            ((TextView) findViewById(R.id.tvNoPlayerMatches)).setText(
                    "No matches found for " + playerName + " yet. Play a match with " + playerName + " to view stats here."
            );
            return;
        }

        cvEmpty.setVisibility(View.GONE);
        llCareer.setVisibility(View.VISIBLE);

        ((TextView) findViewById(R.id.tvCareerInnings)).setText(String.valueOf(innings));
        ((TextView) findViewById(R.id.tvCareerRuns)).setText(String.valueOf(runs));
        ((TextView) findViewById(R.id.tvCareerBalls)).setText(String.valueOf(balls));
        ((TextView) findViewById(R.id.tvCareerHighScore)).setText(
                innings > 0 ? highScore + (highScoreNotOut ? "*" : "") : "0"
        );
        ((TextView) findViewById(R.id.tvCareer4s)).setText(String.valueOf(fours));
        ((TextView) findViewById(R.id.tvCareer6s)).setText(String.valueOf(sixes));
        ((TextView) findViewById(R.id.tvCareerAvg)).setText(
                outs > 0 ? String.format(Locale.US, "%.1f", (double) runs / outs) : (innings > 0 ? "-" : "0.0")
        );
        double sr = balls == 0 ? 0.0 : (runs * 100.0) / balls;
        ((TextView) findViewById(R.id.tvCareerSR)).setText(String.format(Locale.US, "%.1f", sr));

        View llBowling = findViewById(R.id.llCareerBowling);
        if (bowlBalls > 0) {
            llBowling.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tvCareerOvers)).setText((bowlBalls / 6) + "." + (bowlBalls % 6));
            ((TextView) findViewById(R.id.tvCareerMaidens)).setText(String.valueOf(maidens));
            ((TextView) findViewById(R.id.tvCareerBowlRuns)).setText(String.valueOf(bowlRuns));
            ((TextView) findViewById(R.id.tvCareerWickets)).setText(String.valueOf(wickets));
            double econ = (bowlRuns * 6.0) / bowlBalls;
            String bestStr = bestWickets >= 0 ? bestWickets + "-" + bestRuns : "0-0";
            ((TextView) findViewById(R.id.tvCareerEconBest)).setText(
                    String.format(Locale.US, "Economy: %.2f • Best: %s", econ, bestStr)
            );
        } else {
            llBowling.setVisibility(View.GONE);
        }

        View llFielding = findViewById(R.id.llCareerFielding);
        if (catches > 0 || stumpings > 0 || runOuts > 0) {
            llFielding.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tvCareerCatches)).setText(String.valueOf(catches));
            ((TextView) findViewById(R.id.tvCareerStumpings)).setText(String.valueOf(stumpings));
            ((TextView) findViewById(R.id.tvCareerRunOuts)).setText(String.valueOf(runOuts));
        } else {
            llFielding.setVisibility(View.GONE);
        }

        LinearLayout llList = findViewById(R.id.llPlayerMatchList);
        llList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (MatchAppearance app : appearances) {
            View card = inflater.inflate(R.layout.item_player_stat, llList, false);
            ScoringActivity.PlayerStats ps = app.stats;
            Match match = app.match;

            String title = match.teamA + " vs " + match.teamB + (app.isSuperOver ? " (Super Over)" : "");
            String dismissalDisplay = "DNB".equals(ps.dismissal) && ps.balls == 0 ? "Did Not Bat" : ps.dismissal;
            String playedAsSuffix = (ps.name != null && !ps.name.trim().equalsIgnoreCase(playerName.trim()))
                    ? " (as " + ps.name.trim() + ")"
                    : "";
            String subtitle = match.date + " • " + app.teamName + playedAsSuffix + " • " + dismissalDisplay;

            ((TextView) card.findViewById(R.id.tvStatName)).setText(title);
            ((TextView) card.findViewById(R.id.tvStatDismissal)).setText(subtitle);

            ((TextView) card.findViewById(R.id.tvStatRuns)).setText(String.valueOf(ps.runs));
            ((TextView) card.findViewById(R.id.tvStatBalls)).setText(String.valueOf(ps.balls));
            ((TextView) card.findViewById(R.id.tvStat4s)).setText(String.valueOf(ps.fours));
            ((TextView) card.findViewById(R.id.tvStat6s)).setText(String.valueOf(ps.sixes));
            double matchSr = ps.balls == 0 ? 0.0 : (ps.runs * 100.0) / ps.balls;
            ((TextView) card.findViewById(R.id.tvStatSR)).setText(String.format(Locale.US, "Strike Rate: %.1f", matchSr));

            if (ps.bowlingBalls > 0) {
                card.findViewById(R.id.labelBowling).setVisibility(View.VISIBLE);
                card.findViewById(R.id.gridBowling).setVisibility(View.VISIBLE);
                card.findViewById(R.id.tvStatEcon).setVisibility(View.VISIBLE);

                ((TextView) card.findViewById(R.id.tvStatOvers)).setText((ps.bowlingBalls / 6) + "." + (ps.bowlingBalls % 6));
                ((TextView) card.findViewById(R.id.tvStatMaidens)).setText(String.valueOf(ps.maidens));
                ((TextView) card.findViewById(R.id.tvStatBowlRuns)).setText(String.valueOf(ps.bowlingRuns));
                ((TextView) card.findViewById(R.id.tvStatWickets)).setText(String.valueOf(ps.wickets));
                double econ = (ps.bowlingRuns * 6.0) / ps.bowlingBalls;
                ((TextView) card.findViewById(R.id.tvStatEcon)).setText(String.format(Locale.US, "Economy: %.2f", econ));
            } else {
                card.findViewById(R.id.labelBowling).setVisibility(View.GONE);
                card.findViewById(R.id.gridBowling).setVisibility(View.GONE);
                card.findViewById(R.id.tvStatEcon).setVisibility(View.GONE);
            }

            if (ps.catches > 0 || ps.stumpings > 0 || ps.runOuts > 0) {
                card.findViewById(R.id.labelFielding).setVisibility(View.VISIBLE);
                card.findViewById(R.id.gridFielding).setVisibility(View.VISIBLE);
                ((TextView) card.findViewById(R.id.tvStatCatches)).setText(String.valueOf(ps.catches));
                ((TextView) card.findViewById(R.id.tvStatStumpings)).setText(String.valueOf(ps.stumpings));
                ((TextView) card.findViewById(R.id.tvStatRunOuts)).setText(String.valueOf(ps.runOuts));
            } else {
                card.findViewById(R.id.labelFielding).setVisibility(View.GONE);
                card.findViewById(R.id.gridFielding).setVisibility(View.GONE);
            }

            card.setOnClickListener(v -> ResultActivity.openMatchDetail(PlayerStatsActivity.this, match));
            llList.addView(card);
        }
    }

    private ScoringActivity.PlayerStats findPlayerStats(List<ScoringActivity.PlayerStats> list, List<String> targetNames) {
        if (list == null || targetNames == null || targetNames.isEmpty()) return null;
        for (String target : targetNames) {
            if (target == null) continue;
            String trimmedTarget = target.trim();
            for (ScoringActivity.PlayerStats ps : list) {
                if (ps.name != null && ps.name.trim().equalsIgnoreCase(trimmedTarget)) {
                    return ps;
                }
            }
        }
        return null;
    }

    private boolean didBat(ScoringActivity.PlayerStats ps) {
        return ps.balls > 0 || ps.runs > 0 || !"DNB".equals(ps.dismissal);
    }

    private boolean hasAnyActivity(ScoringActivity.PlayerStats ps) {
        return didBat(ps) || ps.bowlingBalls > 0 || ps.catches > 0 || ps.stumpings > 0 || ps.runOuts > 0;
    }
}
