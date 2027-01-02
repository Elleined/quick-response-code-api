package com.elleined.quickresponsecodeapi.reader;

import com.google.zxing.NotFoundException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping
public class ReaderController {
    private final ReaderService readerService;

    public ReaderController(ReaderService readerService) {
        this.readerService = readerService;
    }

    @PostMapping(value = "/read", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String read(@RequestPart("file") MultipartFile file) throws NotFoundException, IOException {
        return readerService.read(file);
    }
}
