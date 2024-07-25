package com.heben.zen.fileserver;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ListObjectsV2Result;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.amazonaws.util.IOUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.io.*;
import java.util.List;

@Configuration
@Profile("prod")
public class UploadsConfig {
    final AmazonS3  s3Client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
    final String bucketName = "zen-tutor-api-uploads";
    @Bean
    CommandLineRunner populatingProfilePictures() throws IOException {
        // Create uploads directory if it doesn't exist
        File uploadsDirectory = new File("uploads");
        if (!uploadsDirectory.exists()) {
            uploadsDirectory.mkdir();
        }
        // Get uploaded profile pictures from S3 bucket
        ListObjectsV2Result result = s3Client.listObjectsV2(bucketName);
        List<S3ObjectSummary> objects = result.getObjectSummaries();
        for (S3ObjectSummary os : objects) {
            System.out.println("* " + os.getKey());
            S3Object s3Object = s3Client.getObject(bucketName, os.getKey());
            S3ObjectInputStream profile_picture = s3Object.getObjectContent();
            // Save profile pictures to file system
            File profile_picture_file = new File("uploads/" + os.getKey());
            OutputStream outputStream = new FileOutputStream(profile_picture_file);

            // Copy the S3 Object to the file
            IOUtils.copy(profile_picture, outputStream);

            profile_picture.close();
            outputStream.close();
        }
        // Save profile pictures to file system

        return args -> {};
    }
}
