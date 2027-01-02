package com.elleined.quickresponsecodeapi.code;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratorServiceTest {

    private final GeneratorService generatorService = new GeneratorService();

    @ParameterizedTest
    @CsvSource({
            "https://example.com, QR_CODE, 250, 250",
            "HELLO-128, CODE_128, 300, 150",
            "810012110099, EAN_13, 300, 150",
            "PDF-417-DATA, PDF_417, 300, 150",
            "012345678905, UPC_A, 300, 150"
    })
    void generate_validInput_returnsBufferedImage(String text, BarcodeFormat format, int width, int height) throws WriterException {
        // Act
        BufferedImage image = generatorService.generate(text, format, width, height);

        // Assert
        assertNotNull(image);
        if (format == BarcodeFormat.PDF_417) {
            assertTrue(image.getWidth() > 0 && image.getHeight() > 0);
        } else {
            assertEquals(width, image.getWidth());
            assertEquals(height, image.getHeight());
        }
    }

    @Test
    void generate_emptyText_throwsIllegalArgumentException() {
        // Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> generatorService.generate("", BarcodeFormat.QR_CODE, 300, 150));
    }

    @Test
    void generate_negativeDimensions_throwsIllegalArgumentException() {
        // Arrange
        String text = "https://example.com";

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> generatorService.generate(text, BarcodeFormat.QR_CODE, -10, -10));

        // Assert
        assertNotNull(ex.getMessage());
    }

    @Test
    void generate_invalidEan13Length_throwsIllegalArgumentException() {
        // Arrange
        String invalidEan13 = "12345";

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> generatorService.generate(invalidEan13, BarcodeFormat.EAN_13, 300, 150));

        // Assert
        assertNotNull(ex.getMessage());
    }
}
