package com.example.cricscore;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cricscore.activity.MatchHistoryActivity;
import com.example.cricscore.activity.MatchSetupActivity;
import com.example.cricscore.activity.PlayerStatsActivity;
import com.example.cricscore.activity.ResultActivity;
import com.example.cricscore.activity.ScoringActivity;
import com.example.cricscore.activity.TossActivity;
import com.example.cricscore.dataBase.AppDatabase;
import com.example.cricscore.dataBase.EdgeToEdgeHelper;
import com.example.cricscore.dataBase.LiveMatchStore;
import com.example.cricscore.dataBase.SavedPlayersStore;
import com.example.cricscore.dataBase.ThemeHelper;
import com.example.cricscore.dataTypes.Match;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_SELECTED_TAB = "selected_tab";
    private static final int TAB_HOME = 0;
    private static final int TAB_PLAYERS = 1;
    private static final int TAB_RULES = 2;

    private RecyclerView rvMainPager;
    private LinearLayoutManager pagerLayoutManager;
    private PagerSnapHelper pagerSnapHelper;

    private View pageHome, pagePlayers, pageRules;
    private LinearLayout tabHome, tabPlayers, tabRules;
    private ImageView ivTabHome, ivTabPlayers, ivTabRules;
    private TextView tvTabHome, tvTabPlayers, tvTabRules;
    private TextInputEditText etNewPlayer;
    private TextView tvSavedPlayersCount, tvNoSavedPlayers;
    private LinearLayout llSavedPlayersList;
    private MaterialCardView cvLastMatch, cvResumeMatch;
    private TextView tvLastMatchTeams, tvLastMatchWinner, tvResumeMatchTeams, tvResumeMatchScore;
    private ImageButton btnDiscardResumeMatch;
    private int selectedTab = TAB_HOME;
    private boolean isProgrammaticScroll = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdgeHelper.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState != null) {
            selectedTab = savedInstanceState.getInt(KEY_SELECTED_TAB, TAB_HOME);
        }

        rvMainPager = findViewById(R.id.rvMainPager);
        LayoutInflater inflater = LayoutInflater.from(this);
        pageHome = inflater.inflate(R.layout.page_home, null, false);
        pagePlayers = inflater.inflate(R.layout.page_add_players, null, false);
        pageRules = inflater.inflate(R.layout.page_rules, null, false);

        EdgeToEdgeHelper.applySystemBarPadding(rvMainPager, true, false);
        EdgeToEdgeHelper.applyBottomMargin(findViewById(R.id.cvPillNav));
        EdgeToEdgeHelper.applySystemBarPadding(pageHome, false, false, true, false);
        EdgeToEdgeHelper.applySystemBarPadding(pagePlayers, false, false, true, true);
        EdgeToEdgeHelper.applySystemBarPadding(pageRules, false, false, true, false);

        tabHome = findViewById(R.id.tabHome);
        tabPlayers = findViewById(R.id.tabPlayers);
        tabRules = findViewById(R.id.tabRules);
        ivTabHome = findViewById(R.id.ivTabHome);
        ivTabPlayers = findViewById(R.id.ivTabPlayers);
        ivTabRules = findViewById(R.id.ivTabRules);
        tvTabHome = findViewById(R.id.tvTabHome);
        tvTabPlayers = findViewById(R.id.tvTabPlayers);
        tvTabRules = findViewById(R.id.tvTabRules);

        cvLastMatch = pageHome.findViewById(R.id.cvLastMatch);
        tvLastMatchTeams = pageHome.findViewById(R.id.tvLastMatchTeams);
        tvLastMatchWinner = pageHome.findViewById(R.id.tvLastMatchWinner);

        cvResumeMatch = pageHome.findViewById(R.id.cvResumeMatch);
        tvResumeMatchTeams = pageHome.findViewById(R.id.tvResumeMatchTeams);
        tvResumeMatchScore = pageHome.findViewById(R.id.tvResumeMatchScore);
        btnDiscardResumeMatch = pageHome.findViewById(R.id.btnDiscardResumeMatch);

        etNewPlayer = pagePlayers.findViewById(R.id.etNewPlayer);
        tvSavedPlayersCount = pagePlayers.findViewById(R.id.tvSavedPlayersCount);
        tvNoSavedPlayers = pagePlayers.findViewById(R.id.tvNoSavedPlayers);
        llSavedPlayersList = pagePlayers.findViewById(R.id.llSavedPlayersList);

        setupPager();

        tabHome.setOnClickListener(v -> selectTab(TAB_HOME, true, true));
        tabPlayers.setOnClickListener(v -> selectTab(TAB_PLAYERS, true, true));
        tabRules.setOnClickListener(v -> selectTab(TAB_RULES, true, true));

        selectTab(selectedTab, false, false);
        rvMainPager.scrollToPosition(selectedTab);

        pagePlayers.findViewById(R.id.btnAddPlayer).setOnClickListener(v -> addNewPlayer());
        etNewPlayer.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addNewPlayer();
                return true;
            }
            return false;
        });

        pageHome.findViewById(R.id.btnStartMatch).setOnClickListener(v -> {
            startActivity(
                    new Intent(MainActivity.this, MatchSetupActivity.class)
            );
        });

        pageHome.findViewById(R.id.btnTossOnly).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TossActivity.class);
            intent.putExtra("tossOnly", true);
            startActivity(intent);
        });

        pageHome.findViewById(R.id.btnHistory).setOnClickListener(v -> {
            startActivity(
                    new Intent(MainActivity.this, MatchHistoryActivity.class)
            );
        });

        MaterialButton btnThemeToggle = pageHome.findViewById(R.id.btnThemeToggle);
        updateThemeToggleButton(btnThemeToggle);
        btnThemeToggle.setOnClickListener(v -> {
            boolean isDark = ThemeHelper.isDarkModeActive(this);
            ThemeHelper.setNightMode(this, isDark
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES);
        });

        updateResumeMatchCard();
        updateLastMatchSummary();
        refreshSavedPlayersList();
    }

    private void updateThemeToggleButton(MaterialButton btnThemeToggle) {
        boolean isDark = ThemeHelper.isDarkModeActive(this);
        btnThemeToggle.setText(isDark ? "Light Mode" : "Dark Mode");
        btnThemeToggle.setIconResource(isDark ? R.drawable.ic_light_mode : R.drawable.ic_dark_mode);
    }

    private void setupPager() {
        pagerLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvMainPager.setLayoutManager(pagerLayoutManager);
        rvMainPager.setItemViewCacheSize(3);
        pagerSnapHelper = new PagerSnapHelper();
        pagerSnapHelper.attachToRecyclerView(rvMainPager);

        View[] pages = new View[]{pageHome, pagePlayers, pageRules};
        rvMainPager.setAdapter(new RecyclerView.Adapter<PageViewHolder>() {
            @Override
            public int getItemViewType(int position) {
                return position;
            }

            @NonNull
            @Override
            public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                FrameLayout container = new FrameLayout(parent.getContext());
                container.setLayoutParams(new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                ));
                return new PageViewHolder(container);
            }

            @Override
            public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
                View page = pages[position];
                if (page.getParent() instanceof ViewGroup) {
                    ((ViewGroup) page.getParent()).removeView(page);
                }
                holder.container.removeAllViews();
                holder.container.addView(page, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                ));
                ViewCompat.requestApplyInsets(page);
            }

            @Override
            public int getItemCount() {
                return pages.length;
            }
        });

        rvMainPager.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    isProgrammaticScroll = false;
                } else if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    isProgrammaticScroll = false;
                    syncTabToCurrentSnap();
                }
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (!isProgrammaticScroll && dx != 0) {
                    syncTabToCurrentSnap();
                }
            }
        });
    }

    private void syncTabToCurrentSnap() {
        View snapView = pagerSnapHelper.findSnapView(pagerLayoutManager);
        if (snapView != null) {
            int pos = pagerLayoutManager.getPosition(snapView);
            if (pos != RecyclerView.NO_POSITION && pos != selectedTab) {
                selectTab(pos, true, false);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, selectedTab);
    }

    private void selectTab(int tab, boolean animate, boolean scrollPager) {
        boolean changed = (selectedTab != tab);
        selectedTab = tab;

        if (scrollPager && rvMainPager != null) {
            if (changed) {
                isProgrammaticScroll = true;
            }
            rvMainPager.smoothScrollToPosition(tab);
        }

        int activeTextColor = MaterialColors.getColor(tvTabHome, com.google.android.material.R.attr.colorOnSecondaryContainer);
        int inactiveTextColor = MaterialColors.getColor(tvTabHome, android.R.attr.textColorSecondary);

        updateNavTabState(tabHome, ivTabHome, tvTabHome, tab == TAB_HOME, activeTextColor, inactiveTextColor, animate && changed);
        updateNavTabState(tabPlayers, ivTabPlayers, tvTabPlayers, tab == TAB_PLAYERS, activeTextColor, inactiveTextColor, animate && changed);
        updateNavTabState(tabRules, ivTabRules, tvTabRules, tab == TAB_RULES, activeTextColor, inactiveTextColor, animate && changed);

        if (tab != TAB_PLAYERS) {
            hideKeyboard();
        }
    }

    private void updateNavTabState(LinearLayout tabView, ImageView icon, TextView label, boolean selected, int activeColor, int inactiveColor, boolean popIcon) {
        tabView.setBackgroundResource(selected ? R.drawable.bg_nav_pill_active : 0);
        label.setTextColor(selected ? activeColor : inactiveColor);
        if (selected) {
            icon.animate().cancel();
            icon.setVisibility(View.VISIBLE);
            if (popIcon) {
                icon.setAlpha(0f);
                icon.setScaleX(0.9f);
                icon.setScaleY(0.9f);
                icon.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            } else {
                icon.setAlpha(1f);
                icon.setScaleX(1f);
                icon.setScaleY(1f);
            }
        } else {
            icon.animate().cancel();
            icon.setAlpha(1f);
            icon.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateResumeMatchCard();
        updateLastMatchSummary();
        refreshSavedPlayersList();
    }

    private void addNewPlayer() {
        String raw = etNewPlayer.getText() != null ? etNewPlayer.getText().toString().trim() : "";
        if (raw.isEmpty()) {
            etNewPlayer.setError("Enter a player name");
            return;
        }
        int added = SavedPlayersStore.addPlayers(this, raw);
        if (added > 0) {
            etNewPlayer.setText("");
            etNewPlayer.setError(null);
            refreshSavedPlayersList();
            Toast.makeText(this, added == 1 ? "Player saved" : added + " players saved", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Player already saved", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshSavedPlayersList() {
        if (llSavedPlayersList == null) return;
        List<String> players = SavedPlayersStore.getPlayers(this);
        tvSavedPlayersCount.setText("Saved Players (" + players.size() + ")");
        llSavedPlayersList.removeAllViews();

        if (players.isEmpty()) {
            tvNoSavedPlayers.setVisibility(View.VISIBLE);
            return;
        }
        tvNoSavedPlayers.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (String name : players) {
            View row = inflater.inflate(R.layout.item_saved_player, llSavedPlayersList, false);
            TextView tvName = row.findViewById(R.id.tvSavedPlayerName);
            TextView tvAliases = row.findViewById(R.id.tvSavedPlayerAliases);
            ImageButton btnEdit = row.findViewById(R.id.btnEditSavedPlayer);
            ImageButton btnDelete = row.findViewById(R.id.btnDeleteSavedPlayer);
            tvName.setText(name);

            List<String> earlierNames = SavedPlayersStore.getEarlierNamesForPlayer(this, name);
            if (!earlierNames.isEmpty()) {
                tvAliases.setText("Earlier: " + TextUtils.join(", ", earlierNames));
                tvAliases.setVisibility(View.VISIBLE);
            } else {
                tvAliases.setVisibility(View.GONE);
            }

            row.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, PlayerStatsActivity.class);
                intent.putExtra("playerName", name);
                startActivity(intent);
            });
            btnEdit.setOnClickListener(v -> showEditPlayerDialog(name));
            btnDelete.setOnClickListener(v -> {
                SavedPlayersStore.removePlayer(this, name);
                refreshSavedPlayersList();
            });
            llSavedPlayersList.addView(row);
        }
    }

    private void showEditPlayerDialog(String currentName) {
        int horizontalPad = Math.round(24 * getResources().getDisplayMetrics().density);
        int topPad = Math.round(12 * getResources().getDisplayMetrics().density);

        FrameLayout wrapper = new FrameLayout(this);
        wrapper.setPadding(horizontalPad, topPad, horizontalPad, 0);

        TextInputLayout inputLayout = new TextInputLayout(
                this,
                null,
                com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox
        );
        inputLayout.setHint("Player Name");

        TextInputEditText etEditName = new TextInputEditText(inputLayout.getContext());
        etEditName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        etEditName.setImeOptions(EditorInfo.IME_ACTION_DONE);
        etEditName.setSingleLine(true);
        etEditName.setText(currentName);
        etEditName.setSelection(currentName.length());
        inputLayout.addView(etEditName);
        wrapper.addView(inputLayout);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Player Name")
                .setMessage("Previous match stats will stay linked to both the earlier and new name.")
                .setView(wrapper)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Runnable submit = () -> {
                String newName = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
                if (newName.isEmpty()) {
                    inputLayout.setError("Enter a player name");
                    return;
                }
                if (newName.equals(currentName)) {
                    dialog.dismiss();
                    return;
                }
                SavedPlayersStore.RenameResult result = SavedPlayersStore.renamePlayer(this, currentName, newName);
                if (result == SavedPlayersStore.RenameResult.DUPLICATE) {
                    inputLayout.setError("Player already exists");
                    return;
                }
                if (result == SavedPlayersStore.RenameResult.SUCCESS) {
                    refreshSavedPlayersList();
                    Toast.makeText(this, "Player renamed", Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
            };

            btnSave.setOnClickListener(v -> submit.run());
            etEditName.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    submit.run();
                    return true;
                }
                return false;
            });
        });

        dialog.show();
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private void updateResumeMatchCard() {
        if (cvResumeMatch == null) return;
        LiveMatchStore.Draft draft = LiveMatchStore.loadDraft(this);
        if (draft == null) {
            cvResumeMatch.setOnClickListener(null);
            btnDiscardResumeMatch.setOnClickListener(null);
            cvResumeMatch.setVisibility(View.GONE);
            return;
        }

        String prefix = draft.isSuperOver ? "Super Over • " : "";
        tvResumeMatchTeams.setText(prefix + draft.teamA + " vs " + draft.teamB);
        String battingTeam = draft.isInnings1 ? draft.teamA : draft.teamB;
        int runs = draft.isInnings1 ? draft.scoreA : draft.scoreB;
        int wickets = draft.isInnings1 ? draft.wicketsA : draft.wicketsB;
        int balls = draft.isInnings1 ? draft.ballsA : draft.ballsB;
        String overs = (balls / 6) + "." + (balls % 6);
        String targetInfo = !draft.isInnings1 ? " • Target: " + (draft.scoreA + 1) : "";
        tvResumeMatchScore.setText(battingTeam + ": " + runs + "/" + wickets + " (" + overs + " ov)" + targetInfo);

        cvResumeMatch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ScoringActivity.class);
            intent.putExtra("resumeDraft", true);
            startActivity(intent);
        });

        btnDiscardResumeMatch.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Discard Ongoing Match?")
                .setMessage("Are you sure you want to discard " + draft.teamA + " vs " + draft.teamB + "?")
                .setNegativeButton("Keep", null)
                .setPositiveButton("Discard", (dialog, which) -> {
                    LiveMatchStore.clearDraft(this);
                    updateResumeMatchCard();
                })
                .show());

        cvResumeMatch.setVisibility(View.VISIBLE);
    }

    private void updateLastMatchSummary() {
        new Thread(() -> {
            List<Match> matches = AppDatabase.getDatabase(this).matchDao().getAllMatches();
            if (matches != null && !matches.isEmpty()) {
                Match last = matches.get(0); // Most recent match
                runOnUiThread(() -> {
                    tvLastMatchTeams.setText(last.teamA + " vs " + last.teamB);
                    tvLastMatchWinner.setText("Winner: " + last.winner);
                    cvLastMatch.setOnClickListener(v -> ResultActivity.openMatchDetail(MainActivity.this, last));
                    cvLastMatch.setVisibility(View.VISIBLE);
                });
            } else {
                runOnUiThread(() -> {
                    cvLastMatch.setOnClickListener(null);
                    cvLastMatch.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    private static class PageViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout container;

        PageViewHolder(@NonNull FrameLayout container) {
            super(container);
            this.container = container;
        }
    }
}
