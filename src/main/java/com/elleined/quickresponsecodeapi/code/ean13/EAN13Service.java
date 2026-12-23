package com.elleined.quickresponsecodeapi.code.ean13;

import com.elleined.quickresponsecodeapi.code.GeneratorService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.EAN13Writer;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class EAN13Service implements GeneratorService {
    private final EAN13Writer ean13Writer;

    public EAN13Service(EAN13Writer ean13Writer) {
        this.ean13Writer = ean13Writer;
    }

    @Override
    public BufferedImage generate(String text, int width, int height) {
        BitMatrix bitMatrix = ean13Writer.encode(text, BarcodeFormat.EAN_13, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
}
