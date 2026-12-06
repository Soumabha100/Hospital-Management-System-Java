package view;

import controller.HospitalController;
import java.util.List;
import java.util.Scanner;
import model.Doctor;
import model.Patient;

/**
 * Console-based user interface. Handles menus, input, and displaying results/errors.
 */
public class ConsoleView {
    private final HospitalController controller;
    private final Scanner input;

    public ConsoleView(HospitalController controller, Scanner input) {
        this.controller = controller;
        this.input = input;
    }

    public void start() {
        boolean running = true;

        System.out.println("========================================");
        System.out.println("       HOSPITAL MANAGEMENT SYSTEM       ");
        System.out.println("========================================");

        while (running) {
            System.out.println("\n1. Patient Management");
            System.out.println("2. Doctor Management");
            System.out.println("0. Exit");

            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> patientMenu();
                    case 2 -> doctorMenu();
                    case 0 -> {
                        running = false;
                        System.out.println("Thank you. Application closed.");
                    }
                    default -> System.out.println("Please select 0, 1 or 2.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void patientMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- PATIENT MENU ---");
            System.out.println("1. Add");
            System.out.println("2. View all");
            System.out.println("3. Search by ID");
            System.out.println("4. Update");
            System.out.println("5. Delete");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> addPatient();
                    case 2 -> showPatients(controller.getPatients());
                    case 3 -> {
                        int id = readInt("Patient ID: ");
                        System.out.println(controller.getPatient(id).summary());
                    }
                    case 4 -> updatePatient();
                    case 5 -> {
                        int id = readInt("Patient ID to delete: ");
                        controller.deletePatient(id);
                        System.out.println("Patient deleted.");
                    }
                    case 0 -> back = true;
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void doctorMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- DOCTOR MENU ---");
            System.out.println("1. Add");
            System.out.println("2. View all");
            System.out.println("3. Search by ID");
            System.out.println("4. Update");
            System.out.println("5. Delete");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> addDoctor();
                    case 2 -> showDoctors(controller.getDoctors());
                    case 3 -> {
                        int id = readInt("Doctor ID: ");
                        System.out.println(controller.getDoctor(id).summary());
                    }
                    case 4 -> updateDoctor();
                    case 5 -> {
                        int id = readInt("Doctor ID to delete: ");
                        controller.deleteDoctor(id);
                        System.out.println("Doctor deleted.");
                    }
                    case 0 -> back = true;
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void addPatient() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String ailment = readText("Ailment: ");
        String bloodGroup = readText("Blood group: ");

        Patient patient = new Patient(id, name, age, phone, ailment, bloodGroup);
        controller.addPatient(patient);
        System.out.println("Patient added successfully.");
    }

    private void updatePatient() {
        int id = readInt("Existing patient ID: ");
        Patient current = controller.getPatient(id);
        System.out.println("Current: " + current.summary());

        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String ailment = readText("New ailment: ");
        String bloodGroup = readText("New blood group: ");

        Patient updated = new Patient(id, name, age, phone, ailment, bloodGroup);
        controller.updatePatient(id, updated);
        System.out.println("Patient updated successfully.");
    }

    private void addDoctor() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String specialization = readText("Specialization: ");
        String roomNumber = readText("Room: ");

        Doctor doctor = new Doctor(id, name, age, phone, specialization, roomNumber);
        controller.addDoctor(doctor);
        System.out.println("Doctor added successfully.");
    }

    private void updateDoctor() {
        int id = readInt("Existing doctor ID: ");
        Doctor current = controller.getDoctor(id);
        System.out.println("Current: " + current.summary());

        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String specialization = readText("New specialization: ");
        String roomNumber = readText("New room: ");

        Doctor updated = new Doctor(id, name, age, phone, specialization, roomNumber);
        controller.updateDoctor(id, updated);
        System.out.println("Doctor updated successfully.");
    }

    private void showPatients(List<Patient> list) {
        if (list.isEmpty()) {
            System.out.println("No patient records.");
            return;
        }
        String border = "+------+--------------------+-----+------------+--------------------+-------+";
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-3s | %-10s | %-18s | %-5s |%n",
                "ID", "Name", "Age", "Phone", "Ailment", "Blood");
        System.out.println(border);
        for (Patient patient : list) {
            System.out.printf("| %-4d | %-18s | %-3d | %-10s | %-18s | %-5s |%n",
                    patient.getId(),
                    fit(patient.getName(), 18),
                    patient.getAge(),
                    patient.getPhoneNo(),
                    fit(patient.getAilment(), 18),
                    patient.getBloodGroup());
        }
        System.out.println(border);
    }

    private void showDoctors(List<Doctor> list) {
        if (list.isEmpty()) {
            System.out.println("No doctor records.");
            return;
        }
        String border = "+------+--------------------+-----+------------+--------------------+--------+";
        System.out.println(border);
        System.out.printf("| %-4s | %-18s | %-3s | %-10s | %-18s | %-6s |%n",
                "ID", "Name", "Age", "Phone", "Specialization", "Room");
        System.out.println(border);
        for (Doctor doctor : list) {
            System.out.printf("| %-4d | %-18s | %-3d | %-10s | %-18s | %-6s |%n",
                    doctor.getId(),
                    fit(doctor.getName(), 18),
                    doctor.getAge(),
                    doctor.getPhoneNo(),
                    fit(doctor.getSpecialization(), 18),
                    fit(doctor.getRoomNumber(), 6));
        }
        System.out.println(border);
    }

    private String fit(String text, int maxWidth) {
        if (text.length() <= maxWidth) {
            return text;
        }
        return text.substring(0, maxWidth - 3) + "...";
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be blank.");
        }
    }
}
