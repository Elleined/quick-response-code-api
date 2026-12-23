package com.elleined.quickresponsecodeapi.code.qr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QRServiceTest {

    private QRService qrService;

    @BeforeEach
    void setUp() {
        qrService = new QRService(new QRCodeWriter());
    }

    @Test
    void generate_validText_returnsDecodableImageWithExpectedDimensions() throws WriterException, NotFoundException {
        String text = "https://example.com";
        int width = 300;
        int height = 300;

        BufferedImage image = qrService.generate(text, width, height);

        assertNotNull(image);
        assertEquals(width, image.getWidth());
        assertEquals(height, image.getHeight());
        assertEquals(text, decodeBarcode(image));
    }

    @ParameterizedTest
    @ValueSource(strings = {"simple", "1234567890", "Special chars: !@#$%^&*()", "Line1\nLine2"})
    void generate_variousValidInputs_decodesToOriginalText(String text) throws WriterException, NotFoundException {
        BufferedImage image = qrService.generate(text, 250, 250);

        assertNotNull(image);
        assertEquals(text, decodeBarcode(image));
    }

    @Test
    void generate_emptyText_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> qrService.generate("", 300, 300));
    }

    @Test
    void generate_nullText_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> qrService.generate(null, 300, 300));
    }

    @Test
    void generate_negativeDimensions_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> qrService.generate("TEST", -1, 300));
        assertThrows(IllegalArgumentException.class, () -> qrService.generate("TEST", 300, -1));
    }

    @Test
    void generate_textExceedingCapacity_throwsWriterException() {
        String oversized = "A".repeat(4500);

        assertThrows(WriterException.class, () -> qrService.generate(oversized, 300, 300));
    }

    @Test
    void generate_whenWriterThrowsWriterException_propagatesException() throws WriterException {
        QRCodeWriter writer = mock(QRCodeWriter.class);
        when(writer.encode("BAD", BarcodeFormat.QR_CODE, 300, 300)).thenThrow(new WriterException("qr failed"));

        QRService service = new QRService(writer);

        WriterException ex = assertThrows(WriterException.class, () -> service.generate("BAD", 300, 300));
        assertEquals("qr failed", ex.getMessage());
        verify(writer).encode("BAD", BarcodeFormat.QR_CODE, 300, 300);
    }

    @Test
    void generate_delegatesToQrCodeWriterWithExpectedFormat() throws WriterException {
        QRCodeWriter writer = mock(QRCodeWriter.class);
        BitMatrix matrix = new BitMatrix(15, 15);
        when(writer.encode("DATA", BarcodeFormat.QR_CODE, 15, 15)).thenReturn(matrix);

        QRService service = new QRService(writer);
        BufferedImage result = service.generate("DATA", 15, 15);

        assertNotNull(result);
        assertEquals(15, result.getWidth());
        assertEquals(15, result.getHeight());
        verify(writer).encode("DATA", BarcodeFormat.QR_CODE, 15, 15);
    }

    private String decodeBarcode(BufferedImage image) throws NotFoundException {
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }
}
