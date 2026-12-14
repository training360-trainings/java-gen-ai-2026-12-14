package trainings.schedulings;

public class SchedulingNotFoundException extends RuntimeException {

    public SchedulingNotFoundException(String code) {
        super("No upcoming scheduling found with code: " + code);
    }
}
