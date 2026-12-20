package com.protectyou.claims.api;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ClaimsApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listsSeededCaseloadForAdjuster() throws Exception {
        mockMvc.perform(get("/api/v1/claims").header("X-Adjuster-Id", "adj-uk-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.items[0].claimNumber").exists());
    }

    @Test
    void rejectsMissingAdjuster() throws Exception {
        mockMvc.perform(get("/api/v1/claims"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("MISSING_ADJUSTER"));
    }

    @Test
    void returnsClaimDetailWithEtagAndClaimant() throws Exception {
        mockMvc.perform(get("/api/v1/claims/clm-1001").header("X-Adjuster-Id", "adj-uk-1"))
                .andExpect(status().isOk())
                .andExpect(header().exists("ETag"))
                .andExpect(jsonPath("$.claimant.name").value("Hannah Cole"))
                .andExpect(jsonPath("$.policy.policyNumber").exists())
                .andExpect(jsonPath("$.allowedTransitions", hasItem("ADDITIONAL_INFO_REQUIRED")));
    }

    @Test
    void returnsNotFoundForUnknownClaim() throws Exception {
        mockMvc.perform(get("/api/v1/claims/missing").header("X-Adjuster-Id", "adj-uk-1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CLAIM_NOT_FOUND"));
    }

    @Test
    void transitionsStatusAndRejectsStaleVersion() throws Exception {
        MvcResult detail = mockMvc.perform(get("/api/v1/claims/clm-1003").header("X-Adjuster-Id", "adj-uk-1"))
                .andExpect(status().isOk())
                .andReturn();
        String etag = detail.getResponse().getHeader("ETag");

        mockMvc.perform(post("/api/v1/claims/clm-1003/transitions")
                        .header("X-Adjuster-Id", "adj-uk-1")
                        .header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toStatus\":\"UNDER_REVIEW\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(post("/api/v1/claims/clm-1003/transitions")
                        .header("X-Adjuster-Id", "adj-uk-1")
                        .header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toStatus\":\"APPROVED\",\"reason\":\"ok\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VERSION_CONFLICT"))
                .andExpect(jsonPath("$.currentVersion").exists());
    }

    @Test
    void rejectsIllegalTransitionAndMissingRejectReason() throws Exception {
        String etag = etag("clm-1008", "adj-fr-1");
        mockMvc.perform(post("/api/v1/claims/clm-1008/transitions")
                        .header("X-Adjuster-Id", "adj-fr-1")
                        .header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toStatus\":\"SETTLED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ILLEGAL_TRANSITION"));

        String reviewEtag = etag("clm-1001", "adj-uk-1");
        mockMvc.perform(post("/api/v1/claims/clm-1001/transitions")
                        .header("X-Adjuster-Id", "adj-uk-1")
                        .header("If-Match", reviewEtag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toStatus\":\"REJECTED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("REASON_REQUIRED"));
    }

    @Test
    void forbidsApproveByNonAssignee() throws Exception {
        String etag = etag("clm-1004", "adj-ie-1");
        mockMvc.perform(post("/api/v1/claims/clm-1004/transitions")
                        .header("X-Adjuster-Id", "adj-uk-1")
                        .header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toStatus\":\"APPROVED\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void forbidsReadingOrChangingAnotherAdjustersClaim() throws Exception {
        mockMvc.perform(get("/api/v1/claims/clm-1004").header("X-Adjuster-Id", "adj-uk-1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/v1/claims").header("X-Adjuster-Id", "adj-uk-1").param("assigneeId", "adj-ie-1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        String etag = etag("clm-1004", "adj-ie-1");
        mockMvc.perform(put("/api/v1/claims/clm-1004/reserve")
                        .header("X-Adjuster-Id", "adj-uk-1")
                        .header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":\"1.00\",\"reason\":\"Should be refused\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void rejectsUploadWithoutCategory() throws Exception {
        String etag = etag("clm-1001", "adj-uk-1");
        MockMultipartFile file = new MockMultipartFile(
                "file", "note.txt", "text/plain", "hello".getBytes());
        mockMvc.perform(multipart("/api/v1/claims/clm-1001/documents")
                        .file(file)
                        .header("X-Adjuster-Id", "adj-uk-1")
                        .header("If-Match", etag))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void updatesReserveAddsNoteAndRecordsEvents() throws Exception {
        String etag = etag("clm-1006", "adj-de-1");
        mockMvc.perform(put("/api/v1/claims/clm-1006/reserve")
                        .header("X-Adjuster-Id", "adj-de-1")
                        .header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":\"910.00\",\"reason\":\"Revised glass estimate\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reserve.amount").value("910.00"));

        String nextEtag = etag("clm-1006", "adj-de-1");
        mockMvc.perform(post("/api/v1/claims/clm-1006/notes")
                        .header("X-Adjuster-Id", "adj-de-1")
                        .header("If-Match", nextEtag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"body\":\"Called the repairer for a revised quote.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.body").value("Called the repairer for a revised quote."));

        mockMvc.perform(get("/api/v1/claims/clm-1006/events").header("X-Adjuster-Id", "adj-de-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].type", hasItem("RESERVE_UPDATED")))
                .andExpect(jsonPath("$[*].type", hasItem("NOTE_ADDED")));
    }

    @Test
    void uploadsDocumentAndReturnsExposureSummary() throws Exception {
        String etag = etag("clm-1010", "adj-nl-1");
        MockMultipartFile file = new MockMultipartFile(
                "file", "damage.jpg", "image/jpeg", "fake-image".getBytes());
        MvcResult upload = mockMvc.perform(multipart("/api/v1/claims/clm-1010/documents")
                        .file(file)
                        .param("category", "PHOTO")
                        .header("X-Adjuster-Id", "adj-nl-1")
                        .header("If-Match", etag))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("damage.jpg"))
                .andReturn();
        String documentId = objectMapper.readTree(upload.getResponse().getContentAsString()).get("id").asText();
        mockMvc.perform(get("/api/v1/claims/clm-1010/documents/" + documentId).header("X-Adjuster-Id", "adj-nl-1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("damage.jpg")));

        mockMvc.perform(get("/api/v1/exposure/summary").header("X-Adjuster-Id", "adj-uk-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openClaimCount", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.buckets[0].market").exists())
                .andExpect(jsonPath("$.buckets[*].market", not(hasItem((Object) null))));
    }

    @Test
    void rejectsInvalidReserveAmount() throws Exception {
        String etag = etag("clm-1012", "adj-es-1");
        mockMvc.perform(put("/api/v1/claims/clm-1012/reserve")
                        .header("X-Adjuster-Id", "adj-es-1")
                        .header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":\"abc\",\"reason\":\"bad\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private String etag(String claimId, String adjusterId) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/claims/" + claimId).header("X-Adjuster-Id", adjusterId))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return "\"" + body.get("version").asInt() + "\"";
    }
}
