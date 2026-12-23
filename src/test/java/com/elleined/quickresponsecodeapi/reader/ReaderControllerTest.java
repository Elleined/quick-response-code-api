package com.elleined.quickresponsecodeapi.reader;

import com.elleined.quickresponsecodeapi.exception.ExceptionController;
import com.google.zxing.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReaderControllerTest {

    @Mock
    private ReaderService readerService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ReaderController(readerService))
                .setControllerAdvice(new ExceptionController())
                .build();
    }

    @Test
    void read_validMultipartFile_returnsDecodedText() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "qr.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[]{1, 2, 3}
        );
        when(readerService.read(any())).thenReturn("DECODED-VALUE");

        mockMvc.perform(multipart("/read").file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("DECODED-VALUE"));

        verify(readerService).read(any());
    }

    @Test
    void read_missingFilePart_returnsBadRequest() throws Exception {
        mockMvc.perform(multipart("/read"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(readerService);
    }

    @Test
    void read_whenServiceThrowsIllegalArgumentException_returnsBadRequestTextPlain() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "bad.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "invalid".getBytes(StandardCharsets.UTF_8)
        );
        when(readerService.read(any()))
                .thenThrow(new IllegalArgumentException("Invalid or unsupported image file"));

        mockMvc.perform(multipart("/read").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Invalid or unsupported image file"));
    }

    @Test
    void read_whenServiceThrowsNotFoundException_returnsBadRequest() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "blank.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[]{1, 2, 3}
        );
        when(readerService.read(any())).thenThrow(NotFoundException.getNotFoundInstance());

        mockMvc.perform(multipart("/read").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    void read_whenServiceThrowsIoException_returnsBadRequestTextPlain() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "broken.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[]{1, 2, 3}
        );
        when(readerService.read(any())).thenThrow(new IOException("read failed"));

        mockMvc.perform(multipart("/read").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("read failed"));
    }
}
