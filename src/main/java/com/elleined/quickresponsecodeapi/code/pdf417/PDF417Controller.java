package com.elleined.quickresponsecodeapi.code.pdf417;

import com.google.zxing.WriterException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;

@RestController
@RequestMapping("/pdf-417")
public class PDF417Controller {
    private final PDF417Service pdf417Service;

    public PDF417Controller(PDF417Service pdf417Service) {
        this.pdf417Service = pdf417Service;
    }

    @GetMapping(value = "/generate", produces = MediaType.IMAGE_PNG_VALUE)
    public BufferedImage generate(@RequestParam("text") String text,
                                  @RequestParam(value = "width", required = false, defaultValue = "300") int width,
                                  @RequestParam(value = "height", required = false, defaultValue = "150") int height) throws WriterException {

        return pdf417Service.generate(text, width, height);
    }
}
