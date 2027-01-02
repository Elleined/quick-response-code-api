package com.elleined.quickresponsecodeapi.code;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;

@Validated
@RestController
@RequestMapping("/generate")
public class GeneratorController {

    static final int MAX_TEXT_LENGTH = 4096;

    private final GeneratorService generatorService;

    public GeneratorController(GeneratorService generatorService) {
        this.generatorService = generatorService;
    }

    @GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generateQr(
            @RequestParam("text") @NotBlank @Size(max = MAX_TEXT_LENGTH) String text,
            @RequestParam(value = "width", required = false, defaultValue = "300") @Min(1) @Max(2000) int width,
            @RequestParam(value = "height", required = false, defaultValue = "150") @Min(1) @Max(2000) int height
    ) throws WriterException {
        return generateImage(text, BarcodeFormat.QR_CODE, width, height);
    }

    @GetMapping(value = "/code-128", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generateCode128(
            @RequestParam("text") @NotBlank @Size(max = MAX_TEXT_LENGTH) String text,
            @RequestParam(value = "width", required = false, defaultValue = "300") @Min(1) @Max(2000) int width,
            @RequestParam(value = "height", required = false, defaultValue = "150") @Min(1) @Max(2000) int height
    ) throws WriterException {
        return generateImage(text, BarcodeFormat.CODE_128, width, height);
    }

    @GetMapping(value = "/ean-13", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generateEan13(
            @RequestParam("text") @NotBlank @Size(max = MAX_TEXT_LENGTH) String text,
            @RequestParam(value = "width", required = false, defaultValue = "300") @Min(1) @Max(2000) int width,
            @RequestParam(value = "height", required = false, defaultValue = "150") @Min(1) @Max(2000) int height
    ) throws WriterException {
        return generateImage(text, BarcodeFormat.EAN_13, width, height);
    }

    @GetMapping(value = "/pdf-417", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generatePdf417(
            @RequestParam("text") @NotBlank @Size(max = MAX_TEXT_LENGTH) String text,
            @RequestParam(value = "width", required = false, defaultValue = "300") @Min(1) @Max(2000) int width,
            @RequestParam(value = "height", required = false, defaultValue = "150") @Min(1) @Max(2000) int height
    ) throws WriterException {
        return generateImage(text, BarcodeFormat.PDF_417, width, height);
    }

    @GetMapping(value = "/upc", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generateUpc(
            @RequestParam("text") @NotBlank @Size(max = MAX_TEXT_LENGTH) String text,
            @RequestParam(value = "width", required = false, defaultValue = "300") @Min(1) @Max(2000) int width,
            @RequestParam(value = "height", required = false, defaultValue = "150") @Min(1) @Max(2000) int height
    ) throws WriterException {
        return generateImage(text, BarcodeFormat.UPC_A, width, height);
    }

    private BufferedImage generateImage(String text, BarcodeFormat format, int width, int height) throws WriterException {
        return generatorService.generate(text, format, width, height);
    }
}
