package com.elleined.quickresponsecodeapi.code.pdf417;

import com.elleined.quickresponsecodeapi.exception.ExceptionController;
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
class PDF417ControllerTest {

    @Mock
    private PDF417Service pdf417Service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PDF417Controller(pdf417Service))
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new StringHttpMessageConverter())
                .build();
    }

    @Test
    void generate_withAllParameters_returnsPngImage() throws Exception {
        BufferedImage image = new BufferedImage(320, 160, BufferedImage.TYPE_INT_RGB);
        when(pdf417Service.generate("PDF417 DATA", 320, 160)).thenReturn(image);

        mockMvc.perform(get("/pdf-417/generate")
                        .param("text", "PDF417 DATA")
                        .param("width", "320")
                        .param("height", "160"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(pdf417Service).generate("PDF417 DATA", 320, 160);
    }

    @Test
    void generate_withDefaultDimensions_uses300x150() throws Exception {
        BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
        when(pdf417Service.generate("DEFAULT", 300, 150)).thenReturn(image);

        mockMvc.perform(get("/pdf-417/generate")
                        .param("text", "DEFAULT"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(pdf417Service).generate("DEFAULT", 300, 150);
    }

    @Test
    void generate_missingTextParam_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/pdf-417/generate"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(pdf417Service);
    }

    @Test
    void generate_whenServiceThrowsWriterException_returnsBadRequestTextPlain() throws Exception {
        when(pdf417Service.generate("", 300, 150))
                .thenThrow(new WriterException("Unable to fit message in columns"));

        mockMvc.perform(get("/pdf-417/generate")
                        .param("text", ""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Unable to fit message in columns"));
    }

    @Test
    void generate_whenServiceThrowsIllegalArgumentException_returnsBadRequestTextPlain() throws Exception {
        when(pdf417Service.generate("INVALID", 300, 150))
                .thenThrow(new IllegalArgumentException("Bad input"));

        mockMvc.perform(get("/pdf-417/generate")
                        .param("text", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Bad input"));
    }
}
