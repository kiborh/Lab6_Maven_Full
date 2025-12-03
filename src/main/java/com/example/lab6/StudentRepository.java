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

    // compare stream vs parallelStream: filter and count
    public long countGradeAboveStream(double threshold) {
        return items.stream().filter(s -> s.grade() > threshold).count();
    }

    public long countGradeAboveParallel(double threshold) {
        return items.parallelStream().filter(s -> s.grade() > threshold).count();
    }

    // compare stream vs parallelStream: sorted list
    public List<Student> topNByGradeStream(int n) {
        return items.stream()
                .sorted(Comparator.comparingDouble(Student::grade).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    public List<Student> topNByGradeParallel(int n) {
        return items.parallelStream()
                .sorted(Comparator.comparingDouble(Student::grade).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    // compare stream vs parallelStream: sum of grades
    public double sumGradesStream() {
        return items.stream().mapToDouble(Student::grade).sum();
    }

    public double sumGradesParallel() {
        return items.parallelStream().mapToDouble(Student::grade).sum();
    }

    // performance comparison with timing
    public static class PerformanceResult {
        public final long streamTime;
        public final long parallelTime;
        public final long streamResult;
        public final long parallelResult;

        public PerformanceResult(long streamTime, long parallelTime, long streamResult, long parallelResult) {
            this.streamTime = streamTime;
            this.parallelTime = parallelTime;
            this.streamResult = streamResult;
            this.parallelResult = parallelResult;
        }

        @Override
        public String toString() {
            return String.format("Stream time=%d ms, ParallelStream time=%d ms, Speedup=%.2fx",
                    streamTime, parallelTime, (double) streamTime / parallelTime);
        }
    }

    public PerformanceResult compareStreamPerformance(double threshold) {
        long t1 = System.nanoTime();
        long count1 = items.stream().filter(s -> s.grade() > threshold).count();
        long dt1 = System.nanoTime() - t1;

        long t2 = System.nanoTime();
        long count2 = items.parallelStream().filter(s -> s.grade() > threshold).count();
        long dt2 = System.nanoTime() - t2;

        return new PerformanceResult(dt1 / 1_000_000, dt2 / 1_000_000, count1, count2);
    }
}
