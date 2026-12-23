package com.elleined.quickresponsecodeapi.code.upc;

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

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UPCControllerTest {

    @Mock
    private UPCService upcService;

    private UPCController upcController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        upcController = new UPCController(upcService);
        mockMvc = MockMvcBuilders.standaloneSetup(upcController)
                .setControllerAdvice(new ExceptionController())
                .setMessageConverters(new BufferedImageHttpMessageConverter(), new StringHttpMessageConverter())
                .build();
    }

    @Test
    void generate_withAllParameters_returnsPngImage() throws Exception {
        BufferedImage image = new BufferedImage(220, 110, BufferedImage.TYPE_INT_RGB);
        when(upcService.generate("81001211009", 220, 110)).thenReturn(image);

        mockMvc.perform(get("/upc/generate")
                        .param("text", "81001211009")
                        .param("width", "220")
                        .param("height", "110"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(upcService).generate("81001211009", 220, 110);
    }

    @Test
    void generate_withDefaultParameters_usesDefaultTextAnd300x150() throws Exception {
        BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
        when(upcService.generate("810012110099", 300, 150)).thenReturn(image);

        mockMvc.perform(get("/upc/generate"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        verify(upcService).generate("810012110099", 300, 150);
    }

    @Test
    void generate_whenServiceReturnsNull_returnsNull() {
        when(upcService.generate("810012110099", 300, 150)).thenReturn(null);

        assertNull(upcController.generate("810012110099", 300, 150));
        verify(upcService).generate("810012110099", 300, 150);
    }

    @Test
    void generate_invalidWidthType_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/upc/generate")
                        .param("width", "invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(upcService);
    }

    @Test
    void generate_whenServiceThrowsIllegalArgumentException_returnsBadRequestTextPlain() throws Exception {
        when(upcService.generate("123", 300, 150))
                .thenThrow(new IllegalArgumentException("Requested contents should be 11 or 12 digits long"));

        mockMvc.perform(get("/upc/generate")
                        .param("text", "123"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Requested contents should be 11 or 12 digits long"));
    }
}
