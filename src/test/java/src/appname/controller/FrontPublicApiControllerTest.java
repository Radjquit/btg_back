package src.appname.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.startsWith;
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

    // ---------- healthCheckLocal ----------

    @Test
    void healthCheckLocal_passing_returnsOkWithLocalMessage() throws Exception {
        mockMvc.perform(get("/public/healthcheck/local"))
                .andExpect(status().isOk())
                .andExpect(content().string(matchesPattern("test healthChecked local " + TIME)));
    }

    @Test
    void healthCheckLocal_failing_expectsVpsMessage() throws Exception {
        // Deliberately wrong: the local endpoint never returns the "vps" message
        mockMvc.perform(get("/public/healthcheck/local"))
                .andExpect(status().isOk())
                .andExpect(content().string(startsWith("test healthChecked vps")));
    }

    // ---------- healthCheckVps ----------

    @Test
    void healthCheckVps_passing_returnsOkWithVpsMessage() throws Exception {
        mockMvc.perform(get("/public/healthcheck/vps"))
                .andExpect(status().isOk())
                .andExpect(content().string(matchesPattern("test healthChecked vps " + TIME)));
    }

    @Test
    void healthCheckVps_failing_expectsLocalMessage() throws Exception {
        // Deliberately wrong: the vps endpoint never returns the "local" message
        mockMvc.perform(get("/public/healthcheck/vps"))
                .andExpect(status().isOk())
                .andExpect(content().string(startsWith("test healthChecked local")));
    }
}