package com.elleined.quickresponsecodeapi.code.upc;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.oned.UPCAWriter;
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

class UPCServiceTest {

    private UPCService upcService;

    @BeforeEach
    void setUp() {
        upcService = new UPCService(new UPCAWriter());
    }

    @Test
    void generate_valid12DigitText_returnsDecodableImageWithExpectedDimensions() throws NotFoundException {
        String twelveDigits = "810012110099";

        BufferedImage image = upcService.generate(twelveDigits, 300, 150);

        assertNotNull(image);
        assertEquals(300, image.getWidth());
        assertEquals(150, image.getHeight());
        assertEquals(twelveDigits, decodeBarcode(image));
    }

    @Test
    void generate_valid11DigitText_calculatesCheckDigitAndReturnsImage() throws NotFoundException {
        String elevenDigits = "81001211009";

        BufferedImage image = upcService.generate(elevenDigits, 300, 150);

        assertNotNull(image);
        assertEquals(300, image.getWidth());
        assertEquals(150, image.getHeight());
        assertEquals("810012110099", decodeBarcode(image));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "12345", "1234567890123", "810012110090", "ABCDEFGHIJK"})
    void generate_invalidText_throwsIllegalArgumentException(String invalidText) {
        assertThrows(IllegalArgumentException.class, () -> upcService.generate(invalidText, 300, 150));
    }

    @Test
    void generate_nullText_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> upcService.generate(null, 300, 150));
    }

    @Test
    void generate_negativeDimensions_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> upcService.generate("810012110099", -1, 150));
        assertThrows(IllegalArgumentException.class, () -> upcService.generate("810012110099", 300, -1));
    }

    @Test
    void generate_delegatesToUpcaWriterWithExpectedFormat() {
        UPCAWriter writer = mock(UPCAWriter.class);
        BitMatrix matrix = new BitMatrix(10, 5);
        when(writer.encode("810012110099", BarcodeFormat.UPC_A, 10, 5)).thenReturn(matrix);

        UPCService service = new UPCService(writer);
        BufferedImage result = service.generate("810012110099", 10, 5);

        assertNotNull(result);
        assertEquals(10, result.getWidth());
        assertEquals(5, result.getHeight());
        verify(writer).encode("810012110099", BarcodeFormat.UPC_A, 10, 5);
    }

    private String decodeBarcode(BufferedImage image) throws NotFoundException {
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }
}
