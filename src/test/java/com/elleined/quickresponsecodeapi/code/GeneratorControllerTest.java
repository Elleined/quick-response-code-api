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
class GeneratorControllerTest {

    @Mock
    private GeneratorService generatorService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new GeneratorController(generatorService))
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new JacksonJsonHttpMessageConverter())
                .build();
    }

    @ParameterizedTest
    @CsvSource({
            "/generate/qr, https://example.com, QR_CODE, 250, 250",
            "/generate/code-128, ABC-123, CODE_128, 400, 120",
            "/generate/ean-13, 4006381333931, EAN_13, 320, 160",
            "/generate/pdf-417, PDF417-DATA, PDF_417, 350, 150",
            "/generate/upc, 012345678905, UPC_A, 320, 160"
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
            "/generate/qr, DEFAULTS, QR_CODE",
            "/generate/code-128, DEFAULTS, CODE_128",
            "/generate/ean-13, 810012110099, EAN_13",
            "/generate/pdf-417, DEFAULTS, PDF_417",
            "/generate/upc, 012345678905, UPC_A"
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
            "/generate/qr",
            "/generate/code-128",
            "/generate/ean-13",
            "/generate/pdf-417",
            "/generate/upc"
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
        mockMvc.perform(get("/generate/qr").param("text", "TOO_BIG"))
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
        mockMvc.perform(get("/generate/ean-13").param("text", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Requested contents should be 12 or 13 digits long"));
    }
}
