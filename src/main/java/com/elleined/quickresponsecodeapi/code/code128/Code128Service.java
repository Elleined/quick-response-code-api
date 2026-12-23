package com.elleined.quickresponsecodeapi.code.code128;

import com.elleined.quickresponsecodeapi.code.CodeService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class Code128Service implements CodeService {
    private final Code128Writer code128Writer;

    public Code128Service(Code128Writer code128Writer) {
        this.code128Writer = code128Writer;
    }

    @Override
    public BufferedImage generate(String text, int width, int height) {
        BitMatrix bitMatrix = code128Writer.encode(text, BarcodeFormat.CODE_128, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
}
