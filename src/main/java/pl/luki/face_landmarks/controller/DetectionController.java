package pl.luki.face_landmarks.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import pl.luki.face_landmarks.database.Detection;
import pl.luki.face_landmarks.database.DetectionRepo;
import pl.luki.face_landmarks.response.DetectionResult;
import pl.luki.face_landmarks.response.DetectionSummary;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import javax.imageio.ImageIO;
import java.util.List;

import pl.luki.face_landmarks.service.LandmarkService;



@RestController
@RequestMapping("/api")
public class DetectionController {
    
    private final LandmarkService landmarkService;
    private final DetectionRepo detectionRepository;


    public DetectionController(LandmarkService landmarkService, DetectionRepo detectionRepository) {
        this.landmarkService = landmarkService;
        this.detectionRepository = detectionRepository;
    }


    @PostMapping(path = "/detect", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<?> detect(@RequestParam("file") MultipartFile file) {
    try {
        byte[] bytes = file.getBytes();
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
        if (img == null) {
            return ResponseEntity.badRequest().body("Nieobsługiwany format zdjęcia");
        }

        DetectionResult result = landmarkService.detect(img);

        if (!result.faces().isEmpty()) {
            detectionRepository.save(new Detection(result.faces().get(0).points(), bytes));
        }

        return ResponseEntity.ok(result);
    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Błąd wykrywania: " + e.getMessage());
    }
}

    @GetMapping("/detections")
    public List<DetectionSummary> history() {
        return detectionRepository.find5Detections().stream()
                .map(d -> new DetectionSummary(d.getId(), d.getCreatedAt(), d.getPoints()))
                .toList();
    }

    @GetMapping(path = "/detections/{id}/image", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        return detectionRepository.findById(id)
                .filter(d -> d.getImage() != null)
                .map(d -> ResponseEntity.ok(d.getImage()))
                .orElse(ResponseEntity.notFound().build());
    }
}
