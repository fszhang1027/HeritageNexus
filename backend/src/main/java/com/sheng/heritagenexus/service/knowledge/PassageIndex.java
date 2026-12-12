package com.sheng.heritagenexus.service.knowledge;

import org.jsoup.Jsoup;

import java.util.*;
import java.util.regex.Pattern;

/** 按中文双字词和英文单词构建稀疏 TF-IDF 向量，以余弦相似度检索。 */
final class PassageIndex {
    private static final Pattern TERMS = Pattern.compile("(?=([\\p{IsHan}]{2}))|[a-z0-9]+");
    private static final int WINDOW = 360, OVERLAP = 60;
    private record Passage(Source source, Map<String, Double> vector) {}
    private record Hit(Source source, double score) {}
    private final List<Passage> passages;
    private final Map<String, Double> idf = new HashMap<>();

    static String clean(String html) {
        return html == null ? "" : Jsoup.parse(html).text().strip();
    }

    static void add(List<Source> sources, String kind, int id, String title, String introduction, String content) {
        String heading = clean(title);
        if (heading.isBlank()) return;
        String text = (clean(introduction) + " " + clean(content)).strip();
        for (int start = 0; ; start += WINDOW - OVERLAP) {
            int end = Math.min(start + WINDOW, text.length());
            sources.add(new Source(kind, id, heading, text.substring(start, end)));
            if (end == text.length()) break;
        }
    }

    PassageIndex(List<Source> sources) {
        List<Passage> rows = new ArrayList<>();
        for (Source source : sources) {
            var counts = terms(source.excerpt());
            terms(source.title()).forEach((term, count) -> counts.merge(term, count * 6, Double::sum));
            counts.keySet().forEach(term -> idf.merge(term, 1.0, Double::sum));
            rows.add(new Passage(source, counts));
        }
        idf.replaceAll((key, count) -> 1 + Math.log((rows.size() + 1) / (1 + count)));
        rows.forEach(row -> normalize(row.vector()));
        passages = List.copyOf(rows);
    }

    private static Map<String, Double> terms(String text) {
        Map<String, Double> counts = new HashMap<>();
        var matcher = TERMS.matcher(text.toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String term = matcher.group(1) == null ? matcher.group() : matcher.group(1);
            counts.merge(term, 1.0, Double::sum);
        }
        return counts;
    }

    private void normalize(Map<String, Double> vector) {
        vector.replaceAll((key, count) -> (1 + Math.log(count)) * idf.get(key));
        double length = Math.sqrt(vector.values().stream().mapToDouble(x -> x * x).sum());
        if (length > 0) vector.replaceAll((key, weight) -> weight / length);
    }

    List<Source> search(String question, int limit) {
        var query = terms(question);
        query.keySet().retainAll(idf.keySet());
        if (query.isEmpty()) return List.of();
        normalize(query);
        Map<String, Hit> best = new LinkedHashMap<>();
        for (Passage passage : passages) {
            Source source = passage.source();
            double score = 0;
            for (var term : query.entrySet()) {
                score += term.getValue() * passage.vector().getOrDefault(term.getKey(), 0.0);
            }
            if (score == 0) continue;
            if (question.contains(source.title())) score += 0.5;
            if (score < 0.035) continue;
            best.merge(source.kind() + source.id(), new Hit(source, score),
                    (a, b) -> a.score() >= b.score() ? a : b);
        }
        return best.values().stream().sorted(Comparator.comparingDouble(Hit::score).reversed())
                .limit(limit).map(Hit::source).toList();
    }
}
