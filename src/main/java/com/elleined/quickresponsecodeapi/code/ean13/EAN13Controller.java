package com.elleined.quickresponsecodeapi.code.ean13;

import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;

@RestController
@RequestMapping("/ean-13")
public class EAN13Controller {

    private final EAN13Service ean13Service;

    public EAN13Controller(EAN13Service ean13Service) {
        this.ean13Service = ean13Service;
    }

    @GetMapping(value = "/generate", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generate(@RequestParam(value = "text", required = false, defaultValue = "810012110099") String text,
                                  @RequestParam(value = "width", required = false, defaultValue = "300") int width,
                                  @RequestParam(value = "height", required = false, defaultValue = "150") int height) {

        return ean13Service.generate(text, width, height);
    }
}
