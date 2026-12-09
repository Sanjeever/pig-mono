package com.pig4cloud.pig.common.log.event;

import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

final class ThrowingMultipartFile implements MultipartFile {

    @Override
    public String getName() {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

    @Override
    public String getOriginalFilename() {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

    @Override
    public String getContentType() {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

    @Override
    public boolean isEmpty() {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

    @Override
    public long getSize() {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

    @Override
    public byte[] getBytes() throws IOException {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

    @Override
    public InputStream getInputStream() throws IOException {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {
        throw new AssertionError("MultipartFile should be filtered before serialization");
    }

}
