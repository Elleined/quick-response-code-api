package com.elleined.quickresponsecodeapi.code.pdf417;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.pdf417.PDF417Writer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PDF417ServiceTest {

    private PDF417Service pdf417Service;

    @BeforeEach
    void setUp() {
        pdf417Service = new PDF417Service(new PDF417Writer());
    }

    @Test
    void generate_validText_returnsDecodableImage() throws WriterException, NotFoundException {
        String text = "Hello PDF417 12345";

        BufferedImage image = pdf417Service.generate(text, 300, 150);

        assertNotNull(image);
        assertTrue(image.getWidth() > 0);
        assertTrue(image.getHeight() > 0);
        assertEquals(text, decodeBarcode(image));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567890", "Line 1\nLine 2", "https://example.com/path?a=1&b=2"})
    void generate_variousValidInputs_decodesToOriginalText(String text) throws WriterException, NotFoundException {
        BufferedImage image = pdf417Service.generate(text, 400, 200);

        assertNotNull(image);
        assertEquals(text, decodeBarcode(image));
    }

    @Test
    void generate_emptyText_throwsWriterException() {
        assertThrows(WriterException.class, () -> pdf417Service.generate("", 300, 150));
    }

    @Test
    void generate_nullText_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> pdf417Service.generate(null, 300, 150));
    }

    @Test
    void generate_negativeDimensions_returnsDefaultSizedImage() throws WriterException {
        // PDF417Writer falls back to its symbol minimum dimensions when requested dimensions are negative
        BufferedImage image = pdf417Service.generate("TEST", -1, -1);

        assertNotNull(image);
        assertTrue(image.getWidth() > 0);
        assertTrue(image.getHeight() > 0);
    }

    @Test
    void generate_whenWriterThrowsWriterException_propagatesException() throws WriterException {
        PDF417Writer writer = mock(PDF417Writer.class);
        when(writer.encode("BAD", BarcodeFormat.PDF_417, 300, 150)).thenThrow(new WriterException("encode failed"));

        PDF417Service service = new PDF417Service(writer);

        WriterException ex = assertThrows(WriterException.class, () -> service.generate("BAD", 300, 150));
        assertEquals("encode failed", ex.getMessage());
        verify(writer).encode("BAD", BarcodeFormat.PDF_417, 300, 150);
    }

    @Test
    void generate_delegatesToPdf417WriterWithExpectedFormat() throws WriterException {
        PDF417Writer writer = mock(PDF417Writer.class);
        BitMatrix matrix = new BitMatrix(12, 6);
        when(writer.encode("DATA", BarcodeFormat.PDF_417, 12, 6)).thenReturn(matrix);

        PDF417Service service = new PDF417Service(writer);
        BufferedImage result = service.generate("DATA", 12, 6);

        assertNotNull(result);
        assertEquals(12, result.getWidth());
        assertEquals(6, result.getHeight());
        verify(writer).encode("DATA", BarcodeFormat.PDF_417, 12, 6);
    }

    private String decodeBarcode(BufferedImage image) throws NotFoundException {
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }
}
