package model;

public abstract class Person {
    // Abstract Class for creating a Person
    private final int id;
    private String name;
    private int age;
    private String phoneNo;

    // Constructor for Object
    protected Person(int id, String name, int age, String phoneNo) {
        this.id = id;
        setName(name);
        setAge(age);
        setPhone(phoneNo);
    }

    // Getter and Setter Methods
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank: ");
        } else {
            this.name = name.trim();
        }
    }

    public void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120.");
        } else {
            this.age = age;
        }
    }

    public void setPhone(String phoneNo) {
        if (phoneNo == null || !phoneNo.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Phone no must be 10 digits!");
        } else {
            this.phoneNo = phoneNo;
        }
    }

    // To get the role for a person
    public abstract String getRole();

    // Summary of User Role
    public String summary() {
        return getRole() + " | ID: " + id + " | Name: " + name + " | Age: " + age + " | Phone No: " + phoneNo;
    }

}