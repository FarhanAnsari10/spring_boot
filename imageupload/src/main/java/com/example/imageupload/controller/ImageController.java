package com.example.imageupload.controller;

import com.example.imageupload.model.ImageModel;
import com.example.imageupload.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
public class ImageController {

    @Autowired
    private ImageService imageService;

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    @GetMapping("/")
    public String index(Model model) {
        List<ImageModel> images = imageService.getAllImages();
        model.addAttribute("images", images);
        
        boolean isConfigured = cloudName != null && !cloudName.trim().isEmpty() 
                            && apiKey != null && !apiKey.trim().isEmpty() 
                            && apiSecret != null && !apiSecret.trim().isEmpty();
        
        model.addAttribute("isConfigured", isConfigured);
        return "index";
    }

    @PostMapping("/upload")
    public String uploadImage(@RequestParam("base64Image") String base64Image,
                              @RequestParam("fileName") String fileName,
                              @RequestParam("name") String name,
                              RedirectAttributes redirectAttributes) {
        
        boolean isConfigured = cloudName != null && !cloudName.trim().isEmpty() 
                            && apiKey != null && !apiKey.trim().isEmpty() 
                            && apiSecret != null && !apiSecret.trim().isEmpty();
        
        if (!isConfigured) {
            redirectAttributes.addFlashAttribute("error", "Cloudinary credentials are not configured! Please configure them in application.properties.");
            return "redirect:/";
        }

        if (base64Image == null || base64Image.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a file to upload.");
            return "redirect:/";
        }

        try {
            ImageModel savedImage = imageService.uploadAndSave(base64Image, fileName, name);
            redirectAttributes.addFlashAttribute("success", "Image '" + savedImage.getName() + "' uploaded successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to upload image: " + e.getMessage());
        }

        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deleteImage(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            imageService.deleteImage(id);
            redirectAttributes.addFlashAttribute("success", "Image deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete image: " + e.getMessage());
        }
        return "redirect:/";
    }
}
