package com.sawtiyati.app;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Sources {
    public static class Item {
        public String title, sub, url, logo, source;
        public Item(String t, String s, String u, String l, String src) {
            title = t == null ? "" : t.trim();
            sub = s == null ? "" : s.trim();
            url = u == null ? "" : u.trim();
            logo = l == null ? "" : l.trim();
            source = src;
        }
    }

    static String fetch(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "Sawtiyati/1.0");
        BufferedReader r = new BufferedReader(
            new InputStreamReader(c.getInputStream(), "UTF-8"));
        StringBuilder b = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) b.append(line).append("\n");
        r.close();
        return b.toString();
    }

    static String enc(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    public static String norm(String s) {
        if (s == null) return "";
        s = Normalizer.normalize(s, Normalizer.Form.NFKD)
            .replaceAll("[\\u064B-\\u0652\\u0670\\u0640]", "")
            .replace('إ', 'ا').replace('أ', 'ا').replace('آ', 'ا')
            .replace('ة', 'ه').replace('ى', 'ي')
            .replace('ؤ', 'و').replace('ئ', 'ي')
            .toLowerCase().trim();
        return s.replaceAll("[^\\p{L}\\p{N} ]", " ")
                .replaceAll(" +", " ").trim();
    }

    static String playable(String url) {
        if (url == null) return "";
        String u = url.trim();
        String low = u.toLowerCase();
        if (!low.startsWith("http")) return "";
        if (low.contains(".m3u8")) return "";
        if (low.endsWith(".pls") || low.contains(".pls?")
                || low.endsWith(".m3u") || low.contains(".m3u?")) {
            try {
                for (String line : fetch(u).split("\n")) {
                    line = line.trim();
                    int eq = line.indexOf('=');
                    if (eq > 0 && line.substring(0, eq).toLowerCase()
                            .startsWith("file"))
                        line = line.substring(eq + 1).trim();
                    if (line.toLowerCase().startsWith("http")
                            && !line.toLowerCase().contains(".m3u8"))
                        return line;
                }
            } catch (Exception ignored) {}
            return "";
        }
        return u;
    }

    static void add(List<Item> out, Set<String> seen, Item it) {
        if (it.url.isEmpty() || it.title.isEmpty()) return;
        if (seen.add(norm(it.title))) out.add(it);
    }

    static void addRadio(List<Item> out, Set<String> seen, Item it) {
        it.url = playable(it.url);
        add(out, seen, it);
    }

    static void radioBrowser(List<Item> out, Set<String> seen, String query) {
        try {
            JSONArray a = new JSONArray(fetch(
                "https://de1.api.radio-browser.info/json/stations/search?"
                + query + "&hidebroken=true&lastcheckok=1"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject s = a.getJSONObject(i);
                if (s.optInt("hls", 0) == 1) continue;
                String codec = s.optString("codec").toUpperCase();
                if (!codec.equals("MP3") && !codec.equals("AAC")
                        && !codec.equals("AAC+") && !codec.isEmpty())
                    continue;
                addRadio(out, seen, new Item(s.optString("name"), "",
                    s.optString("url_resolved"),
                    s.optString("favicon"), "Radio Browser"));
            }
        } catch (Exception ignored) {}
    }

    public static List<Item> radio(String cc) {
        List<Item> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        if (cc.equals("MA")) {
            for (String key : new String[]{"assadiss", "mohammed"}) {
                radioBrowser(out, seen,
                    "name=" + key + "&countrycode=MA&limit=10");
            }
        }
        radioBrowser(out, seen, "countrycode=" + cc
            + "&order=clickcount&reverse=true&limit=80");
        try {
            JSONObject o = new JSONObject(fetch(
                "https://www.onlineradios.app/api/v1/stations?country="
                + cc.toLowerCase() + "&hls=false&limit=60"));
            JSONArray a = o.getJSONArray("stations");
            for (int i = 0; i < a.length(); i++) {
                JSONObject s = a.getJSONObject(i);
                addRadio(out, seen, new Item(s.optString("name"), "",
                    s.optString("stream_url"), s.optString("logo_url"),
                    "Online Radios"));
            }
        } catch (Exception ignored) {}
        return out;
    }

    public static List<Item> freeLibrary(String q) {
        List<Item> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String nq = norm(q);
        try {
            JSONObject o = new JSONObject(fetch(
                "https://api.audius.co/v1/tracks/search?query=" + enc(q)
                + "&limit=25&app_name=Sawtiyati"));
            JSONArray a = o.getJSONArray("data");
            for (int i = 0; i < a.length(); i++) {
                JSONObject t = a.getJSONObject(i);
                if (!t.optBoolean("is_streamable", true)) continue;
                String art = "";
                JSONObject aw = t.optJSONObject("artwork");
                if (aw != null) art = aw.optString("480x480");
                add(out, seen, new Item(t.optString("title"),
                    t.getJSONObject("user").optString("name"),
                    "https://api.audius.co/v1/tracks/" + t.optString("id")
                        + "/stream?app_name=Sawtiyati", art, "Audius"));
            }
        } catch (Exception ignored) {}
        try {
            JSONObject o = new JSONObject(fetch(
                "https://api.openverse.org/v1/audio/?q=" + enc(q)
                + "&category=music&source=jamendo,wikimedia_audio&page_size=20"));
            JSONArray a = o.getJSONArray("results");
            for (int i = 0; i < a.length(); i++) {
                JSONObject t = a.getJSONObject(i);
                String src = t.optString("source").equals("jamendo")
                    ? "Jamendo" : "Wikimedia";
                add(out, seen, new Item(t.optString("title"),
                    t.optString("creator"), t.optString("url"), "", src));
            }
        } catch (Exception ignored) {}
        try {
            JSONArray a = new JSONArray(fetch(
                "https://ccmixter.org/api/query?datasource=uploads&f=json&limit=15&search="
                + enc(q)));
            for (int i = 0; i < a.length(); i++) {
                JSONObject t = a.getJSONObject(i);
                JSONArray files = t.optJSONArray("files");
                if (files == null) continue;
                for (int j = 0; j < files.length(); j++) {
                    String u = files.getJSONObject(j).optString("download_url");
                    if (u.toLowerCase().endsWith(".mp3")) {
                        add(out, seen, new Item(t.optString("upload_name"),
                            t.optString("user_name"), u, "", "ccMixter"));
                        break;
                    }
                }
            }
        } catch (Exception ignored) {}
        try {
            String query = "(title:(" + q + ") OR creator:(" + q
                + ")) AND mediatype:audio";
            JSONObject o = new JSONObject(fetch(
                "https://archive.org/advancedsearch.php?q=" + enc(query)
                + "&fl[]=identifier&fl[]=title&fl[]=creator&rows=15&output=json"));
            JSONArray docs = o.getJSONObject("response").getJSONArray("docs");
            for (int i = 0; i < docs.length(); i++) {
                JSONObject d = docs.getJSONObject(i);
                String id = d.optString("identifier");
                String mp3 = firstMp3(id);
                if (mp3 != null) add(out, seen, new Item(
                    d.optString("title", id), d.optString("creator"), mp3,
                    "https://archive.org/services/img/" + id,
                    "Internet Archive"));
            }
        } catch (Exception ignored) {}
        Collections.sort(out, (x, y) -> {
            int sx = norm(x.title).contains(nq) ? 0 : 1;
            int sy = norm(y.title).contains(nq) ? 0 : 1;
            return sx - sy;
        });
        return out;
    }

    static String firstMp3(String id) {
        try {
            JSONObject o = new JSONObject(fetch(
                "https://archive.org/metadata/" + id));
            JSONArray files = o.optJSONArray("files");
            if (files == null) return null;
            for (int i = 0; i < files.length(); i++) {
                String name = files.getJSONObject(i).optString("name");
                if (name.toLowerCase().endsWith(".mp3")) {
                    return "https://archive.org/download/" + id + "/"
                        + URLEncoder.encode(name, "UTF-8").replace("+", "%20");
                }
            }
        } catch (Exception ignored) {}
        return null;
    }
}
