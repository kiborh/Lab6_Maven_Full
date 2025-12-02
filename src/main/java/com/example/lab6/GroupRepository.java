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
}
