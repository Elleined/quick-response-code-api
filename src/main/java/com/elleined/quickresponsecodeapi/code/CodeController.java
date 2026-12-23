package com.elleined.quickresponsecodeapi.code;

import com.google.zxing.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping
public class CodeController {
    @GetMapping("/read")
    public String read(@RequestParam("source") String source) throws NotFoundException, IOException {
        return CodeService.read(source);
    }
}
