package com.example.lab6;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class GroupRepoTest {

    @Test
    void testFindByStudentCountRange() {
        GroupRepository repo = new GroupRepository();
        repo.add(new Group("G1", List.of(new Student("A",19,80))));
        repo.add(new Group("G2", List.of(new Student("B",19,85), new Student("C",20,90))));
        List<Group> res = repo.findByStudentCountRange(2, 3);
        assertEquals(1, res.size());
    }

    @Test
    void testAllStudentNames() {
        GroupRepository repo = new GroupRepository();
        repo.add(new Group("G1", List.of(new Student("A",19,80), new Student("B",19,85))));
        repo.add(new Group("G2", List.of(new Student("B",19,85))));
        List<String> names = repo.allStudentNames();
        assertTrue(names.contains("A"));
        assertTrue(names.contains("B"));
    }
}
