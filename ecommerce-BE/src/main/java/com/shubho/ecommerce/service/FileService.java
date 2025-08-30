package com.shubho.ecommerce.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileService {
    String uploadImage(String uploadPath, MultipartFile imageFile) throws IOException;
}
