package com.elleined.quickresponsecodeapi.config;

import com.google.zxing.MultiFormatWriter;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.BufferedImageHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApplicationConfigTest {

    private final ApplicationConfig applicationConfig = new ApplicationConfig();

    @Test
    void multiFormatWriter_returnsNonNullMultiFormatWriter() {
        MultiFormatWriter writer = applicationConfig.multiFormatWriter();

        assertNotNull(writer);
        assertInstanceOf(MultiFormatWriter.class, writer);
    }

    @Test
    void createImageHttpMessageConverter_returnsBufferedImageHttpMessageConverter() {
        HttpMessageConverter<BufferedImage> converter = applicationConfig.createImageHttpMessageConverter();

        assertNotNull(converter);
        assertInstanceOf(BufferedImageHttpMessageConverter.class, converter);
    }
}
