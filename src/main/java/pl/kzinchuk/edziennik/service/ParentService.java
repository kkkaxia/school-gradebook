package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateParentRequest;
import pl.kzinchuk.edziennik.model.Parent;
import pl.kzinchuk.edziennik.model.Student;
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

    // Metoda 1: Pobierz dzieci
    public Set<Student> getChildrenForParent(Long parentId) {
        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono rodzica o ID: " + parentId));
        return parent.getChildren();
    }

    // Metoda 2: Dodaj rodzica (ZMIENIONA)
    // Teraz przyjmuje DTO i przypisuje dzieci od razu
    public Parent addParent(CreateParentRequest request) {
        Parent parent = new Parent();
        // Przepisujemy dane z "pudełka" do encji
        parent.setFirstName(request.getFirstName());
        parent.setLastName(request.getLastName());
        parent.setEmail(request.getEmail());

        // Magia: Jeśli podano ID dzieci, szukamy ich w bazie i przypisujemy
        if (request.getStudentIds() != null && !request.getStudentIds().isEmpty()) {
            List<Student> children = studentRepository.findAllById(request.getStudentIds());
            parent.setChildren(new HashSet<>(children));
        }

        return parentRepository.save(parent);
    }


    public Parent updateParent(Long id, CreateParentRequest request) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono rodzica o ID: " + id));

        parent.setFirstName(request.getFirstName());
        parent.setLastName(request.getLastName());
        parent.setEmail(request.getEmail());

        // Aktualizacja listy dzieci
        if (request.getStudentIds() != null) {
            List<Student> children = studentRepository.findAllById(request.getStudentIds());
            parent.setChildren(new HashSet<>(children));
        }

        return parentRepository.save(parent);
    }

    public void deleteParent(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rodzic nie istnieje"));

        // 1. Odpinamy dzieci (Relacja ManyToMany/OneToMany)
        // To jest kluczowe! Nie usuwamy dzieci, tylko kasujemy powiązanie "Rodzic-Dziecko"
        // Dzięki temu Janek zostaje w szkole, nawet jak usuniemy konto jego taty.
        parent.getChildren().clear();
        parentRepository.save(parent); // Zapisujemy "pustego" rodzica (bez dzieci)

        // 2. Usuwamy rodzica
        // (Dzięki CascadeType.ALL w encji Parent, usunie się też jego AppUser/Login)
        parentRepository.delete(parent);
    }
}