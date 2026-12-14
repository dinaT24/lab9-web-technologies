package kz.ektu.mwt.lab9.toleuzhanova.dina;

public class Student {
    private String fullName;
    private String group;
    private double score;

    public Student(String fullName, String group, double score) {
        this.fullName = fullName;
        this.group = group;
        this.score = score;
    }

    public String getFullName() {
        return fullName;
    }

    public String getGroup() {
        return group;
    }

    public double getScore() {
        return score;
    }

    @Override
    public String toString() {
        return fullName + " (" + group + ") - " + score;
    }
}
