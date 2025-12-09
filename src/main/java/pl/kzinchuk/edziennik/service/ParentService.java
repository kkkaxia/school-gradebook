package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateParentRequest;
import pl.kzinchuk.edziennik.model.Parent;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.ParentRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ParentService {

    private final ParentRepository parentRepository;
    private final StudentRepository studentRepository;

    public Set<Student> getChildrenForParent(Long parentId) {
        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono rodzica"));
        return parent.getChildren();
    }

    // UPDATE
    public Parent updateParent(Long id, CreateParentRequest request) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono rodzica"));

        // 1. Aktualizacja danych w USERZE
        User user = parent.getUser();
        if (user != null) {
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
        }

        // 2. Aktualizacja dzieci
        if (request.getStudentIds() != null) {
            List<Student> children = studentRepository.findAllById(request.getStudentIds());
            parent.setChildren(new HashSet<>(children));
        }

        return parentRepository.save(parent);
    }

    public void deleteParent(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rodzic nie istnieje"));

        parent.getChildren().clear();
        parentRepository.save(parent);
        parentRepository.delete(parent);
    }
}