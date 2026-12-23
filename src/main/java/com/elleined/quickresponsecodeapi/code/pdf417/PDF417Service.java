package com.elleined.quickresponsecodeapi.code.pdf417;

import com.elleined.quickresponsecodeapi.code.GeneratorService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.pdf417.PDF417Writer;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class PDF417Service implements GeneratorService {

    private final PDF417Writer pdf417Writer;

    public PDF417Service(PDF417Writer pdf417Writer) {
        this.pdf417Writer = pdf417Writer;
    }

    @Override
    public BufferedImage generate(String text, int width, int height) throws WriterException {
        BitMatrix bitMatrix = pdf417Writer.encode(text, BarcodeFormat.PDF_417, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
}
