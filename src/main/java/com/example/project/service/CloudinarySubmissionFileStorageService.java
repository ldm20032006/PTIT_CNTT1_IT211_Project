package com.example.project.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudinarySubmissionFileStorageService implements SubmissionFileStorageService {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    @Override
    public String upload(MultipartFile file) {
        if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
            throw new RuntimeException("Cloudinary configuration is missing");
        }

        try {
            String timestamp = String.valueOf(Instant.now().getEpochSecond());
            String folder = "submissions";
            String signature = sign(Map.of(
                    "folder", folder,
                    "timestamp", timestamp
            ));

            String boundary = "----CodexBoundary" + UUID.randomUUID();
            byte[] body = buildMultipartBody(boundary, file, folder, timestamp, signature);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.cloudinary.com/v1_1/" + cloudName + "/auto/upload"))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Cloudinary upload failed: " + response.body());
            }

            Map<?, ?> payload = objectMapper.readValue(response.body(), Map.class);
            Object secureUrl = payload.get("secure_url");
            if (secureUrl == null) {
                throw new RuntimeException("Cloudinary did not return a secure URL");
            }
            return secureUrl.toString();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Cloudinary upload interrupted", ex);
        } catch (IOException ex) {
            throw new RuntimeException("Cloudinary upload failed", ex);
        }
    }

    private String sign(Map<String, String> params) {
        try {
            TreeMap<String, String> sorted = new TreeMap<>(params);
            StringBuilder data = new StringBuilder();
            sorted.forEach((key, value) -> {
                if (!value.isBlank()) {
                    if (!data.isEmpty()) {
                        data.append('&');
                    }
                    data.append(key).append('=').append(value);
                }
            });
            data.append(apiSecret);
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(data.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException("SHA-1 is not available", ex);
        }
    }

    private byte[] buildMultipartBody(
            String boundary,
            MultipartFile file,
            String folder,
            String timestamp,
            String signature) throws IOException {

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        writeTextPart(output, boundary, "folder", folder);
        writeTextPart(output, boundary, "timestamp", timestamp);
        writeTextPart(output, boundary, "api_key", apiKey);
        writeTextPart(output, boundary, "signature", signature);
        writeFilePart(output, boundary, file);
        output.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return output.toByteArray();
    }

    private void writeTextPart(ByteArrayOutputStream output, String boundary, String name, String value) throws IOException {
        output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        output.write((value + "\r\n").getBytes(StandardCharsets.UTF_8));
    }

    private void writeFilePart(ByteArrayOutputStream output, String boundary, MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename() == null ? "submission" : file.getOriginalFilename();
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(file.getBytes());
        output.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }
}
