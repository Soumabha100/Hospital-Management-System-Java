package repository;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import model.Patient;

public class PatientRepository extends JsonFileRepository<Patient, Integer> {

    public PatientRepository() {
        this(Path.of("data", "patients.json"));
    }

    public PatientRepository(Path filePath) {
        super(Patient::getId, filePath, PatientRepository::toMap, PatientRepository::fromMap);
    }

    private static Map<String, Object> toMap(Patient patient) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", patient.getId());
        map.put("name", patient.getName());
        map.put("age", patient.getAge());
        map.put("phoneNo", patient.getPhoneNo());
        map.put("ailment", patient.getAilment());
        map.put("bloodGroup", patient.getBloodGroup());
        return map;
    }

    private static Patient fromMap(Map<String, String> map) {
        int id = Integer.parseInt(map.get("id"));
        String name = map.get("name");
        int age = Integer.parseInt(map.get("age"));
        String phoneNo = map.get("phoneNo");
        String ailment = map.get("ailment");
        String bloodGroup = map.get("bloodGroup");
        return new Patient(id, name, age, phoneNo, ailment, bloodGroup);
    }
}
