package com.example.linguaspace.english;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 단어의 뿌리 뜻(core)은 선택 항목 — 적어 보낸 단어는 그대로 돌아오고,
 * 적지 않은 단어도 저장을 막지 않는다.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EnglishWordCoreTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void savingAWordKeepsItsCoreMeaning() throws Exception {
        mvc.perform(post("/api/english/words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"word":"apply","pronunciation":"uh-PLY","meaning":"지원하다 · 적용하다 · 바르다",
                                 "core":"갖다 대다 (fold toward)",
                                 "example":"She applied for a job at the lab.",
                                 "exampleTranslation":"그녀는 그 연구소에 지원했다.",
                                 "note":"apply for = 지원, apply A to B = 적용","category":"뿌리 뜻"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.word").value("apply"))
                .andExpect(jsonPath("$.core").value("갖다 대다 (fold toward)"));
    }

    @Test
    void aWordWithoutCoreStillSaves() throws Exception {
        mvc.perform(post("/api/english/words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"word\":\"deadline\",\"meaning\":\"마감 기한\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.word").value("deadline"));
    }
}
