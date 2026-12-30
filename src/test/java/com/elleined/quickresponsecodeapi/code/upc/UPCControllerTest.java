package com.elleined.quickresponsecodeapi.code.upc;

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
class UPCControllerTest {

    @Mock
    private GeneratorService generatorService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UPCController(generatorService))
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new StringHttpMessageConverter())
                .build();
    }

    @Test
    void generate_withAllParameters_returnsPngImage() throws Exception {
        BufferedImage image = new BufferedImage(320, 160, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate("012345678905", BarcodeFormat.UPC_A, 320, 160)).thenReturn(image);

        mockMvc.perform(get("/upc/generate")
                        .param("text", "012345678905")
                        .param("width", "320")
                        .param("height", "160"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate("012345678905", BarcodeFormat.UPC_A, 320, 160);
    }

    @Test
    void generate_withDefaultDimensions_uses300x150() throws Exception {
        BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
        when(generatorService.generate("012345678905", BarcodeFormat.UPC_A, 300, 150)).thenReturn(image);

        mockMvc.perform(get("/upc/generate")
                        .param("text", "012345678905"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(generatorService).generate("012345678905", BarcodeFormat.UPC_A, 300, 150);
    }

    @Test
    void generate_missingTextParam_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/upc/generate"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(generatorService);
    }

    @Test
    void generate_whenServiceThrowsIllegalArgumentException_returnsBadRequestTextPlain() throws Exception {
        when(generatorService.generate("invalid", BarcodeFormat.UPC_A, 300, 150))
                .thenThrow(new IllegalArgumentException("Requested contents should be 11 or 12 digits long"));

        mockMvc.perform(get("/upc/generate")
                        .param("text", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Requested contents should be 11 or 12 digits long"));
    }
}
