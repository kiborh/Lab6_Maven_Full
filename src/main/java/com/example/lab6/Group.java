package com.example.lab6;
import java.util.List;
public record Group(String groupName, List<Student> students) implements Comparable<Group> {
    public int studentsCount() { return students == null ? 0 : students.size(); }
    @Override
    public int compareTo(Group o) {
        return this.groupName.compareTo(o.groupName);
    }

    @Override
    public String toString() {
        return "Group[name=" + groupName + ", count=" + studentsCount() + "]";
    }
}
