package com.elleined.quickresponsecodeapi.config;

import com.google.zxing.oned.Code128Writer;
import com.google.zxing.oned.EAN13Writer;
import com.google.zxing.oned.UPCAWriter;
import com.google.zxing.pdf417.PDF417Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.BufferedImageHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;

import java.awt.image.BufferedImage;

@Configuration
public class ApplicationConfig {

    @Bean
    public Code128Writer code128Writer() {
        return new Code128Writer();
    }

    @Bean
    public EAN13Writer ean13Writer() {
        return new EAN13Writer();
    }

    @Bean
    public PDF417Writer pdf417Writer() {
        return new PDF417Writer();
    }

    @Bean
    public QRCodeWriter qrCodeWriter() {
        return new QRCodeWriter();
    }

    @Bean
    public UPCAWriter upcWriter() {
        return new UPCAWriter();
    }

    @Bean
    public HttpMessageConverter<BufferedImage> createImageHttpMessageConverter() {
        return new BufferedImageHttpMessageConverter();
    }
}
