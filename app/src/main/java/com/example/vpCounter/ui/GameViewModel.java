package com.example.vpCounter.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.vpCounter.data.AppDatabase;
import com.example.vpCounter.data.GameTemplate;
import com.example.vpCounter.data.GameTemplateDao;
import com.example.vpCounter.data.TemplateCategory;
import com.example.vpCounter.data.TemplateCategoryDao;
import com.example.vpCounter.data.TemplateWithCategories;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameViewModel extends AndroidViewModel {

    private final GameTemplateDao templateDao;
    private final TemplateCategoryDao categoryDao;

    // ---- Session state (mutable, observed by fragments) ----
    private final MutableLiveData<List<String>> players = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> categories = new MutableLiveData<>(new ArrayList<>());
    // key: "catIdx_playerIdx" → raw string value
    private final MutableLiveData<Map<String, String>> scores = new MutableLiveData<>(new HashMap<>());

    // ---- DB templates ----
    private final LiveData<List<TemplateWithCategories>> templates;

    public GameViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        templateDao = db.templateDao();
        categoryDao = db.categoryDao();
        templates = templateDao.getAllWithCategories();
    }

    // ---- Getters ----

    public LiveData<List<String>> getPlayers() { return players; }
    public LiveData<List<String>> getCategories() { return categories; }
    public LiveData<Map<String, String>> getScores() { return scores; }
    public LiveData<List<TemplateWithCategories>> getTemplates() { return templates; }

    // ---- Player operations ----

    public void addPlayer(String name) {
        List<String> list = new ArrayList<>(safeList(players));
        list.add(name);
        players.setValue(list);
    }

    public void removePlayer(int index) {
        List<String> list = new ArrayList<>(safeList(players));
        if (index < 0 || index >= list.size()) return;
        list.remove(index);
        players.setValue(list);
        // Remove scores for this player
        Map<String, String> s = new HashMap<>(safeMap(scores));
        String suffix = "_" + index;
        s.entrySet().removeIf(e -> e.getKey().endsWith(suffix));
        scores.setValue(s);
    }

    // ---- Category operations ----

    public void addCategory(String name) {
        List<String> list = new ArrayList<>(safeList(categories));
        list.add(name);
        categories.setValue(list);
    }

    public void removeCategory(int index) {
        List<String> list = new ArrayList<>(safeList(categories));
        if (index < 0 || index >= list.size()) return;
        list.remove(index);
        categories.setValue(list);
        // Clear scores since indices shift
        scores.setValue(new HashMap<>());
    }

    // ---- Score operations ----

    public String getScore(int catIdx, int playerIdx) {
        String val = safeMap(scores).get(catIdx + "_" + playerIdx);
        return val != null ? val : "";
    }

    public void setScore(int catIdx, int playerIdx, String value) {
        Map<String, String> s = new HashMap<>(safeMap(scores));
        s.put(catIdx + "_" + playerIdx, value);
        scores.setValue(s);
    }

    public int getTotalScore(int playerIdx) {
        List<String> cats = safeList(categories);
        int total = 0;
        for (int i = 0; i < cats.size(); i++) {
            String val = safeMap(scores).get(i + "_" + playerIdx);
            if (val != null && !val.isEmpty()) {
                try { total += Integer.parseInt(val); } catch (NumberFormatException ignored) {}
            }
        }
        return total;
    }

    // Returns players sorted by score descending: [playerName, totalScore]
    public List<int[]> getRankedPlayerIndices() {
        List<String> p = safeList(players);
        List<int[]> result = new ArrayList<>();
        for (int i = 0; i < p.size(); i++) {
            result.add(new int[]{i, getTotalScore(i)});
        }
        result.sort((a, b) -> b[1] - a[1]);
        return result;
    }

    // ---- Reset ----

    public void resetSession() {
        players.setValue(new ArrayList<>());
        categories.setValue(new ArrayList<>());
        scores.setValue(new HashMap<>());
    }

    // ---- Template operations ----

    public void loadTemplate(TemplateWithCategories twc) {
        List<TemplateCategory> sorted = new ArrayList<>(twc.categories);
        sorted.sort(Comparator.comparingInt(c -> c.position));
        List<String> cats = new ArrayList<>();
        for (TemplateCategory c : sorted) cats.add(c.name);
        categories.setValue(cats);
        scores.setValue(new HashMap<>());
    }

    public void saveTemplate(String name) {
        List<String> cats = safeList(categories);
        AppDatabase.dbExecutor.execute(() -> {
            long templateId = templateDao.insert(new GameTemplate(name.trim()));
            List<TemplateCategory> catEntities = new ArrayList<>();
            for (int i = 0; i < cats.size(); i++) {
                catEntities.add(new TemplateCategory(templateId, cats.get(i), i));
            }
            categoryDao.insertAll(catEntities);
        });
    }

    public void deleteTemplate(GameTemplate template) {
        AppDatabase.dbExecutor.execute(() -> {
            categoryDao.deleteByTemplateId(template.id);
            templateDao.deleteById(template.id);
        });
    }

    // ---- Helpers ----

    private List<String> safeList(MutableLiveData<List<String>> ld) {
        List<String> v = ld.getValue();
        return v != null ? v : Collections.emptyList();
    }

    private Map<String, String> safeMap(MutableLiveData<Map<String, String>> ld) {
        Map<String, String> v = ld.getValue();
        return v != null ? v : Collections.emptyMap();
    }
}
