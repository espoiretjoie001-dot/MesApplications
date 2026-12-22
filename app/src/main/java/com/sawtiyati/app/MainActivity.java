package com.sawtiyati.app;

import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;

public class Sources {
    public static class Item {
        public String title = "", url = "", logo = "", sub = "", source = "";
        Item(String title, String url, String logo, String sub, String source) {
            this.title = title; this.url = url;
            this.logo = logo == null ? "" : logo;
            this.sub = sub == null ? "" : sub;
            this.source = source;
        }
    }

    static String fetch(String url) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setConnectTimeout(12000);
        con.setReadTimeout(12000);
        con.setRequestProperty("User-Agent", "Sawtiyati/1.0");
        BufferedReader br = new BufferedReader(
            new InputStreamReader(con.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }
    static String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); }
        catch (Exception e) { return s; }
    }

    public static List<Item> radio(String cc) {
        ArrayList<Item> out = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        if (cc.equals("MA") || cc.isEmpty()) {
            String[][] ma = {
                {"Hit Radio", "https://hitradio-maroc.ice.infomaniak.ch/hitradio-maroc-128.mp3"},
                {"Radio Mars", "https://radiomars.ice.infomaniak.ch/radiomars-128.mp3"},
                {"Aswat", "https://aswat.ice.infomaniak.ch/aswat-high.mp3"},
                {"Medi 1", "https://streaming.medi1.com/medi1"},
                {"Chada FM", "https://chadafm.ice.infomaniak.ch/chadafm-128.mp3"},
                {"MFM Radio", "https://mfm.ice.infomaniak.ch/mfm-128.mp3"}
            };
            for (String[] s : ma)
                if (seen.add(s[0].toLowerCase()))
                    out.add(new Item(s[0], s[1], "", "MA", "Direct"));
        }
        String[] mirrors = {"de1", "de2", "nl1", "at1"};
        for (String m : mirrors) {
            try {
                String url = cc.isEmpty()
                    ? "https://" + m + ".api.radio-browser.info/json/stations/topvote/80"
                    : "https://" + m + ".api.radio-browser.info/json/stations/"
                      + "bycountrycodeexact/" + cc
                      + "?order=votes&reverse=true&hidebroken=true&limit=80";
                JSONArray a = new JSONArray(fetch(url));
                for (int i = 0; i < a.length(); i++) {
                    JSONObject s = a.getJSONObject(i);
                    String name = s.optString("name", "").trim();
                    String stream = s.optString("url_resolved", "");
                    if (!name.isEmpty() && !stream.isEmpty()
                            && seen.add(name.toLowerCase()))
                        out.add(new Item(name, stream, s.optString("favicon", ""),
                            s.optString("tags", ""), "Radio Browser"));
                }
                if (!out.isEmpty()) break;
            } catch (Exception ignored) {}
        }
        if (cc.isEmpty() || cc.equals("US")) {
            try {
                JSONArray ch = new JSONObject(fetch("https://somafm.com/channels.json"))
                    .getJSONArray("channels");
                for (int i = 0; i < ch.length(); i++) {
                    JSONObject c = ch.getJSONObject(i);
                    String name = "SomaFM " + c.optString("title", "");
                    String stream = "https://ice1.somafm.com/"
                        + c.optString("id", "") + "-128-mp3";
                    if (seen.add(name.toLowerCase()))
                        out.add(new Item(name, stream, c.optString("image", ""),
                            c.optString("genre", ""), "SomaFM"));
                }
            } catch (Exception ignored) {}
        }
        return out;
    }

    public static List<Item> freeLibrary(String q) {
        ArrayList<Item> out = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        try {
            String url = "https://archive.org/advancedsearch.php?q="
                + enc("(" + q + ") AND mediatype:audio")
                + "&fl[]=identifier&fl[]=title&rows=20&output=json";
            JSONArray docs = new JSONObject(fetch(url))
                .getJSONObject("response").getJSONArray("docs");
            for (int i = 0; i < docs.length() && out.size() < 15; i++) {
                JSONObject d = docs.getJSONObject(i);
                String id = d.getString("identifier");
                String title = d.optString("title", id);
                String file = archiveFile(id);
                if (file != null && seen.add(title.toLowerCase()))
                    out.add(new Item(title, file,
                        "https://archive.org/services/img/" + id, "", "Archive.org"));
            }
        } catch (Exception ignored) {}
        try {
            String url = "https://api.openverse.org/v1/audio/?q=" + enc(q)
                + "&page_size=20&license_type=all";
            JSONArray r = new JSONObject(fetch(url)).getJSONArray("results");
            for (int i = 0; i < r.length(); i++) {
                JSONObject a = r.getJSONObject(i);
                String title = a.optString("title", "").trim();
                String stream = a.optString("url", "");
                if (!title.isEmpty() && !stream.isEmpty()
                        && seen.add(title.toLowerCase()))
                    out.add(new Item(title, stream, "",
                        a.optString("creator", ""), "Openverse"));
            }
        } catch (Exception ignored) {}
        try {
            String url = "https://librivox.org/api/feed/audiobooks/?title="
                + enc("^" + q) + "&format=json&limit=20";
            JSONArray books = new JSONObject(fetch(url)).optJSONArray("books");
            if (books != null) for (int i = 0; i < books.length(); i++) {
                JSONObject b = books.getJSONObject(i);
                String title = b.optString("title", "").trim();
                String rss = b.optString("url_rss", "");
                String file = librivoxFile(rss);
                if (!title.isEmpty() && file != null
                        && seen.add(title.toLowerCase()))
                    out.add(new Item(title, file, "", "LibriVox", "LibriVox"));
            }
        } catch (Exception ignored) {}
        return out;
    }
    static String archiveFile(String id) {
        try {
            JSONArray files = new JSONObject(
                fetch("https://archive.org/metadata/" + id)).getJSONArray("files");
            String[] exts = {".mp3", ".m4a", ".ogg", ".opus", ".wav", ".flac"};
            for (String ext : exts)
                for (int i = 0; i < files.length(); i++) {
                    String name = files.getJSONObject(i).getString("name");
                    if (name.toLowerCase().endsWith(ext))
                        return "https://archive.org/download/" + id + "/"
                            + enc(name).replace("+", "%20");
                }
        } catch (Exception ignored) {}
        return null;
    }
    static String librivoxFile(String rss) {
        if (rss == null || rss.isEmpty()) return null;
        try {
            String xml = fetch(rss);
            int i = xml.indexOf("url=\"");
            if (i < 0) return null;
            int j = xml.indexOf('"', i + 5);
            return j > i ? xml.substring(i + 5, j) : null;
        } catch (Exception e) { return null; }
    }
}
