package com.example.linguaspace.words;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WordPackControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void pageRenders() throws Exception {
        mvc.perform(get("/word-packs"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("헷갈리는 단어 팩")));
    }

    @Test
    void listReturnsThePackSummary() throws Exception {
        mvc.perform(get("/api/word-packs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("stress-pairs"))
                .andExpect(jsonPath("$[0].cardCount").value(8))
                .andExpect(jsonPath("$[0].quizCount").value(5));
    }

    @Test
    void onePackReturnsCards() throws Exception {
        mvc.perform(get("/api/word-packs/stress-pairs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cards[0].variants.length()").value(2))
                .andExpect(jsonPath("$.quiz.length()").value(5));
    }

    @Test
    void unknownPackIs404() throws Exception {
        mvc.perform(get("/api/word-packs/nope"))
                .andExpect(status().isNotFound());
    }
}
