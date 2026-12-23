package com.elleined.quickresponsecodeapi.code.upc;

import org.jspecify.annotations.Nullable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;

@RestController
@RequestMapping("/upc")
public class UPCController {
    private final UPCService upcService;

    public UPCController(UPCService upcService) {
        this.upcService = upcService;
    }

    @GetMapping(value = "/generate", produces = MediaType.IMAGE_PNG_VALUE)
    public @Nullable BufferedImage generate(@RequestParam(value = "text", required = false, defaultValue = "810012110099") String text,
                                            @RequestParam(value = "width", required = false, defaultValue = "300") int width,
                                            @RequestParam(value = "height", required = false, defaultValue = "150") int height) {

        return upcService.generate(text, width, height);
    }
}
