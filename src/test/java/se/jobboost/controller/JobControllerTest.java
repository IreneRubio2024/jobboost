package se.jobboost.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.jobboost.dto.JobAdDto;
import se.jobboost.service.JobService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobService jobService;

    @Test
    void returnsJobsAsJson() throws Exception {
        when(jobService.search("java", 20, null)).thenReturn(List.of(
                new JobAdDto("1", "Javautvecklare", "Exempel AB", "Stockholm", "2026-12-03", "https://example.com")));

        mockMvc.perform(get("/api/jobs").param("q", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Javautvecklare"))
                .andExpect(jsonPath("$[0].company").value("Exempel AB"));
    }
}
