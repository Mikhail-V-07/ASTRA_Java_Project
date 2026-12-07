package astra.model;

import java.util.Objects;

public class CrewMember
{
    private final int id;
    private String name;
    private int age;
    private char gender;
    private double height; // cm
    private double weight; // kg
    private String position; // for example medical officer or chief of some department

    public CrewMember(
            String name,
            int age,
            char gender,
            double height,
            double weight,
            String position
    ) {
        this(0, name, age, gender, height, weight, position);
    }

    public CrewMember(
            int id,
            String name,
            int age,
            char gender,
            double height,
            double weight,
            String position
    ) {
        if (id < 0) {
            throw new IllegalArgumentException("id must be positive");
        }
        validateName(name);
        validateAge(age);
        validateGender(gender);
        validatePositive(height, "height");
        validatePositive(weight, "weight");
        validatePosition(position);

        this.id = id;
        this.name = name.trim();
        this.age = age;
        this.gender = Character.toUpperCase(gender);
        this.height = height;
        this.weight = weight;
        this.position = position.trim();
    }

    // getters and setters method
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public char getGender() {
        return gender;
    }

    public double getHeight() {
        return height;
    }

    public double getWeight() {
        return weight;
    }

    public String getPosition() {
        return position;
    }

    public void setName(String name) {
        validateName(name);
        this.name = name.trim();
    }

    public void setAge(int age) {
        validateAge(age);
        this.age = age;
    }

    public void setGender(char gender) {
        validateGender(gender);
        this.gender = Character.toUpperCase(gender);
    }

    public void setHeight(double height) {
        validatePositive(height, "height");
        this.height = height;
    }

    public void setWeight(double weight) {
        validatePositive(weight, "weight");
        this.weight = weight;
    }

    public void setPosition(String position) {
        validatePosition(position);
        this.position = position.trim();
    }

    // so, here we check whether our astronaut is alright with their data
    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
    }

    private void validateAge(int age) {
        if (age <= 0) {
            throw new IllegalArgumentException("age must be positive");
        }
    }

    private void validateGender(char gender) {
        char normalized = Character.toUpperCase(gender);
        if (normalized != 'M' && normalized != 'F') {
            throw new IllegalArgumentException("gender must be 'M' or 'F'");
        }
    }

    private void validatePositive(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }

    private void validatePosition(String position) {
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("position must not be null or blank");
        }
    }


    // to compare two objects we use next methods, so if we create them with the same id, they will be two different
    // for our program
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CrewMember that)) {
            return false;
        }
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
