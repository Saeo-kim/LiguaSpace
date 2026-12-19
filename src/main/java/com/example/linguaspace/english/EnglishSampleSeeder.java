package com.example.linguaspace.english;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Starter word for a fresh install: the word list is empty on first run, so one
 * example word with a fitted "core meaning" (뿌리 뜻) is inserted to show what the
 * field is for. Words the user adds later are their own; nothing is inserted once
 * the list has any word in it.
 */
@Component
public class EnglishSampleSeeder implements ApplicationRunner {

    private final EnglishWordRepository words;
    private final boolean enabled;

    public EnglishSampleSeeder(EnglishWordRepository words,
                               @Value("${lingua.seed-sample-words:true}") boolean enabled) {
        this.words = words;
        this.enabled = enabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled || words.count() > 0) return;

        words.save(new EnglishWord(
                "apply",
                "uh-PLY",
                "지원하다 · 적용하다 · 바르다",
                "갖다 대다 (fold toward)",
                "She applied for a job at the lab, and the same rule applies to all of us.",
                "그녀는 그 연구소에 지원했고, 같은 규칙이 우리 모두에게 적용된다.",
                "뿌리 뜻은 '갖다 대다'. 무엇에 대는지가 뜻을 가른다 — apply for a job(자리·기회에 대다) 지원하다, "
                        + "apply the rules to it(규칙을 상황에 대다) 적용하다, apply the cream(크림을 피부에 대다) 바르다.",
                "뿌리 뜻"));
    }
}
