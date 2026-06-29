package com.avi.aiimagegenerator.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppPropertiesTests {
    @Test
    void defaultsUploadDirectoryWhenConfigurationIsMissing() {
        AppProperties properties = new AppProperties(null, null, null, null, null);

        assertEquals("uploads", properties.uploadDir());
    }

    @Test
    void defaultsUploadDirectoryWhenConfigurationIsBlank() {
        AppProperties properties = new AppProperties(null, "  ", null, null, null);

        assertEquals("uploads", properties.uploadDir());
    }
}
