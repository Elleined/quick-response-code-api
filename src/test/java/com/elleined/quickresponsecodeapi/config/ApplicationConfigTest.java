package com.elleined.quickresponsecodeapi.config;

import com.google.zxing.oned.Code128Writer;
import com.google.zxing.oned.EAN13Writer;
import com.google.zxing.oned.UPCAWriter;
import com.google.zxing.pdf417.PDF417Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.BufferedImageHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApplicationConfigTest {

    private final ApplicationConfig applicationConfig = new ApplicationConfig();

    @Test
    void code128Writer_returnsNonNullCode128Writer() {
        Code128Writer writer = applicationConfig.code128Writer();
        assertNotNull(writer);
        assertInstanceOf(Code128Writer.class, writer);
    }

    @Test
    void ean13Writer_returnsNonNullEan13Writer() {
        EAN13Writer writer = applicationConfig.ean13Writer();
        assertNotNull(writer);
        assertInstanceOf(EAN13Writer.class, writer);
    }

    @Test
    void pdf417Writer_returnsNonNullPdf417Writer() {
        PDF417Writer writer = applicationConfig.pdf417Writer();
        assertNotNull(writer);
        assertInstanceOf(PDF417Writer.class, writer);
    }

    @Test
    void qrCodeWriter_returnsNonNullQrCodeWriter() {
        QRCodeWriter writer = applicationConfig.qrCodeWriter();
        assertNotNull(writer);
        assertInstanceOf(QRCodeWriter.class, writer);
    }

    @Test
    void upcWriter_returnsNonNullUpcaWriter() {
        UPCAWriter writer = applicationConfig.upcWriter();
        assertNotNull(writer);
        assertInstanceOf(UPCAWriter.class, writer);
    }

    @Test
    void createImageHttpMessageConverter_returnsBufferedImageHttpMessageConverter() {
        HttpMessageConverter<BufferedImage> converter = applicationConfig.createImageHttpMessageConverter();
        assertNotNull(converter);
        assertInstanceOf(BufferedImageHttpMessageConverter.class, converter);
    }
}
