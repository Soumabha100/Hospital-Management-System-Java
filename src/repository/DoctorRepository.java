package repository;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import model.Doctor;

public class DoctorRepository extends JsonFileRepository<Doctor, Integer> {

    public DoctorRepository() {
        this(Path.of("data", "doctors.json"));
    }

    public DoctorRepository(Path filePath) {
        super(Doctor::getId, filePath, DoctorRepository::toMap, DoctorRepository::fromMap);
    }

    private static Map<String, Object> toMap(Doctor doctor) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", doctor.getId());
        map.put("name", doctor.getName());
        map.put("age", doctor.getAge());
        map.put("phoneNo", doctor.getPhoneNo());
        map.put("specialization", doctor.getSpecialization());
        map.put("roomNumber", doctor.getRoomNumber());
        return map;
    }

    private static Doctor fromMap(Map<String, String> map) {
        int id = Integer.parseInt(map.get("id"));
        String name = map.get("name");
        int age = Integer.parseInt(map.get("age"));
        String phoneNo = map.get("phoneNo");
        String specialization = map.get("specialization");
        String roomNumber = map.get("roomNumber");
        return new Doctor(id, name, age, phoneNo, specialization, roomNumber);
    }
}
