package com.heben.zen.fileserver;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RestController()
@RequestMapping("/uploads")
public class Uploads {
    @PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public boolean uploadProfilePicture(MultipartFile profile_picture, String filename) throws IOException {

//        // Get the original file name
//        String originalFileName = profile_picture.getOriginalFilename();
//        String new_name = String.format("%s-%s", LocalDateTime.now().toString() + originalFileName);
        String uploadFolder = "uploads";
        // Create the directory if it doesn't exist
        Path uploadPath = Paths.get(System.getProperty("user.dir"), uploadFolder);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        // Define the path of the file
        Path filePath = Paths.get(uploadPath.toString(), filename);

        // Save the file to the file system
        Files.write(filePath, profile_picture.getBytes());
        return true;
    }

    public void deleteProfilePicture(String filename) throws IOException {
        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        Path filePath = Paths.get(uploadDir, filename);
        Files.deleteIfExists(filePath);
    }

}
