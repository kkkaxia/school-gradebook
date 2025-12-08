package pl.kzinchuk.edziennik.model; // Zmień na swój pakiet

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT") // Pozwala na dłuższe teksty uwag
    private String content;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // --- NOWE POLE ---
    private LocalDateTime editedAt;

    @Enumerated(EnumType.STRING)
    private NoteType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student; // Kogo dotyczy

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private Teacher teacher; // Kto wystawił

     @ManyToOne
     @JoinColumn(name = "lesson_id")
     private Lesson lesson;
}