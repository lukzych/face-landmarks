package pl.luki.face_landmarks.database;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DetectionRepo extends JpaRepository<Detection, Long> {

    @Query(value = "SELECT * FROM detection ORDER BY created_at DESC LIMIT 5", nativeQuery = true)
    List<Detection> find5Detections();
}