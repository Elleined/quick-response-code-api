package com.elleined.quickresponsecodeapi.code.code128;

import com.elleined.quickresponsecodeapi.code.GeneratorService;
import com.elleined.quickresponsecodeapi.exception.ExceptionController;
import com.google.zxing.BarcodeFormat;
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
class Code128ControllerTest {

    @Mock
    private GeneratorService generatorService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new Code128Controller(generatorService))
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new StringHttpMessageConverter())
                .build();
    }

    @Test
    void generate_withAllParameters_returnsPngImage() throws Exception {
        BufferedImage image = new BufferedImage(400, 120, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate("ABC-123", BarcodeFormat.CODE_128, 400, 120)).thenReturn(image);

        mockMvc.perform(get("/code-128/generate")
                        .param("text", "ABC-123")
                        .param("width", "400")
                        .param("height", "120"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate("ABC-123", BarcodeFormat.CODE_128, 400, 120);
    }

    @Test
    void generate_withDefaultDimensions_uses300x150() throws Exception {
        BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate("DEFAULTS", BarcodeFormat.CODE_128, 300, 150)).thenReturn(image);

        mockMvc.perform(get("/code-128/generate")
                        .param("text", "DEFAULTS"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate("DEFAULTS", BarcodeFormat.CODE_128, 300, 150);
    }

    @Test
    void generate_missingTextParam_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/code-128/generate"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(generatorService);
    }

    @Test
    void generate_whenServiceThrowsIllegalArgumentException_returnsBadRequestTextPlain() throws Exception {
        when(generatorService.generate("", BarcodeFormat.CODE_128, 300, 150))
                .thenThrow(new IllegalArgumentException("Found empty contents"));

        mockMvc.perform(get("/code-128/generate")
                        .param("text", ""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Found empty contents"));
    }
}
