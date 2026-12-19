package src.appname.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FrontPublicApiControllerTest {

    private static final String TIME = "\\d{2}:\\d{2}:\\d{2}";

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FrontPublicApiController()).build();
    }

    @Test
    void healthCheckLocal_passing_returnsOkWithLocalMessage() throws Exception {
        mockMvc.perform(get("/public/healthcheck/local"))
                .andExpect(status().isOk())
                .andExpect(content().string(matchesPattern("test healthChecked local " + TIME)));
    }

    @Test
    void healthCheckVps_passing_returnsOkWithVpsMessage() throws Exception {
        mockMvc.perform(get("/public/healthcheck/vps"))
                .andExpect(status().isOk())
                .andExpect(content().string(matchesPattern("test healthChecked vps " + TIME)));
    }
}