package com.elleined.quickresponsecodeapi.code.pdf417;

import com.elleined.quickresponsecodeapi.code.GeneratorService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;

@Validated
@RestController
@RequestMapping("/pdf-417")
public class PDF417Controller {
    private final GeneratorService generatorService;

    public PDF417Controller(GeneratorService generatorService) {
        this.generatorService = generatorService;
    }

    @GetMapping(value = "/generate", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generate(@RequestParam("text") String text,
                                  @RequestParam(value = "width", required = false, defaultValue = "300") @Min(1) @Max(2000) int width,
                                  @RequestParam(value = "height", required = false, defaultValue = "150") @Min(1) @Max(2000) int height) throws WriterException {

        return generatorService.generate(text, BarcodeFormat.PDF_417, width, height);
    }
}
