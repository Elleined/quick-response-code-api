package com.elleined.quickresponsecodeapi.code.code128;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.oned.Code128Writer;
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

class Generator128ServiceTest {

    private Generator128Service generator128Service;

    @BeforeEach
    void setUp() {
        generator128Service = new Generator128Service(new Code128Writer());
    }

    @Test
    void generate_validAlphanumericText_returnsDecodableImageWithExpectedDimensions() throws NotFoundException {
        String text = "ABC-12345";
        int width = 300;
        int height = 150;

        BufferedImage image = generator128Service.generate(text, width, height);

        assertNotNull(image);
        assertEquals(width, image.getWidth());
        assertEquals(height, image.getHeight());
        assertEquals(text, decodeBarcode(image));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0123456789", "hello world", "Code_128!@#"})
    void generate_validInputs_decodesToOriginalText(String text) throws NotFoundException {
        BufferedImage image = generator128Service.generate(text, 400, 120);

        assertNotNull(image);
        assertEquals(text, decodeBarcode(image));
    }

    @Test
    void generate_emptyText_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> generator128Service.generate("", 300, 150));
    }

    @Test
    void generate_nullText_throwsException() {
        assertThrows(NullPointerException.class, () -> generator128Service.generate(null, 300, 150));
    }

    @Test
    void generate_textExceedingMaxLength_throwsIllegalArgumentException() {
        String tooLong = "A".repeat(81);

        assertThrows(IllegalArgumentException.class, () -> generator128Service.generate(tooLong, 300, 150));
    }

    @Test
    void generate_negativeDimensions_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> generator128Service.generate("TEST", -1, 150));
        assertThrows(IllegalArgumentException.class, () -> generator128Service.generate("TEST", 300, -1));
    }

    @Test
    void generate_nonAsciiCharacters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> generator128Service.generate("héllo", 300, 150));
    }

    @Test
    void generate_delegatesToCode128WriterWithExpectedFormat() {
        Code128Writer writer = mock(Code128Writer.class);
        BitMatrix matrix = new BitMatrix(10, 5);
        when(writer.encode("DATA", BarcodeFormat.CODE_128, 10, 5)).thenReturn(matrix);

        Generator128Service service = new Generator128Service(writer);
        BufferedImage result = service.generate("DATA", 10, 5);

        assertNotNull(result);
        assertEquals(10, result.getWidth());
        assertEquals(5, result.getHeight());
        verify(writer).encode("DATA", BarcodeFormat.CODE_128, 10, 5);
    }

    private String decodeBarcode(BufferedImage image) throws NotFoundException {
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }
}
