package com.example.lab6;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Optional;

public class StudentRepoTest {

    private StudentRepository repo;

    @BeforeEach
    void setUp() {
        repo = new StudentRepository();
    }

    // Tests for findByName
    @Test
    void testFindByNameExists() {
        repo.add(new Student("Alice", 20, 90));
        repo.add(new Student("Bob", 21, 75));
        Optional<Student> result = repo.findByName("Alice");
        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().name());
    }

    @Test
    void testFindByNameNotExists() {
        repo.add(new Student("Alice", 20, 90));
        Optional<Student> result = repo.findByName("Charlie");
        assertFalse(result.isPresent());
    }

    @Test
    void testFindByNameEmptyRepo() {
        Optional<Student> result = repo.findByName("Alice");
        assertFalse(result.isPresent());
    }

    @Test
    void testFindByNameDuplicate() {
        repo.add(new Student("Alice", 20, 90));
        repo.add(new Student("Alice", 21, 85));
        Optional<Student> result = repo.findByName("Alice");
        assertTrue(result.isPresent());
    }

    // Tests for findByGradeRange
    @Test
    void testFindByGradeRangeNormal() {
        repo.add(new Student("A", 20, 90));
        repo.add(new Student("B", 21, 70));
        repo.add(new Student("C", 22, 80));
        List<Student> res = repo.findByGradeRange(80, 100);
        assertEquals(2, res.size());
    }

    @Test
    void testFindByGradeRangeEmpty() {
        repo.add(new Student("A", 20, 90));
        repo.add(new Student("B", 21, 70));
        List<Student> res = repo.findByGradeRange(95, 100);
        assertEquals(0, res.size());
    }

    @Test
    void testFindByGradeRangeAll() {
        repo.add(new Student("A", 20, 90));
        repo.add(new Student("B", 21, 70));
        repo.add(new Student("C", 22, 80));
        List<Student> res = repo.findByGradeRange(50, 100);
        assertEquals(3, res.size());
    }

    @Test
    void testFindByGradeRangeBoundary() {
        repo.add(new Student("A", 20, 80));
        repo.add(new Student("B", 21, 100));
        repo.add(new Student("C", 22, 79.9));
        List<Student> res = repo.findByGradeRange(80, 100);
        assertEquals(2, res.size());
    }

    @Test
    void testFindByGradeRangeEmptyRepo() {
        List<Student> res = repo.findByGradeRange(80, 100);
        assertEquals(0, res.size());
    }

    @Test
    void testFindByGradeRangeSingleValue() {
        repo.add(new Student("A", 20, 85));
        repo.add(new Student("B", 21, 85));
        List<Student> res = repo.findByGradeRange(85, 85);
        assertEquals(2, res.size());
    }

    // Tests for topNByGrade
    @Test
    void testTopNByGradeNormal() {
        repo.add(new Student("X", 20, 60));
        repo.add(new Student("Y", 20, 100));
        repo.add(new Student("Z", 20, 90));
        List<Student> top = repo.topNByGrade(2);
        assertEquals(2, top.size());
        assertEquals("Y", top.get(0).name());
        assertEquals("Z", top.get(1).name());
    }

    @Test
    void testTopNByGradeNGreaterThanSize() {
        repo.add(new Student("X", 20, 60));
        repo.add(new Student("Y", 20, 100));
        List<Student> top = repo.topNByGrade(5);
        assertEquals(2, top.size());
    }

    @Test
    void testTopNByGradeZero() {
        repo.add(new Student("X", 20, 60));
        repo.add(new Student("Y", 20, 100));
        List<Student> top = repo.topNByGrade(0);
        assertEquals(0, top.size());
    }

    @Test
    void testTopNByGradeEmptyRepo() {
        List<Student> top = repo.topNByGrade(2);
        assertEquals(0, top.size());
    }

    @Test
    void testTopNByGradeOne() {
        repo.add(new Student("X", 20, 60));
        repo.add(new Student("Y", 20, 100));
        repo.add(new Student("Z", 20, 90));
        List<Student> top = repo.topNByGrade(1);
        assertEquals(1, top.size());
        assertEquals("Y", top.get(0).name());
    }

    @Test
    void testTopNByGradeEqualGrades() {
        repo.add(new Student("A", 20, 85));
        repo.add(new Student("B", 20, 85));
        repo.add(new Student("C", 20, 85));
        List<Student> top = repo.topNByGrade(2);
        assertEquals(2, top.size());
    }

    // Tests for averageGrade
    @Test
    void testAverageGradeNormal() {
        repo.add(new Student("A", 20, 80));
        repo.add(new Student("B", 21, 90));
        repo.add(new Student("C", 22, 70));
        assertTrue(repo.averageGrade().isPresent());
        assertEquals(80.0, repo.averageGrade().getAsDouble());
    }

    @Test
    void testAverageGradeEmpty() {
        assertFalse(repo.averageGrade().isPresent());
    }

    @Test
    void testAverageGradeSingle() {
        repo.add(new Student("A", 20, 75.5));
        assertTrue(repo.averageGrade().isPresent());
        assertEquals(75.5, repo.averageGrade().getAsDouble());
    }

    @Test
    void testAverageGradeZero() {
        repo.add(new Student("A", 20, 0));
        repo.add(new Student("B", 21, 0));
        assertTrue(repo.averageGrade().isPresent());
        assertEquals(0.0, repo.averageGrade().getAsDouble());
    }

    // Tests for stream vs parallelStream comparison
    @Test
    void testCountGradeAboveStreamVsParallel() {
        repo.add(new Student("A", 20, 85));
        repo.add(new Student("B", 21, 70));
        repo.add(new Student("C", 22, 90));
        repo.add(new Student("D", 23, 75));

        long streamCount = repo.countGradeAboveStream(80);
        long parallelCount = repo.countGradeAboveParallel(80);

        assertEquals(streamCount, parallelCount);
        assertEquals(2, streamCount);
    }

    @Test
    void testCountGradeAboveStreamEmpty() {
        long count = repo.countGradeAboveStream(80);
        assertEquals(0, count);
    }

    @Test
    void testCountGradeAboveParallelEmpty() {
        long count = repo.countGradeAboveParallel(80);
        assertEquals(0, count);
    }

    @Test
    void testTopNByGradeStreamVsParallel() {
        repo.add(new Student("X", 20, 60));
        repo.add(new Student("Y", 20, 100));
        repo.add(new Student("Z", 20, 90));
        repo.add(new Student("W", 20, 85));

        List<Student> streamTop = repo.topNByGradeStream(2);
        List<Student> parallelTop = repo.topNByGradeParallel(2);

        assertEquals(streamTop.size(), parallelTop.size());
        assertEquals(2, streamTop.size());
        // Both should have the same students (though order might vary in parallel)
        assertEquals(100.0, streamTop.get(0).grade());
        assertEquals(100.0, parallelTop.get(0).grade());
    }

    @Test
    void testSumGradesStreamVsParallel() {
        repo.add(new Student("A", 20, 80));
        repo.add(new Student("B", 21, 90));
        repo.add(new Student("C", 22, 70));

        double streamSum = repo.sumGradesStream();
        double parallelSum = repo.sumGradesParallel();

        assertEquals(streamSum, parallelSum);
        assertEquals(240.0, streamSum);
    }

    @Test
    void testSumGradesStreamEmpty() {
        double sum = repo.sumGradesStream();
        assertEquals(0.0, sum);
    }

    @Test
    void testSumGradesParallelEmpty() {
        double sum = repo.sumGradesParallel();
        assertEquals(0.0, sum);
    }

    @Test
    void testCompareStreamPerformance() {
        for (int i = 0; i < 100; i++) {
            repo.add(new Student("S" + i, 18 + (i % 10), 50 + (i % 50)));
        }

        StudentRepository.PerformanceResult result = repo.compareStreamPerformance(70);
        assertEquals(result.streamResult, result.parallelResult);
        assertTrue(result.streamResult > 0);
    }

    @Test
    void testCompareStreamPerformanceLargeDataset() {
        for (int i = 0; i < 1000; i++) {
            repo.add(new Student("S" + i, 18 + (i % 10), 50 + (i % 50)));
        }

        StudentRepository.PerformanceResult result = repo.compareStreamPerformance(70);
        assertEquals(result.streamResult, result.parallelResult);
        assertTrue(result.streamTime >= 0);
        assertTrue(result.parallelTime >= 0);
    }
}
