package com.elleined.quickresponsecodeapi.config;

import com.google.zxing.MultiFormatWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.BufferedImageHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;

import java.awt.image.BufferedImage;

@Configuration
public class ApplicationConfig {

    @Bean
    public MultiFormatWriter multiFormatWriter() {
        return new MultiFormatWriter();
    }

    @Bean
    public HttpMessageConverter<BufferedImage> createImageHttpMessageConverter() {
        return new BufferedImageHttpMessageConverter();
    }
}
