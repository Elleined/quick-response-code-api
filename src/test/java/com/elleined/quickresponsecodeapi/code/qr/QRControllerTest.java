package com.elleined.quickresponsecodeapi.code.qr;

import com.elleined.quickresponsecodeapi.code.GeneratorService;
import com.elleined.quickresponsecodeapi.exception.ExceptionController;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.BufferedImageHttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.awt.image.BufferedImage;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class QRControllerTest {

    @Mock
    private GeneratorService generatorService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new QRController(generatorService))
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new StringHttpMessageConverter())
                .build();
    }

    @Test
    void generate_withAllParameters_returnsPngImage() throws Exception {
        BufferedImage image = new BufferedImage(250, 250, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate("https://example.com", BarcodeFormat.QR_CODE, 250, 250)).thenReturn(image);

        mockMvc.perform(get("/qr/generate")
                        .param("text", "https://example.com")
                        .param("width", "250")
                        .param("height", "250"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate("https://example.com", BarcodeFormat.QR_CODE, 250, 250);
    }

    @Test
    void generate_withDefaultDimensions_uses300x150() throws Exception {
        BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate("DEFAULTS", BarcodeFormat.QR_CODE, 300, 150)).thenReturn(image);

        mockMvc.perform(get("/qr/generate")
                        .param("text", "DEFAULTS"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate("DEFAULTS", BarcodeFormat.QR_CODE, 300, 150);
    }

    @Test
    void generate_missingTextParam_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/qr/generate"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(generatorService);
    }

    @Test
    void generate_whenServiceThrowsWriterException_returnsBadRequestTextPlain() throws Exception {
        when(generatorService.generate("TOO_BIG", BarcodeFormat.QR_CODE, 300, 150))
                .thenThrow(new WriterException("Data too big"));

        mockMvc.perform(get("/qr/generate")
                        .param("text", "TOO_BIG"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Data too big"));
    }

    @Test
    void generate_whenServiceThrowsIllegalArgumentException_returnsBadRequestTextPlain() throws Exception {
        when(generatorService.generate("", BarcodeFormat.QR_CODE, 300, 150))
                .thenThrow(new IllegalArgumentException("Found empty contents"));

        mockMvc.perform(get("/qr/generate")
                        .param("text", ""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Found empty contents"));
    }
}
