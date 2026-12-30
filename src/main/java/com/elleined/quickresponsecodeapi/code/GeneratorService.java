package com.elleined.quickresponsecodeapi.code;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class GeneratorService {
    private final MultiFormatWriter multiFormatWriter;

    public GeneratorService(MultiFormatWriter multiFormatWriter) {
        this.multiFormatWriter = multiFormatWriter;
    }

    public BufferedImage generate(String text, BarcodeFormat format, int width, int height) throws WriterException {
        BitMatrix bitMatrix = multiFormatWriter.encode(text, format, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
}
