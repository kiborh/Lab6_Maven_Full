package com.example.lab6;
public record Student(String name, int age, double grade) implements Comparable<Student> {
    @Override
    public int compareTo(Student o) {
        return this.name.compareTo(o.name);
    }

    @Override
    public String toString() {
        return "Student[name=" + name + ", age=" + age + ", grade=" + grade + "]";
    }
}
