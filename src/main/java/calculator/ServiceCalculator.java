package calculator;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public interface ServiceCalculator {
    Double calculateVacationPay(BigDecimal avgSalaryLast12Months,
                                    Integer vacationDays,
                                    LocalDate firstDayVacation);
}
