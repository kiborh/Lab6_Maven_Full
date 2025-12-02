package com.example.lab6;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StudentRepository extends GenericRepository<Student> {
    private static final Logger log = LoggerFactory.getLogger(StudentRepository.class);

    public StudentRepository() {
        super(Student::name);
    }

    // find by name (exact)
    public Optional<Student> findByName(String name) {
        log.info("findByName: {}", name);
        return items.stream().filter(s -> s.name().equals(name)).findFirst();
    }

    // find by grade range [min, max]
    public List<Student> findByGradeRange(double min, double max) {
        log.info("findByGradeRange: {} - {}", min, max);
        return items.stream().filter(s -> s.grade() >= min && s.grade() <= max).collect(Collectors.toList());
    }

    // top N by grade
    public List<Student> topNByGrade(int n) {
        log.info("topNByGrade: {}", n);
        return items.stream().sorted(Comparator.comparingDouble(Student::grade).reversed()).limit(n).collect(Collectors.toList());
    }

    // use flatMap example: from groups to students (requires groups passed)
    public static List<Student> flattenGroups(List<Group> groups) {
        return groups.stream().flatMap(g -> g.students().stream()).collect(Collectors.toList());
    }

    // demo of reduce: average grade across repository
    public OptionalDouble averageGrade() {
        log.info("averageGrade()");
        return items.stream().mapToDouble(Student::grade).average();
    }
}
