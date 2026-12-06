package controller;

import exceptions.RecordNotFoundException;
import interfaces.IRepository;
import java.util.List;
import model.Doctor;
import model.Patient;

/**
 * Coordinates actions between the ConsoleView and the repositories.
 */
public class HospitalController {
    private final IRepository<Patient, Integer> patients;
    private final IRepository<Doctor, Integer> doctors;

    public HospitalController(IRepository<Patient, Integer> patients, IRepository<Doctor, Integer> doctors) {
        this.patients = patients;
        this.doctors = doctors;
    }

    // --- Patient operations ---

    public void addPatient(Patient patient) {
        patients.save(patient);
    }

    public List<Patient> getPatients() {
        return patients.findAll();
    }

    public Patient getPatient(int id) {
        return patients.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Patient ID " + id + " was not found."));
    }

    public void updatePatient(int id, Patient updatedPatient) {
        patients.update(id, updatedPatient);
    }

    public void deletePatient(int id) {
        patients.delete(id);
    }

    // --- Doctor operations ---

    public void addDoctor(Doctor doctor) {
        doctors.save(doctor);
    }

    public List<Doctor> getDoctors() {
        return doctors.findAll();
    }

    public Doctor getDoctor(int id) {
        return doctors.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Doctor ID " + id + " was not found."));
    }

    public void updateDoctor(int id, Doctor updatedDoctor) {
        doctors.update(id, updatedDoctor);
    }

    public void deleteDoctor(int id) {
        doctors.delete(id);
    }
}
