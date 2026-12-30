package com.elleined.quickresponsecodeapi.reader;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

@Service
public class ReaderService {

    public String read(MultipartFile file) throws IOException, NotFoundException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        try (var in = file.getInputStream()) {
            BufferedImage bf = ImageIO.read(in);
            if (bf == null) {
                throw new IllegalArgumentException("Invalid or unsupported image file");
            }
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(
                    new BufferedImageLuminanceSource(bf)
            ));
            Result result = new MultiFormatReader().decode(bitmap);
            return result.getText();
        }
    }
}
