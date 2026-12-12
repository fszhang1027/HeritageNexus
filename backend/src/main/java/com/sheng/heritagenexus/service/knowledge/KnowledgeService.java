package com.sheng.heritagenexus.service.knowledge;

import com.sheng.heritagenexus.mapper.KnowledgeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class KnowledgeService {
    private static final Pattern ACTIVITY = Pattern.compile("活动|报名|参加|体验课|工作坊");
    private static final Pattern FILLER = Pattern.compile(
            "请问|有没有|能不能|可以|帮我|我想|我能|推荐|哪些|一下|一些|如何|什么|最近|近期|现在|目前|当前|"
            + "平台|学习|了解|介绍|相关|关于|非遗|报名中|活动|报名|参加|体验课|工作坊|体验|还有|可供|正在|开放|"
            + "[的了呢吗呀啊有在么可我想能请给和]|[\\p{P}\\s]+");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final KnowledgeMapper mapper;
    private PassageIndex index;
    private long refreshed;

    public synchronized void invalidate() {
        index = null;
    }

    private synchronized PassageIndex library() {
        if (index == null || System.nanoTime() - refreshed > TimeUnit.MINUTES.toNanos(2)) {
            List<Source> rows = new ArrayList<>();
            mapper.heritage().forEach(h -> PassageIndex.add(rows, "heritage", h.getId(), h.getName(),
                    h.getIntroduce(), h.getContent()));
            mapper.news().forEach(n -> PassageIndex.add(rows, "news", n.getId(), n.getTitle(),
                    n.getIntroduce(), n.getContent()));
            index = new PassageIndex(rows);
            refreshed = System.nanoTime();
        }
        return index;
    }

    public record Evidence(List<Source> sources, boolean activityQuery) {
        public boolean noMatchingActivity() {
            return activityQuery && sources.stream().noneMatch(s -> "activity".equals(s.kind()));
        }
    }

    public Evidence retrieve(String question) {
        boolean activity = ACTIVITY.matcher(question).find();
        String topic = FILLER.matcher(question).replaceAll(" ");
        List<Source> results = new ArrayList<>();
        if (activity) {
            List<Source> upcoming = new ArrayList<>();
            for (var row : mapper.openActivities(LocalDateTime.now())) {
                String date = "报名中，活动时间 " + DATE.format(row.getStartTime()) + " 至 " + DATE.format(row.getEndTime());
                String text = PassageIndex.clean(row.getIntroduce()) + " " + PassageIndex.clean(row.getContent());
                upcoming.add(new Source("activity", row.getId(), PassageIndex.clean(row.getName()),
                        date + "。" + text.substring(0, Math.min(text.length(), 260))));
            }
            results.addAll(topic.strip().length() < 2 ? upcoming.stream().limit(3).toList()
                    : new PassageIndex(upcoming).search(topic, 3));
        }
        if (!topic.isBlank() || !activity) {
            results.addAll(library().search(topic.isBlank() ? question : topic, 4 - results.size()));
        }
        return new Evidence(List.copyOf(results), activity);
    }
}
