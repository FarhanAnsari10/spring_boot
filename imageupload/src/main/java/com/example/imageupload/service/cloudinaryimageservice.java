package com.example.imageupload.service;

import java.io.IOException;
import java.util.Map;

public interface cloudinaryimageservice {
    Map upload(String base64Image) throws IOException;
    Map delete(String publicId) throws IOException;
}
