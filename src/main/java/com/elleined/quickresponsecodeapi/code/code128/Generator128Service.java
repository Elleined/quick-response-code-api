package com.elleined.quickresponsecodeapi.code.code128;

import com.elleined.quickresponsecodeapi.code.GeneratorService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class Generator128Service implements GeneratorService {
    private final Code128Writer code128Writer;

    public Generator128Service(Code128Writer code128Writer) {
        this.code128Writer = code128Writer;
    }

    @Override
    public BufferedImage generate(String text, int width, int height) {
        BitMatrix bitMatrix = code128Writer.encode(text, BarcodeFormat.CODE_128, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
}
