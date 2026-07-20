package com.example.imageupload.service;

import com.example.imageupload.model.ImageModel;
import java.io.IOException;
import java.util.List;

public interface ImageService {
    List<ImageModel> getAllImages();
    ImageModel uploadAndSave(String base64Image, String fileName, String name) throws IOException;
    void deleteImage(Long id) throws IOException;
}
