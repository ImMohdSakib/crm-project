package com.sakib.crm.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ImageService {

    private static final String UPLOAD_DIR = "uploads/users/";

    public String saveUserImage(MultipartFile file) throws IOException {

        // unique filename
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path uploadPath = Paths.get(UPLOAD_DIR);
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());

        // ye URL DB me save hoga
        return "/uploads/users/" + fileName;
    }

    public void deleteImage(String imageUrl) throws IOException {

        if (imageUrl == null) return;

        // remove "/uploads/" part
        String filePath = imageUrl.replace("/uploads/", "uploads/");

        Path path = Paths.get(filePath);

        Files.deleteIfExists(path);
    }



    private static final String ASSIGNMENT_UPLOAD_DIR = "uploads/assignments/";

    public String saveAssignmentFile(MultipartFile file) throws IOException {
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path uploadPath = Paths.get(ASSIGNMENT_UPLOAD_DIR);
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());

        return "/uploads/assignments/" + fileName;
    }

}

