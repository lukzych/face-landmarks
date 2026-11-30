package pl.luki.face_landmarks.database;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pl.luki.face_landmarks.response.Point;

import java.time.Instant;
import java.util.List;

@Entity
public class Detection {

    @Id
    @GeneratedValue
    private Long id;

    private Instant createdAt = Instant.now();

    @JdbcTypeCode(SqlTypes.JSON)   
    private List<Point> points;

    protected Detection() {}

    public Detection(List<Point> points) {
        this.points = points;
    }

    public Long getId() { 
        return id; 
    }
    
    public Instant getCreatedAt() { 
        return createdAt; 
    }

    public List<Point> getPoints() { 
        return points; 
    }
}