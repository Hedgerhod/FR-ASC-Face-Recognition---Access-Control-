package com.fracs.access_management_service.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class ZipService {

    /**
     * Creates a ZIP file containing the Excel template and sample face images
     * 
     * @param excelData the Excel file data as ByteArrayInputStream
     * @return ByteArrayInputStream containing the ZIP file
     * @throws IOException if there is an error creating the ZIP file
     */
    public ByteArrayInputStream createImportZip(ByteArrayInputStream excelData) throws IOException {
        ByteArrayOutputStream zipOut = new ByteArrayOutputStream();

        try (ZipOutputStream zip = new ZipOutputStream(zipOut)) {

            // Add Excel file to ZIP
            ZipEntry excelEntry = new ZipEntry("register_person.xlsx");
            zip.putNextEntry(excelEntry);

            byte[] excelBytes = excelData.readAllBytes();
            zip.write(excelBytes);
            zip.closeEntry();

            // Create face_images folder and add sample images
            addSampleImages(zip);

        }

        return new ByteArrayInputStream(zipOut.toByteArray());
    }

    private void addSampleImages(ZipOutputStream zip) throws IOException {
        // Create face_images directory entry
        ZipEntry faceImagesDir = new ZipEntry("face_images/");
        zip.putNextEntry(faceImagesDir);
        zip.closeEntry();

        // Add sample image file with placeholder content
        String[] sampleImageNames = {
                "sample_person.jpg"
        };

        for (String imageName : sampleImageNames) {
            ZipEntry imageEntry = new ZipEntry("face_images/" + imageName);
            zip.putNextEntry(imageEntry);

            // Try to read actual sample image from resources, otherwise create placeholder
            try {
                ClassPathResource imageResource = new ClassPathResource("sample-images/" + imageName);
                if (imageResource.exists()) {
                    try (InputStream imageStream = imageResource.getInputStream()) {
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = imageStream.read(buffer)) != -1) {
                            zip.write(buffer, 0, length);
                        }
                    }
                } else {
                    // Create placeholder text file if actual image doesn't exist
                    String placeholderContent = String.format(
                            "This is a placeholder for %s\n" +
                                    "Replace this file with an actual face image.\n" +
                                    "Supported formats: JPG, JPEG, PNG\n" +
                                    "Recommended size: 300x300 pixels or larger\n" +
                                    "File should contain a clear face photo for recognition.",
                            imageName);
                    zip.write(placeholderContent.getBytes());
                }
            } catch (Exception e) {
                // Create placeholder text file if there's any error
                String placeholderContent = String.format(
                        "This is a placeholder for %s\n" +
                                "Replace this file with an actual face image.\n" +
                                "Supported formats: JPG, JPEG, PNG\n" +
                                "Recommended size: 300x300 pixels or larger\n" +
                                "File should contain a clear face photo for recognition.",
                        imageName);
                zip.write(placeholderContent.getBytes());
            }

            zip.closeEntry();
        }

        // Add README file with instructions
        ZipEntry readmeEntry = new ZipEntry("face_images/README.txt");
        zip.putNextEntry(readmeEntry);

        String readmeContent = """
                Face Images Folder Instructions
                ===============================

                This folder should contain face images for registered persons.

                Image Requirements:
                - Supported formats: JPG, JPEG, PNG
                - Recommended minimum size: 300x300 pixels
                - Clear face visibility
                - Good lighting conditions
                - Front-facing photos preferred

                File Naming:
                - Use the file names specified in the FaceImageFiles column of the Excel sheet
                - Multiple images per person should be separated by commas
                - Example: sample_person.jpg

                Sample Image:
                - sample_person.jpg - Sample image template for any person

                Note: Replace the placeholder file with actual face images before importing.
                Use appropriate file names that match the FaceImageFiles column in your Excel data.
                """;

        zip.write(readmeContent.getBytes());
        zip.closeEntry();
    }
}
