package trainings.schedulings;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "schedulings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Scheduling {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String code;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    public Scheduling(String code, LocalDate startDate) {
        this.code = code;
        this.startDate = startDate;
    }
}
