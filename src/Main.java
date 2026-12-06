import controller.HospitalController;
import java.util.Scanner;
import repository.DoctorRepository;
import repository.PatientRepository;
import view.ConsoleView;

public class Main {
    public static void main(String[] args) {
        PatientRepository patientRepository = new PatientRepository();
        DoctorRepository doctorRepository = new DoctorRepository();
        HospitalController controller = new HospitalController(patientRepository, doctorRepository);

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleView view = new ConsoleView(controller, scanner);
            view.start();
        }
    }
}
