package com.example.linguaspace.words;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The word packs are plain data, so the important guarantees are about the data itself:
 * every card contrasts at least two readings and every quiz answer points at a real option.
 */
class WordPackServiceTest {

    private final WordPackService service = new WordPackService(JsonMapper.builder().build());

    @Test
    void loadsTheFirstPack() {
        assertThat(service.count()).isGreaterThanOrEqualTo(1);
        assertThat(service.find("stress-pairs")).isPresent();
        assertThat(service.find("no-such-pack")).isEmpty();
    }

    @Test
    void summariesCarryCardAndQuizCounts() {
        List<WordPack.Summary> summaries = service.summaries();

        assertThat(summaries).isNotEmpty();
        WordPack.Summary first = summaries.get(0);
        assertThat(first.id()).isEqualTo("stress-pairs");
        assertThat(first.cardCount()).isEqualTo(8);
        assertThat(first.quizCount()).isEqualTo(5);
        assertThat(first.name()).isNotBlank();
    }

    @Test
    void everyCardContrastsAtLeastTwoReadings() {
        WordPack pack = service.find("stress-pairs").orElseThrow();

        assertThat(pack.cards()).hasSize(8);
        for (WordPack.WordCard card : pack.cards()) {
            assertThat(card.variants()).hasSizeGreaterThanOrEqualTo(2);
            for (WordPack.WordVariant variant : card.variants()) {
                assertThat(variant.spelling()).isNotBlank();
                assertThat(variant.ipa()).startsWith("/");
                assertThat(variant.meaning()).isNotBlank();
                assertThat(variant.example()).isNotBlank();
                assertThat(variant.exampleKo()).isNotBlank();
            }
        }
    }

    @Test
    void everyQuizAnswerPointsAtARealOption() {
        WordPack pack = service.find("stress-pairs").orElseThrow();

        assertThat(pack.quiz()).hasSize(5);
        for (WordPack.QuizItem item : pack.quiz()) {
            assertThat(item.sentence()).contains("___");
            assertThat(item.options()).hasSizeGreaterThanOrEqualTo(2);
            assertThat(item.answer()).isBetween(0, item.options().size() - 1);
            assertThat(item.explanation()).isNotBlank();
        }
    }

    @Test
    void missingResourceFailsLoudly() {
        assertThatThrownBy(() -> new WordPackService(JsonMapper.builder().build(), "data/nope.json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("data/nope.json");
    }
}
