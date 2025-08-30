package com.shubho.ecommerce.service;


import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Override
    public String uploadImage(String uploadPath, MultipartFile imageFile) throws IOException {
        String originalFileName = imageFile.getOriginalFilename();
        if (originalFileName == null || originalFileName.isEmpty()) {
            throw new IOException("Original filename is empty");
        }

        //Generate a unique file name
        String randomId = UUID.randomUUID().toString();
        String fileName = randomId.concat(originalFileName.substring((originalFileName.lastIndexOf('.'))));
        String filePath = uploadPath + File.separator + fileName;

        // Convert relative path to absolute path within the application
        Path rootLocation = Paths.get(System.getProperty("user.dir"), uploadPath);
        // Create directories if they don't exist
        Files.createDirectories(rootLocation);

        Files.copy(imageFile.getInputStream(), Paths.get(filePath));
        return fileName;
    }
}
