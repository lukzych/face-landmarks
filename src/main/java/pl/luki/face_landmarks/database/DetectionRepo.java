package pl.luki.face_landmarks.database;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DetectionRepo extends JpaRepository<Detection, Long> {}