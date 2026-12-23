package com.elleined.quickresponsecodeapi.code.ean13;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.oned.EAN13Writer;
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

class EAN13ServiceTest {

    private EAN13Service ean13Service;

    @BeforeEach
    void setUp() {
        ean13Service = new EAN13Service(new EAN13Writer());
    }

    @Test
    void generate_valid12DigitText_calculatesCheckDigitAndReturnsImage() throws NotFoundException {
        String twelveDigits = "810012110099";

        BufferedImage image = ean13Service.generate(twelveDigits, 300, 150);

        assertNotNull(image);
        assertEquals(300, image.getWidth());
        assertEquals(150, image.getHeight());
        assertEquals("8100121100992", decodeBarcode(image));
    }

    @Test
    void generate_valid13DigitText_returnsDecodableImage() throws NotFoundException {
        String thirteenDigits = "4006381333931";

        BufferedImage image = ean13Service.generate(thirteenDigits, 300, 150);

        assertNotNull(image);
        assertEquals(300, image.getWidth());
        assertEquals(150, image.getHeight());
        assertEquals(thirteenDigits, decodeBarcode(image));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "12345", "12345678901234", "4006381333932", "ABCDEFGHIJKL"})
    void generate_invalidText_throwsIllegalArgumentException(String invalidText) {
        assertThrows(IllegalArgumentException.class, () -> ean13Service.generate(invalidText, 300, 150));
    }

    @Test
    void generate_nullText_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ean13Service.generate(null, 300, 150));
    }

    @Test
    void generate_negativeDimensions_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ean13Service.generate("4006381333931", -10, 150));
        assertThrows(IllegalArgumentException.class, () -> ean13Service.generate("4006381333931", 300, -10));
    }

    @Test
    void generate_delegatesToEan13WriterWithExpectedFormat() {
        EAN13Writer writer = mock(EAN13Writer.class);
        BitMatrix matrix = new BitMatrix(10, 5);
        when(writer.encode("4006381333931", BarcodeFormat.EAN_13, 10, 5)).thenReturn(matrix);

        EAN13Service service = new EAN13Service(writer);
        BufferedImage result = service.generate("4006381333931", 10, 5);

        assertNotNull(result);
        assertEquals(10, result.getWidth());
        assertEquals(5, result.getHeight());
        verify(writer).encode("4006381333931", BarcodeFormat.EAN_13, 10, 5);
    }

    private String decodeBarcode(BufferedImage image) throws NotFoundException {
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }
}
