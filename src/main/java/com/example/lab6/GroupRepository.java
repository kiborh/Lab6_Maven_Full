package com.example.lab6;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GroupRepository extends GenericRepository<Group> {
    private static final Logger log = LoggerFactory.getLogger(GroupRepository.class);

    public GroupRepository() {
        super(Group::groupName);
    }

    public List<Group> findByStudentCountRange(int min, int max) {
        log.info("findByStudentCountRange: {} - {}", min, max);
        return items.stream().filter(g -> {
            int c = g.studentsCount();
            return c >= min && c <= max;
        }).collect(Collectors.toList());
    }

    public List<String> allStudentNames() {
        log.info("allStudentNames()");
        return items.stream()
                .flatMap(g -> g.students().stream())
                .map(Student::name)
                .distinct()
                .collect(Collectors.toList());
    }

    // compare stream vs parallelStream: get all student names
    public List<String> allStudentNamesStream() {
        return items.stream()
                .flatMap(g -> g.students().stream())
                .map(Student::name)
                .distinct()
                .collect(Collectors.toList());
    }

    public List<String> allStudentNamesParallel() {
        return items.parallelStream()
                .flatMap(g -> g.students().stream())
                .map(Student::name)
                .distinct()
                .collect(Collectors.toList());
    }

    // compare stream vs parallelStream: average grade across all students
    public OptionalDouble averageGradeStream() {
        return items.stream()
                .flatMap(g -> g.students().stream())
                .mapToDouble(Student::grade)
                .average();
    }

    public OptionalDouble averageGradeParallel() {
        return items.parallelStream()
                .flatMap(g -> g.students().stream())
                .mapToDouble(Student::grade)
                .average();
    }

    // count students above threshold
    public long countStudentsAboveGradeStream(double threshold) {
        return items.stream()
                .flatMap(g -> g.students().stream())
                .filter(s -> s.grade() > threshold)
                .count();
    }

    public long countStudentsAboveGradeParallel(double threshold) {
        return items.parallelStream()
                .flatMap(g -> g.students().stream())
                .filter(s -> s.grade() > threshold)
                .count();
    }
}
