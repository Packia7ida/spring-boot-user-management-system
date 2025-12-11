package org.example.service;

import org.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class DataService {

    private static final Logger log = LoggerFactory.getLogger(DataService.class);

    @Value("${import.path}")
    public String path;

    @Autowired
    private UserRepository userRepository;

    public File getFile(MultipartFile file) throws IOException {
        if (file.getOriginalFilename() != null) {
            Path tempPath = new File(String.valueOf(getFilePath(file))).toPath();
            Files.copy(file.getInputStream(), tempPath, StandardCopyOption.REPLACE_EXISTING);
            return new File(tempPath.toUri());
        } else {
            log.error("FAILED TO STORE UPLOADED FILE: File's original name is null.");
            return null;
        }
    }

    public File getFilePath(MultipartFile file) {
        File directory = new File(path + "/" + file.getOriginalFilename());
        try {
            directory.getParentFile().mkdirs();
            directory.setWritable(true, false);
            directory.setReadable(true, false);
            directory.setExecutable(true, false);
        } catch (Exception e) {
            log.info("FAILED TO CREATE FILE OR DIRECTORY .:{}", e.getMessage());
        }
        return directory;
    }
}
