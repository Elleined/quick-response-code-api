package com.elleined.quickresponsecodeapi.reader;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.NotFoundException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReaderServiceTest {

    private final ReaderService readerService = new ReaderService();

    @Test
    void read_validQrPng_returnsDecodedText() throws Exception {
        // Arrange
        String expectedText = "https://example.com/reader-test";
        BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(
                new MultiFormatWriter().encode(expectedText, BarcodeFormat.QR_CODE, 300, 300)
        );
        MockMultipartFile file = toPngMultipartFile("qr.png", qrImage);

        // Act
        String decoded = readerService.read(file);

        // Assert
        assertEquals(expectedText, decoded);
    }

    @Test
    void read_emptyFile_throwsIllegalArgumentException() {
        // Arrange
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[0]
        );

        // Act / Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> readerService.read(emptyFile));
        assertEquals("Uploaded file must not be empty", ex.getMessage());
    }

    @Test
    void read_invalidImageBytes_throwsIllegalArgumentException() {
        // Arrange
        MockMultipartFile invalidFile = new MockMultipartFile(
                "file",
                "bad.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "not-an-image".getBytes(StandardCharsets.UTF_8)
        );

        // Act / Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> readerService.read(invalidFile));
        assertEquals("Invalid or unsupported image file", ex.getMessage());
    }

    @Test
    void read_blankImageWithoutBarcode_throwsNotFoundException() throws Exception {
        // Arrange
        BufferedImage blankImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = blankImage.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, 100, 100);
        graphics.dispose();
        MockMultipartFile file = toPngMultipartFile("blank.png", blankImage);

        // Act / Assert
        assertThrows(NotFoundException.class, () -> readerService.read(file));
    }

    @Test
    void read_validCode128Png_returnsDecodedText() throws Exception {
        // Arrange
        String expectedText = "CODE-128-TEST";
        BufferedImage barcodeImage = MatrixToImageWriter.toBufferedImage(
                new MultiFormatWriter().encode(expectedText, BarcodeFormat.CODE_128, 300, 150)
        );
        MockMultipartFile file = toPngMultipartFile("code128.png", barcodeImage);

        // Act
        String decoded = readerService.read(file);

        // Assert
        assertEquals(expectedText, decoded);
    }

    @Test
    void read_whenInputStreamThrowsIoException_propagatesIoException() throws IOException {
        // Arrange
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getInputStream()).thenThrow(new IOException("stream failure"));

        // Act
        IOException ex = assertThrows(IOException.class, () -> readerService.read(file));

        // Assert
        assertEquals("stream failure", ex.getMessage());
    }

    @Test
    void read_oversizedImageDimensions_throwsIllegalArgumentException() throws Exception {
        // Arrange
        BufferedImage oversized = new BufferedImage(
                ReaderService.MAX_IMAGE_DIMENSION + 1,
                1,
                BufferedImage.TYPE_BYTE_BINARY
        );
        MockMultipartFile file = toPngMultipartFile("oversized.png", oversized);

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> readerService.read(file));

        // Assert
        assertEquals("Image dimensions exceed maximum allowed size", ex.getMessage());
    }

    private MockMultipartFile toPngMultipartFile(String filename, BufferedImage image) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        return new MockMultipartFile("file", filename, MediaType.IMAGE_PNG_VALUE, baos.toByteArray());
    }
}
