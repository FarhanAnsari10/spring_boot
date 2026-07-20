package com.example.imageupload.service.imp;

import com.example.imageupload.model.ImageModel;
import com.example.imageupload.repository.ImageRepository;
import com.example.imageupload.service.ImageService;
import com.example.imageupload.service.cloudinaryimageservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ImageServiceImpl implements ImageService {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private cloudinaryimageservice cloudinaryService;

    @Override
    public List<ImageModel> getAllImages() {
        return imageRepository.findAll();
    }

    @Override
    public ImageModel uploadAndSave(String base64Image, String fileName, String name) throws IOException {
        // Upload file to Cloudinary
        Map<?, ?> uploadResult = cloudinaryService.upload(base64Image);
        
        // Extract URL and Public ID
        String url = (String) uploadResult.get("secure_url");
        String publicId = (String) uploadResult.get("public_id");
        
        // Use filename if name is not provided
        String imageName = (name == null || name.trim().isEmpty()) ? fileName : name;

        // Save to database
        ImageModel image = new ImageModel();
        image.setName(imageName);
        image.setUrl(url);
        image.setPublicId(publicId);
        image.setUploadedAt(LocalDateTime.now());

        return imageRepository.save(image);
    }

    @Override
    public void deleteImage(Long id) throws IOException {
        Optional<ImageModel> optionalImage = imageRepository.findById(id);
        if (optionalImage.isPresent()) {
            ImageModel image = optionalImage.get();
            
            // Delete from Cloudinary if public ID exists
            if (image.getPublicId() != null && !image.getPublicId().isEmpty()) {
                cloudinaryService.delete(image.getPublicId());
            }
            
            // Delete from database
            imageRepository.delete(image);
        }
    }
}
