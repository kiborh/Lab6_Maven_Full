package com.example.lab6;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.OptionalDouble;

public class GroupRepoTest {

    private GroupRepository repo;

    @BeforeEach
    void setUp() {
        repo = new GroupRepository();
    }

    // Tests for findByStudentCountRange
    @Test
    void testFindByStudentCountRangeNormal() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80))));
        repo.add(new Group("G2", List.of(new Student("B", 19, 85), new Student("C", 20, 90))));
        List<Group> res = repo.findByStudentCountRange(2, 3);
        assertEquals(1, res.size());
        assertEquals("G2", res.get(0).groupName());
    }

    @Test
    void testFindByStudentCountRangeEmpty() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80))));
        repo.add(new Group("G2", List.of(new Student("B", 19, 85))));
        List<Group> res = repo.findByStudentCountRange(5, 10);
        assertEquals(0, res.size());
    }

    @Test
    void testFindByStudentCountRangeAll() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80))));
        repo.add(new Group("G2", List.of(new Student("B", 19, 85), new Student("C", 20, 90))));
        repo.add(new Group("G3", List.of(new Student("D", 21, 75))));
        List<Group> res = repo.findByStudentCountRange(1, 3);
        assertEquals(3, res.size());
    }

    @Test
    void testFindByStudentCountRangeSingleStudent() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80))));
        repo.add(new Group("G2", List.of(new Student("B", 19, 85), new Student("C", 20, 90))));
        List<Group> res = repo.findByStudentCountRange(1, 1);
        assertEquals(1, res.size());
    }

    @Test
    void testFindByStudentCountRangeEmptyRepo() {
        List<Group> res = repo.findByStudentCountRange(1, 3);
        assertEquals(0, res.size());
    }

    @Test
    void testFindByStudentCountRangeBoundary() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80))));
        repo.add(new Group("G2", List.of(new Student("B", 19, 85), new Student("C", 20, 90))));
        repo.add(new Group("G3", List.of(
                new Student("D", 21, 75),
                new Student("E", 20, 88),
                new Student("F", 19, 92)
        )));
        List<Group> res = repo.findByStudentCountRange(2, 2);
        assertEquals(1, res.size());
    }

    // Tests for allStudentNames
    @Test
    void testAllStudentNamesNormal() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80), new Student("B", 19, 85))));
        repo.add(new Group("G2", List.of(new Student("B", 19, 85))));
        List<String> names = repo.allStudentNames();
        assertEquals(2, names.size());
        assertTrue(names.contains("A"));
        assertTrue(names.contains("B"));
    }

    @Test
    void testAllStudentNamesEmpty() {
        List<String> names = repo.allStudentNames();
        assertEquals(0, names.size());
    }

    @Test
    void testAllStudentNamesNoduplicates() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80))));
        repo.add(new Group("G2", List.of(new Student("A", 20, 85))));
        repo.add(new Group("G3", List.of(new Student("B", 21, 90))));
        List<String> names = repo.allStudentNames();
        // Should have distinct names
        long distinctCount = names.stream().distinct().count();
        assertEquals(distinctCount, names.size());
    }

    @Test
    void testAllStudentNamesSingleGroup() {
        repo.add(new Group("G1", List.of(
                new Student("A", 19, 80),
                new Student("B", 19, 85),
                new Student("C", 20, 90)
        )));
        List<String> names = repo.allStudentNames();
        assertEquals(3, names.size());
    }

    @Test
    void testAllStudentNamesMultipleGroups() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80))));
        repo.add(new Group("G2", List.of(new Student("B", 19, 85))));
        repo.add(new Group("G3", List.of(new Student("C", 20, 90))));
        List<String> names = repo.allStudentNames();
        assertEquals(3, names.size());
    }

    // Tests for stream vs parallelStream comparison
    @Test
    void testAllStudentNamesStreamVsParallel() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80), new Student("B", 19, 85))));
        repo.add(new Group("G2", List.of(new Student("C", 20, 90))));

        List<String> streamNames = repo.allStudentNamesStream();
        List<String> parallelNames = repo.allStudentNamesParallel();

        assertEquals(streamNames.size(), parallelNames.size());
        // Both should contain same elements (order might differ)
        streamNames.forEach(name -> assertTrue(parallelNames.contains(name)));
    }

    @Test
    void testAverageGradeStreamVsParallel() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80), new Student("B", 19, 90))));
        repo.add(new Group("G2", List.of(new Student("C", 20, 70))));

        OptionalDouble streamAvg = repo.averageGradeStream();
        OptionalDouble parallelAvg = repo.averageGradeParallel();

        assertTrue(streamAvg.isPresent());
        assertTrue(parallelAvg.isPresent());
        assertEquals(streamAvg.getAsDouble(), parallelAvg.getAsDouble());
        assertEquals(80.0, streamAvg.getAsDouble());
    }

    @Test
    void testAverageGradeStreamEmpty() {
        OptionalDouble avg = repo.averageGradeStream();
        assertFalse(avg.isPresent());
    }

    @Test
    void testAverageGradeParallelEmpty() {
        OptionalDouble avg = repo.averageGradeParallel();
        assertFalse(avg.isPresent());
    }

    @Test
    void testCountStudentsAboveGradeStreamVsParallel() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 80), new Student("B", 19, 70))));
        repo.add(new Group("G2", List.of(new Student("C", 20, 85), new Student("D", 21, 65))));

        long streamCount = repo.countStudentsAboveGradeStream(75);
        long parallelCount = repo.countStudentsAboveGradeParallel(75);

        assertEquals(streamCount, parallelCount);
        assertEquals(2, streamCount);
    }

    @Test
    void testCountStudentsAboveGradeStreamEmpty() {
        long count = repo.countStudentsAboveGradeStream(80);
        assertEquals(0, count);
    }

    @Test
    void testCountStudentsAboveGradeParallelEmpty() {
        long count = repo.countStudentsAboveGradeParallel(80);
        assertEquals(0, count);
    }

    @Test
    void testCountStudentsAboveGradeNone() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 50), new Student("B", 19, 60))));
        repo.add(new Group("G2", List.of(new Student("C", 20, 55))));

        long streamCount = repo.countStudentsAboveGradeStream(80);
        long parallelCount = repo.countStudentsAboveGradeParallel(80);

        assertEquals(0, streamCount);
        assertEquals(0, parallelCount);
    }

    @Test
    void testCountStudentsAboveGradeAll() {
        repo.add(new Group("G1", List.of(new Student("A", 19, 90), new Student("B", 19, 95))));
        repo.add(new Group("G2", List.of(new Student("C", 20, 85))));

        long streamCount = repo.countStudentsAboveGradeStream(80);
        long parallelCount = repo.countStudentsAboveGradeParallel(80);

        assertEquals(3, streamCount);
        assertEquals(3, parallelCount);
    }

    @Test
    void testStreamVsParallelLargeDataset() {
        // Create a large dataset
        for (int i = 0; i < 10; i++) {
            List<Student> students = new java.util.ArrayList<>();
            for (int j = 0; j < 10; j++) {
                students.add(new Student("S" + (i * 10 + j), 18 + (j % 10), 50 + ((i * 10 + j) % 50)));
            }
            repo.add(new Group("G" + i, students));
        }

        long streamCount = repo.countStudentsAboveGradeStream(70);
        long parallelCount = repo.countStudentsAboveGradeParallel(70);

        assertEquals(streamCount, parallelCount);
        assertTrue(streamCount > 0);
    }
}
