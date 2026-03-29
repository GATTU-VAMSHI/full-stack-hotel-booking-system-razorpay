package com.vamshi.luxuryhotel.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.vamshi.luxuryhotel.exception.OurException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class CloudinaryService {

    @Value("${cloudinary.cloud_name}")
    private String cloudName;

    @Value("${cloudinary.api_key}")
    private String apiKey;

    @Value("${cloudinary.api_secret}")
    private String apiSecret;

    public String saveImageToCloudinary(MultipartFile photo) {
        try {
            // Initialize Cloudinary client
            Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloudName,
                    "api_key", apiKey,
                    "api_secret", apiSecret,
                    "secure", true));

            // Upload the file
            // Note: Cloudinary handles the InputStream and metadata automatically
            Map uploadResult = cloudinary.uploader().upload(photo.getBytes(),
                    ObjectUtils.asMap("resource_type", "auto"));

            // Return the secure URL provided by Cloudinary
            return uploadResult.get("secure_url").toString();

        } catch (Exception e) {
            e.printStackTrace();
            throw new OurException("Unable to upload image to Cloudinary: " + e.getMessage());
        }
    }
}

















