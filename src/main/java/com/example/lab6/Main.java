package com.example.lab6;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        StudentRepository srepo = new StudentRepository();
        srepo.add(new Student("Alex", 20, 95.5));
        srepo.add(new Student("Mary", 19, 88.0));
        srepo.add(new Student("Bob", 22, 75.3));
        srepo.add(new Student("Luke", 21, 82.0));

        System.out.println("--- All students ---");
        srepo.getAll().forEach(System.out::println);

        System.out.println("\n-- findByName('Mary') --");
        System.out.println(srepo.findByName("Mary").orElse(null));

        System.out.println("\n-- findByGradeRange(80, 100) --");
        srepo.findByGradeRange(80, 100).forEach(System.out::println);

        System.out.println("\n-- topNByGrade(2) --");
        srepo.topNByGrade(2).forEach(System.out::println);

        System.out.println("\n-- averageGrade() --");
        System.out.println(srepo.averageGrade().orElse(Double.NaN));

        // groups
        GroupRepository grepo = new GroupRepository();
        Group g1 = new Group("A1", List.of(new Student("Alice",18,90), new Student("Tom",20,70)));
        Group g2 = new Group("B2", List.of(new Student("Sam",19,85), new Student("Mary",19,88)));
        Group g3 = new Group("C3", List.of(new Student("Zoe",22,91)));
        grepo.add(g1); grepo.add(g2); grepo.add(g3);

        System.out.println("\n-- findByStudentCountRange(1,2) --");
        grepo.findByStudentCountRange(1,2).forEach(System.out::println);

        System.out.println("\n-- allStudentNames() --");
        grepo.allStudentNames().forEach(System.out::println);

        // flatten groups to students and use collect/reduce
        List<Student> allStudents = StudentRepository.flattenGroups(List.of(g1,g2,g3));
        System.out.println("\n-- flattened students --");
        allStudents.forEach(System.out::println);

        double sum = allStudents.stream().mapToDouble(Student::grade).reduce(0, Double::sum);
        System.out.println("\nSum of grades via reduce: " + sum);

        // compare stream vs parallelStream performance (simple timing)
        int N = 1_000_00;
        List<Student> bigList = new ArrayList<>();
        for (int i=0;i<N;i++) bigList.add(new Student("S"+i, 18 + (i%10), 50 + (i%50)));

        long t1 = System.nanoTime();
        long count1 = bigList.stream().filter(s -> s.grade() > 70).count();
        long dt1 = System.nanoTime() - t1;

        long t2 = System.nanoTime();
        long count2 = bigList.parallelStream().filter(s -> s.grade() > 70).count();
        long dt2 = System.nanoTime() - t2;

        System.out.println(String.format("\nStream count=%d time=%d ms", count1, dt1/1_000_000));
        System.out.println(String.format("ParallelStream count=%d time=%d ms", count2, dt2/1_000_000));

        // ========== NEW: Detailed comparison of stream vs parallelStream ==========
        System.out.println("\n========== STREAM VS PARALLELSTREAM COMPARISON ==========");

        // Create test repository with students
        StudentRepository testRepo = new StudentRepository();
        for (int i = 0; i < 100; i++) {
            testRepo.add(new Student("Student_" + i, 18 + (i % 10), 50 + (i % 50)));
        }

        System.out.println("\n--- Test 1: Count grades above threshold ---");
        long streamCount = testRepo.countGradeAboveStream(70);
        long parallelCount = testRepo.countGradeAboveParallel(70);
        System.out.println("Stream result: " + streamCount);
        System.out.println("ParallelStream result: " + parallelCount);
        System.out.println("Results match: " + (streamCount == parallelCount));

        System.out.println("\n--- Test 2: Top N by grade ---");
        List<Student> streamTop = testRepo.topNByGradeStream(3);
        List<Student> parallelTop = testRepo.topNByGradeParallel(3);
        System.out.println("Stream top 3:");
        streamTop.forEach(s -> System.out.println("  " + s));
        System.out.println("ParallelStream top 3:");
        parallelTop.forEach(s -> System.out.println("  " + s));

        System.out.println("\n--- Test 3: Sum of grades ---");
        double streamSum = testRepo.sumGradesStream();
        double parallelSum = testRepo.sumGradesParallel();
        System.out.println("Stream sum: " + streamSum);
        System.out.println("ParallelStream sum: " + parallelSum);
        System.out.println("Results match: " + (streamSum == parallelSum));

        System.out.println("\n--- Test 4: Performance comparison (larger dataset) ---");
        StudentRepository perfRepo = new StudentRepository();
        int largeN = 500_000;
        for (int i = 0; i < largeN; i++) {
            perfRepo.add(new Student("S" + i, 18 + (i % 10), 50 + (i % 50)));
        }

        StudentRepository.PerformanceResult perfResult = perfRepo.compareStreamPerformance(70);
        System.out.println("Dataset size: " + largeN);
        System.out.println(perfResult);
        System.out.println("Stream result matches ParallelStream: " + 
                (perfResult.streamResult == perfResult.parallelResult));

        // Group repository stream vs parallelStream tests
        System.out.println("\n========== GROUP STREAM VS PARALLELSTREAM COMPARISON ==========");

        GroupRepository testGroupRepo = new GroupRepository();
        for (int i = 0; i < 5; i++) {
            List<Student> groupStudents = new ArrayList<>();
            for (int j = 0; j < 10; j++) {
                groupStudents.add(new Student("G" + i + "_S" + j, 18 + (j % 5), 60 + ((i * 10 + j) % 40)));
            }
            testGroupRepo.add(new Group("Group_" + i, groupStudents));
        }

        System.out.println("\n--- Group Test 1: Average grade ---");
        OptionalDouble groupStreamAvg = testGroupRepo.averageGradeStream();
        OptionalDouble groupParallelAvg = testGroupRepo.averageGradeParallel();
        if (groupStreamAvg.isPresent()) {
            System.out.println("Stream average: " + groupStreamAvg.getAsDouble());
            System.out.println("ParallelStream average: " + groupParallelAvg.getAsDouble());
            System.out.println("Results match: " + (groupStreamAvg.getAsDouble() == groupParallelAvg.getAsDouble()));
        }

        System.out.println("\n--- Group Test 2: Count students above grade ---");
        long groupStreamCount = testGroupRepo.countStudentsAboveGradeStream(75);
        long groupParallelCount = testGroupRepo.countStudentsAboveGradeParallel(75);
        System.out.println("Stream count above 75: " + groupStreamCount);
        System.out.println("ParallelStream count above 75: " + groupParallelCount);
        System.out.println("Results match: " + (groupStreamCount == groupParallelCount));

        System.out.println("\n--- Group Test 3: All student names ---");
        List<String> groupStreamNames = testGroupRepo.allStudentNamesStream();
        List<String> groupParallelNames = testGroupRepo.allStudentNamesParallel();
        System.out.println("Stream names count: " + groupStreamNames.size());
        System.out.println("ParallelStream names count: " + groupParallelNames.size());
        System.out.println("Results have same size: " + (groupStreamNames.size() == groupParallelNames.size()));

        System.out.println("\n========== COMPARISON COMPLETE ==========");
    }
}
