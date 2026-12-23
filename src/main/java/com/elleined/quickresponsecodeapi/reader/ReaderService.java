package com.elleined.quickresponsecodeapi.reader;

import com.google.zxing.NotFoundException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ReaderService {
    String read(MultipartFile file) throws IOException, NotFoundException;
}
