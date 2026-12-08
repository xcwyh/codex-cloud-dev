package dev.xcwyh.lab.research;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NoteFlowIT {
    @Autowired MockMvc http;
    @Autowired JdbcTemplate jdbc;

    @Test
    void createsAndReadsOnlyVisibleNotes() throws Exception {
        http.perform(post("/api/notes").contentType(APPLICATION_JSON)
                .content("{\"title\":\"  首次实验  \"}"))
                .andExpect(status().isCreated());
        jdbc.update("INSERT INTO experiment_note (title, del_flag) VALUES (?, 1)", "隐藏记录");
        http.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("首次实验"))
                .andExpect(jsonPath("$[0].createTime").isString());
    }

    @Test
    void rejectsBlankTitles() throws Exception {
        http.perform(post("/api/notes").contentType(APPLICATION_JSON)
                .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }
}
