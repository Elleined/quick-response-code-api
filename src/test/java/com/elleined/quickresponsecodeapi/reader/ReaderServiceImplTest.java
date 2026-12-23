package com.elleined.quickresponsecodeapi.reader;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.oned.EAN13Writer;
import com.google.zxing.oned.UPCAWriter;
import com.google.zxing.pdf417.PDF417Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReaderServiceImplTest {

    private ReaderServiceImpl readerService;

    @BeforeEach
    void setUp() {
        readerService = new ReaderServiceImpl();
    }

    @Test
    void read_validQrCodePng_returnsDecodedText() throws IOException, NotFoundException, WriterException {
        BitMatrix matrix = new QRCodeWriter().encode("https://example.com", BarcodeFormat.QR_CODE, 300, 300);
        MultipartFile file = toMultipartFile(MatrixToImageWriter.toBufferedImage(matrix), "png", "qr.png");

        assertEquals("https://example.com", readerService.read(file));
    }

    @Test
    void read_validCode128Png_returnsDecodedText() throws IOException, NotFoundException {
        BitMatrix matrix = new Code128Writer().encode("CODE128-TEST", BarcodeFormat.CODE_128, 300, 150);
        MultipartFile file = toMultipartFile(MatrixToImageWriter.toBufferedImage(matrix), "png", "code128.png");

        assertEquals("CODE128-TEST", readerService.read(file));
    }

    @Test
    void read_validEan13Png_returnsDecodedText() throws IOException, NotFoundException {
        BitMatrix matrix = new EAN13Writer().encode("4006381333931", BarcodeFormat.EAN_13, 300, 150);
        MultipartFile file = toMultipartFile(MatrixToImageWriter.toBufferedImage(matrix), "png", "ean13.png");

        assertEquals("4006381333931", readerService.read(file));
    }

    @Test
    void read_validPdf417Png_returnsDecodedText() throws IOException, NotFoundException, WriterException {
        BitMatrix matrix = new PDF417Writer().encode("PDF417-PAYLOAD", BarcodeFormat.PDF_417, 300, 150);
        MultipartFile file = toMultipartFile(MatrixToImageWriter.toBufferedImage(matrix), "png", "pdf417.png");

        assertEquals("PDF417-PAYLOAD", readerService.read(file));
    }

    @Test
    void read_validUpcAPng_returnsDecodedText() throws IOException, NotFoundException {
        BitMatrix matrix = new UPCAWriter().encode("810012110099", BarcodeFormat.UPC_A, 300, 150);
        MultipartFile file = toMultipartFile(MatrixToImageWriter.toBufferedImage(matrix), "png", "upc.png");

        assertEquals("810012110099", readerService.read(file));
    }

    @Test
    void read_validJpegImage_returnsDecodedText() throws IOException, NotFoundException, WriterException {
        BitMatrix matrix = new QRCodeWriter().encode("JPEG-QR", BarcodeFormat.QR_CODE, 300, 300);
        BufferedImage rgbImage = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgbImage.createGraphics();
        g.drawImage(MatrixToImageWriter.toBufferedImage(matrix), 0, 0, null);
        g.dispose();

        MultipartFile file = toMultipartFile(rgbImage, "jpg", "qr.jpg");

        assertEquals("JPEG-QR", readerService.read(file));
    }

    @Test
    void read_emptyFile_throwsIllegalArgumentException() {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> readerService.read(emptyFile));
        assertEquals("Invalid or unsupported image file", ex.getMessage());
    }

    @Test
    void read_nonImageBytes_throwsIllegalArgumentException() {
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "not an image".getBytes(StandardCharsets.UTF_8)
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> readerService.read(textFile));
        assertEquals("Invalid or unsupported image file", ex.getMessage());
    }

    @Test
    void read_blankImageWithoutBarcode_throwsNotFoundException() throws IOException {
        BufferedImage blank = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = blank.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 200, 200);
        g.dispose();

        MultipartFile file = toMultipartFile(blank, "png", "blank.png");

        assertThrows(NotFoundException.class, () -> readerService.read(file));
    }

    @Test
    void read_whenInputStreamThrowsIoException_propagatesException() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenThrow(new IOException("stream failure"));

        IOException ex = assertThrows(IOException.class, () -> readerService.read(file));
        assertEquals("stream failure", ex.getMessage());
    }

    @Test
    void read_closesInputStreamAfterDecoding() throws IOException, NotFoundException, WriterException {
        BitMatrix matrix = new QRCodeWriter().encode("CLOSE-CHECK", BarcodeFormat.QR_CODE, 200, 200);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(MatrixToImageWriter.toBufferedImage(matrix), "png", baos);

        InputStream spyStream = spy(new ByteArrayInputStream(baos.toByteArray()));
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenReturn(spyStream);

        assertEquals("CLOSE-CHECK", readerService.read(file));
        verify(spyStream).close();
    }

    private MultipartFile toMultipartFile(BufferedImage image, String format, String filename) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, format, baos);
        return new MockMultipartFile("file", filename, "image/" + format, baos.toByteArray());
    }
}
