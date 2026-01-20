package calculator;

import de.jollyday.HolidayManager;
import de.jollyday.ManagerParameters;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Slf4j
@Service
public class ServiceCalculatorImpl implements ServiceCalculator {
    // Фиксированное расчетное число календарных дней за 12 месяцев.
    private static final BigDecimal AVERAGE_YEARLY_DAYS = new BigDecimal("351.60");
    // Библиотека с производственными календарями и поддержкой региона.
    private final HolidayManager manager = HolidayManager.getInstance(
            ManagerParameters.create("ru")
    );

    @Override
    public Double calculateVacationPay(BigDecimal avgSalaryLast12Months,  // Средняя зарплата.
                                       Integer vacationDays, // Количество дней отпуска.
                                       LocalDate firstDayVacation) { // Первая дата отпуска (опционально)
        int paidDays = vacationDays;
        BigDecimal vacationPay = BigDecimal.ZERO;

        if (firstDayVacation != null) {
            log.info("Пользователем была указана дата начала отпуска: {}.", firstDayVacation +
                    " Расчет будет произведен с учетом праздничных и перенесенных выходных дней.");

            int holidays = numberPublicHolidaysInInterval(firstDayVacation, vacationDays);
            paidDays = vacationDays - holidays;

        } else {
            log.info("Пользователь не указал дату начала отпуска. Расчет будет произведен на основе количества дней.");
        }

        if (paidDays <= 0) {
            log.info("Отпуск полностью пересекается с праздничными днями в связи с чем расчет не может быть произведен." +
                    " Пожалуйста выберете другие даты.");
        } else {
            vacationPay = avgSalaryLast12Months
                    .divide(AVERAGE_YEARLY_DAYS, 5, RoundingMode.HALF_UP) // деление
                    .multiply(BigDecimal.valueOf(paidDays)); // Умножение.
        }
        return vacationPay.setScale(2, RoundingMode.HALF_UP).doubleValue(); // Округление.;
    }

    private int numberPublicHolidaysInInterval(LocalDate firstDayVacation, Integer vacationDays) {
        LocalDate lastDay = firstDayVacation.plusDays(vacationDays);
        int count = manager.getHolidays(firstDayVacation, lastDay).size();

        // Добавляем пропущенные январские праздники из-за пропусков в библиотеке.
        LocalDate jan3 = LocalDate.of(LocalDate.now().getYear(), 1, 3);
        LocalDate jan4 = LocalDate.of(LocalDate.now().getYear(), 1, 4);

        if (!firstDayVacation.isAfter(jan3) && !lastDay.isBefore(jan3)) count++;
        if (!firstDayVacation.isAfter(jan4) && !lastDay.isBefore(jan4)) count++;

        return count;
    }
}

