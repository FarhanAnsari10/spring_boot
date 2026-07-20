package com.example.imageupload.service.imp;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.imageupload.service.cloudinaryimageservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

@Service
public class cloudinaryimageimpl implements cloudinaryimageservice {

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public Map upload(String base64Image) throws IOException {
        if (base64Image == null || base64Image.trim().isEmpty()) {
            throw new IllegalArgumentException("Base64 image string cannot be empty");
        }
        // Upload base64 image data URI to Cloudinary
        return this.cloudinary.uploader().upload(base64Image, ObjectUtils.emptyMap());
    }

    @Override
    public Map delete(String publicId) throws IOException {
        if (publicId == null || publicId.trim().isEmpty()) {
            throw new IllegalArgumentException("Public ID cannot be null or empty");
        }
        // Delete image from Cloudinary
        return this.cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }
}
