package com.elleined.quickresponsecodeapi.code;

import com.elleined.quickresponsecodeapi.exception.ExceptionController;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.BufferedImageHttpMessageConverter;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.awt.image.BufferedImage;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BarcodeGeneratorControllerTest {

    @Mock
    private GeneratorService generatorService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new BarcodeGeneratorController(generatorService))
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new JacksonJsonHttpMessageConverter())
                .build();
    }

    @ParameterizedTest
    @CsvSource({
            "/qr/generate, https://example.com, QR_CODE, 250, 250",
            "/code-128/generate, ABC-123, CODE_128, 400, 120",
            "/ean-13/generate, 4006381333931, EAN_13, 320, 160",
            "/pdf-417/generate, PDF417-DATA, PDF_417, 350, 150",
            "/upc/generate, 012345678905, UPC_A, 320, 160"
    })
    void generate_withAllParameters_returnsPngImage(
            String path, String text, BarcodeFormat format, int width, int height
    ) throws Exception {
        // Arrange
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate(text, format, width, height)).thenReturn(image);

        // Act & Assert
        mockMvc.perform(get(path)
                        .param("text", text)
                        .param("width", String.valueOf(width))
                        .param("height", String.valueOf(height)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate(text, format, width, height);
    }

    @ParameterizedTest
    @CsvSource({
            "/qr/generate, DEFAULTS, QR_CODE",
            "/code-128/generate, DEFAULTS, CODE_128",
            "/ean-13/generate, 810012110099, EAN_13",
            "/pdf-417/generate, DEFAULTS, PDF_417",
            "/upc/generate, 012345678905, UPC_A"
    })
    void generate_withDefaultDimensions_uses300x150(
            String path, String text, BarcodeFormat format
    ) throws Exception {
        // Arrange
        BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate(text, format, 300, 150)).thenReturn(image);

        // Act & Assert
        mockMvc.perform(get(path).param("text", text))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate(text, format, 300, 150);
    }

    @ParameterizedTest
    @CsvSource({
            "/qr/generate",
            "/code-128/generate",
            "/ean-13/generate",
            "/pdf-417/generate",
            "/upc/generate"
    })
    void generate_missingTextParam_returnsBadRequest(String path) throws Exception {
        // Act & Assert
        mockMvc.perform(get(path))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(generatorService);
    }

    @Test
    void generate_whenServiceThrowsWriterException_returnsBadRequestProblemDetail() throws Exception {
        // Arrange
        when(generatorService.generate("TOO_BIG", BarcodeFormat.QR_CODE, 300, 150))
                .thenThrow(new WriterException("Data too big"));

        // Act & Assert
        mockMvc.perform(get("/qr/generate").param("text", "TOO_BIG"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Data too big"));
    }

    @Test
    void generate_whenServiceThrowsIllegalArgumentException_returnsBadRequestProblemDetail() throws Exception {
        // Arrange
        when(generatorService.generate("invalid", BarcodeFormat.EAN_13, 300, 150))
                .thenThrow(new IllegalArgumentException("Requested contents should be 12 or 13 digits long"));

        // Act & Assert
        mockMvc.perform(get("/ean-13/generate").param("text", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Requested contents should be 12 or 13 digits long"));
    }
}
