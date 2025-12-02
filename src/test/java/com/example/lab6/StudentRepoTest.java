package com.example.lab6;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class StudentRepoTest {

    @Test
    void testFindByGradeRange() {
        StudentRepository repo = new StudentRepository();
        repo.add(new Student("A",20,90));
        repo.add(new Student("B",21,70));
        repo.add(new Student("C",22,80));
        List<Student> res = repo.findByGradeRange(80,100);
        assertEquals(2, res.size());
    }

    @Test
    void testTopNByGrade() {
        StudentRepository repo = new StudentRepository();
        repo.add(new Student("X",20,60));
        repo.add(new Student("Y",20,100));
        repo.add(new Student("Z",20,90));
        List<Student> top = repo.topNByGrade(2);
        assertEquals(2, top.size());
        assertEquals("Y", top.get(0).name());
    }
}
