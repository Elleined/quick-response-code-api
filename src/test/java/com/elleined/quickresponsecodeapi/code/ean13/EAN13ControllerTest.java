package com.elleined.quickresponsecodeapi.code.ean13;

import com.elleined.quickresponsecodeapi.exception.ExceptionController;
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
class EAN13ControllerTest {

    @Mock
    private EAN13Service ean13Service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EAN13Controller(ean13Service))
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new StringHttpMessageConverter())
                .build();
    }

    @Test
    void generate_withAllParameters_returnsPngImage() throws Exception {
        BufferedImage image = new BufferedImage(250, 120, BufferedImage.TYPE_INT_RGB);
        when(ean13Service.generate("4006381333931", 250, 120)).thenReturn(image);

        mockMvc.perform(get("/ean-13/generate")
                        .param("text", "4006381333931")
                        .param("width", "250")
                        .param("height", "120"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(ean13Service).generate("4006381333931", 250, 120);
    }

    @Test
    void generate_withDefaultParameters_usesDefaultTextAnd300x150() throws Exception {
        BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
        when(ean13Service.generate("810012110099", 300, 150)).thenReturn(image);

        mockMvc.perform(get("/ean-13/generate"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(ean13Service).generate("810012110099", 300, 150);
    }

    @Test
    void generate_invalidHeightType_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/ean-13/generate")
                        .param("height", "not-a-number"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ean13Service);
    }

    @Test
    void generate_whenServiceThrowsIllegalArgumentException_returnsBadRequestTextPlain() throws Exception {
        when(ean13Service.generate("123", 300, 150))
                .thenThrow(new IllegalArgumentException("Requested contents should be 12 or 13 digits long"));

        mockMvc.perform(get("/ean-13/generate")
                        .param("text", "123"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Requested contents should be 12 or 13 digits long"));
    }
}
