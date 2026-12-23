package com.elleined.quickresponsecodeapi.code;

import com.google.zxing.WriterException;

import java.awt.image.BufferedImage;

public interface GeneratorService {
    BufferedImage generate(String text, int width, int height) throws WriterException;
}

