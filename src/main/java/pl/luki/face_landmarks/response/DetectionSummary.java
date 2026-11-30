package pl.luki.face_landmarks.response;

import java.time.Instant;
import java.util.List;

public record DetectionSummary(Long id, Instant createdAt, List<Point> points) {}