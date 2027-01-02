package com.elleined.quickresponsecodeapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BarcodeFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void generateAndReadQrFlow_validText_roundTripsSuccessfully() throws Exception {
        // Arrange
        String expectedText = "https://example.com/integration-test";
        byte[] qrPngBytes = mockMvc.perform(get("/generate/qr")
                        .param("text", expectedText)
                        .param("width", "300")
                        .param("height", "300"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "qr.png",
                MediaType.IMAGE_PNG_VALUE,
                qrPngBytes
        );

        // Act
        ResultActions result = mockMvc.perform(multipart("/read").file(file));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(content().string(expectedText));
    }

    @Test
    void readFlow_invalidImageBytes_returnsBadRequestProblemDetail() throws Exception {
        // Arrange
        MockMultipartFile invalidFile = new MockMultipartFile(
                "file",
                "invalid.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "not-an-image".getBytes(StandardCharsets.UTF_8)
        );

        // Act
        ResultActions result = mockMvc.perform(multipart("/read").file(invalidFile));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Invalid or unsupported image file"));
    }

    @Test
    void generateFlow_invalidDimensions_returnsBadRequestProblemDetail() throws Exception {
        // Act
        ResultActions result = mockMvc.perform(get("/generate/qr")
                .param("text", "https://example.com")
                .param("width", "0")
                .param("height", "5000"));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void readFlow_emptyFile_returnsBadRequestProblemDetail() throws Exception {
        // Arrange
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[0]
        );

        // Act
        ResultActions result = mockMvc.perform(multipart("/read").file(emptyFile));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Uploaded file must not be empty"));
    }

    @Test
    void generateFlow_blankText_returnsBadRequestProblemDetail() throws Exception {
        // Act
        ResultActions result = mockMvc.perform(get("/generate/qr")
                .param("text", "   "));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());
    }
}
