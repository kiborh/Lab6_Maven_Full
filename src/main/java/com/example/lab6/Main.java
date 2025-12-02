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
    }
}
