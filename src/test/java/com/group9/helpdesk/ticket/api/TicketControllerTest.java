package com.group9.helpdesk.ticket.api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TicketController.class)
@Import({FixedClockTestConfig.class, StubTicketServiceConfig.class})
@WithMockUser
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void blankTitleIsRejectedWith400AndFieldName() throws Exception {
        // Given
        String body = """
                {"title": "", "description": "Projector in B-204 does not turn on",
                 "category": "Hardware", "contactInfo": "ayse@example.com"}
                """;

        // When / Then
        mockMvc.perform(post("/api/tickets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void blankDescriptionIsRejectedWith400AndFieldName() throws Exception {
        // Given
        String body = """
                {"title": "Projector broken", "description": "",
                 "category": "Hardware", "contactInfo": "ayse@example.com"}
                """;

        // When / Then
        mockMvc.perform(post("/api/tickets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void blankCategoryIsRejectedWith400AndFieldName() throws Exception {
        // Given
        String body = """
                {"title": "Projector broken", "description": "Projector in B-204 does not turn on",
                 "category": "", "contactInfo": "ayse@example.com"}
                """;

        // When / Then
        mockMvc.perform(post("/api/tickets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category").exists());
    }

    @Test
    void blankContactInfoIsRejectedWith400AndFieldName() throws Exception {
        // Given
        String body = """
                {"title": "Projector broken", "description": "Projector in B-204 does not turn on",
                 "category": "Hardware", "contactInfo": ""}
                """;

        // When / Then
        mockMvc.perform(post("/api/tickets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.contactInfo").exists());
    }

    @Test
    void twoBlankFieldsAreBothNamedIn400() throws Exception {
        // Given
        String body = """
                {"title": "", "description": "Projector in B-204 does not turn on",
                 "category": "", "contactInfo": "ayse@example.com"}
                """;

        // When / Then
        mockMvc.perform(post("/api/tickets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.category").exists());
    }

    @Test
    void validTicketIsCreatedWith201StatusNewAndCreationTimeFromClock() throws Exception {
        // Given
        String body = """
                {"title": "Projector broken", "description": "Projector in B-204 does not turn on",
                 "category": "Hardware", "contactInfo": "ayse@example.com"}
                """;

        // When / Then
        mockMvc.perform(post("/api/tickets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Projector broken"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-10T10:00:00Z"));
    }

    @Test
    void invalidRequestIsReturnedAsProblemDetail() throws Exception {
        // Given
        String body = """
                {"title": "", "description": "Projector in B-204 does not turn on",
                 "category": "Hardware", "contactInfo": "ayse@example.com"}
                """;

        // When / Then
        mockMvc.perform(post("/api/tickets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors.title").exists());
    }
}
