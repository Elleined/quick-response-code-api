package com.elleined.quickresponsecodeapi.code.upc;

import com.elleined.quickresponsecodeapi.code.GeneratorService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.UPCAWriter;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class UPCService implements GeneratorService {
    private final UPCAWriter upcaWriter;

    public UPCService(UPCAWriter upcaWriter) {
        this.upcaWriter = upcaWriter;
    }

    @Override
    public BufferedImage generate(String text, int width, int height) {
        BitMatrix bitMatrix = upcaWriter.encode(text, BarcodeFormat.UPC_A, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
}
