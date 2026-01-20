package calculator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
public class Controller {
    private final ServiceCalculator serviceCalculator;

    @GetMapping("/calculate")
    public ResponseEntity<Double> calculateVacationPay(
            @RequestParam @Min(value = 1, message = "Средняя сумма отпускных не может быть меньше 1.0.")
            BigDecimal avgSalaryLast12Months,
            @RequestParam @Min(value = 1, message = "Продолжительность отпуска не может быть меньше 1-го дня.")
            Integer vacationDays,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate firstDayVacation) {

        log.info("Получен запрос на расчет отпускных для средней зарплаты: {}, на количество дней: {} и началом отпуска: {}",
                avgSalaryLast12Months,
                vacationDays,
                firstDayVacation);

        return ResponseEntity.ok(serviceCalculator.calculateVacationPay(avgSalaryLast12Months,
                vacationDays,
                firstDayVacation));
    }
}
