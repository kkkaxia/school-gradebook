package pl.kzinchuk.edziennik.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToOne
    @JoinColumn(name = "supervisor_id")
    private Teacher supervisor;

    @OneToMany(mappedBy = "schoolClass")
    private List<Student> students;
}
