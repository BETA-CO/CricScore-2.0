package com.example.cricscore.dataBase;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Persists reusable player names in SharedPreferences so users can pick them across matches.
 * Also preserves previous name aliases when a player is renamed so match history stats stay linked.
 */
public final class SavedPlayersStore {

    public enum RenameResult {
        SUCCESS,
        INVALID,
        NOT_FOUND,
        DUPLICATE
    }

    private static final String PREFS_NAME = "cricscore_saved_players";
    private static final String KEY_PLAYERS = "players_json";
    private static final String KEY_ALIASES = "player_aliases_json";
    private static final Gson GSON = new Gson();
    private static final Type LIST_TYPE = TypeToken.getParameterized(ArrayList.class, String.class).getType();
    private static final Type ALIAS_MAP_TYPE = TypeToken.getParameterized(
            HashMap.class,
            String.class,
            TypeToken.getParameterized(ArrayList.class, String.class).getType()
    ).getType();

    private SavedPlayersStore() {
    }

    public static List<String> getPlayers(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_PLAYERS, null);
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> players = GSON.fromJson(json, LIST_TYPE);
        return players != null ? new ArrayList<>(players) : new ArrayList<>();
    }

    public static boolean addPlayer(Context context, String name) {
        if (name == null) return false;
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return false;

        List<String> players = getPlayers(context);
        if (containsIgnoreCase(players, trimmed)) {
            return false;
        }
        players.add(trimmed);
        savePlayers(context, players);
        return true;
    }

    public static int addPlayers(Context context, String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return 0;
        }
        List<String> players = getPlayers(context);
        int addedCount = 0;
        String[] parts = rawInput.split(",");
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty() && !containsIgnoreCase(players, trimmed)) {
                players.add(trimmed);
                addedCount++;
            }
        }
        if (addedCount > 0) {
            savePlayers(context, players);
        }
        return addedCount;
    }

    public static void addPlayersList(Context context, List<String> names) {
        if (names == null || names.isEmpty()) return;
        List<String> players = getPlayers(context);
        boolean changed = false;
        for (String name : names) {
            if (name == null) continue;
            String trimmed = name.trim();
            if (!trimmed.isEmpty() && !containsIgnoreCase(players, trimmed)) {
                players.add(trimmed);
                changed = true;
            }
        }
        if (changed) {
            savePlayers(context, players);
        }
    }

    public static RenameResult renamePlayer(Context context, String oldName, String newName) {
        if (oldName == null || newName == null) return RenameResult.INVALID;
        String trimmedOld = oldName.trim();
        String trimmedNew = newName.trim();
        if (trimmedOld.isEmpty() || trimmedNew.isEmpty()) {
            return RenameResult.INVALID;
        }

        List<String> players = getPlayers(context);
        int targetIndex = -1;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).trim().equalsIgnoreCase(trimmedOld)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex < 0) {
            return RenameResult.NOT_FOUND;
        }

        for (int i = 0; i < players.size(); i++) {
            if (i != targetIndex && players.get(i).trim().equalsIgnoreCase(trimmedNew)) {
                return RenameResult.DUPLICATE;
            }
        }

        String actualOldName = players.get(targetIndex).trim();
        String oldKey = normalizeKey(actualOldName);
        String newKey = normalizeKey(trimmedNew);

        Map<String, ArrayList<String>> aliasMap = loadAliasMap(context);
        ArrayList<String> history = new ArrayList<>();
        ArrayList<String> existing = aliasMap.get(oldKey);
        if (existing != null) {
            for (String item : existing) {
                if (item != null && !item.trim().isEmpty()) {
                    addOrUpdateCase(history, item.trim());
                }
            }
        }
        addOrUpdateCase(history, actualOldName);
        addOrUpdateCase(history, trimmedNew);

        if (!oldKey.equals(newKey)) {
            aliasMap.remove(oldKey);
        }
        aliasMap.put(newKey, history);

        players.set(targetIndex, trimmedNew);
        savePlayersAndAliases(context, players, aliasMap);
        return RenameResult.SUCCESS;
    }

    public static List<String> getKnownNamesForPlayer(Context context, String currentName) {
        List<String> result = new ArrayList<>();
        if (currentName == null || currentName.trim().isEmpty()) {
            return result;
        }
        String trimmed = currentName.trim();
        result.add(trimmed);
        Map<String, ArrayList<String>> aliasMap = loadAliasMap(context);
        ArrayList<String> history = aliasMap.get(normalizeKey(trimmed));
        if (history != null) {
            for (String item : history) {
                if (item != null && !item.trim().isEmpty() && !containsIgnoreCase(result, item.trim())) {
                    result.add(item.trim());
                }
            }
        }
        return result;
    }

    public static List<String> getEarlierNamesForPlayer(Context context, String currentName) {
        List<String> earlier = new ArrayList<>();
        if (currentName == null || currentName.trim().isEmpty()) {
            return earlier;
        }
        String trimmed = currentName.trim();
        Map<String, ArrayList<String>> aliasMap = loadAliasMap(context);
        ArrayList<String> history = aliasMap.get(normalizeKey(trimmed));
        if (history != null) {
            for (String item : history) {
                if (item != null) {
                    String candidate = item.trim();
                    if (!candidate.isEmpty()
                            && !candidate.equalsIgnoreCase(trimmed)
                            && !containsIgnoreCase(earlier, candidate)) {
                        earlier.add(candidate);
                    }
                }
            }
        }
        return earlier;
    }

    public static void removePlayer(Context context, String name) {
        if (name == null) return;
        String trimmed = name.trim();
        List<String> players = getPlayers(context);
        boolean removed = false;
        for (int i = players.size() - 1; i >= 0; i--) {
            if (players.get(i).trim().equalsIgnoreCase(trimmed)) {
                players.remove(i);
                removed = true;
            }
        }
        if (removed) {
            Map<String, ArrayList<String>> aliasMap = loadAliasMap(context);
            aliasMap.remove(normalizeKey(trimmed));
            savePlayersAndAliases(context, players, aliasMap);
        }
    }

    private static void addOrUpdateCase(List<String> list, String value) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equalsIgnoreCase(value)) {
                list.set(i, value);
                return;
            }
        }
        list.add(value);
    }

    private static String normalizeKey(String name) {
        return name.trim().toLowerCase(Locale.US);
    }

    private static boolean containsIgnoreCase(List<String> list, String candidate) {
        for (String item : list) {
            if (item.equalsIgnoreCase(candidate)) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, ArrayList<String>> loadAliasMap(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_ALIASES, null);
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, ArrayList<String>> map = GSON.fromJson(json, ALIAS_MAP_TYPE);
        return map != null ? map : new HashMap<>();
    }

    private static void savePlayers(Context context, List<String> players) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_PLAYERS, GSON.toJson(players)).apply();
    }

    private static void savePlayersAndAliases(Context context, List<String> players, Map<String, ArrayList<String>> aliasMap) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_PLAYERS, GSON.toJson(players))
                .putString(KEY_ALIASES, GSON.toJson(aliasMap))
                .apply();
    }
}
