import calculator.ServiceCalculatorImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(OutputCaptureExtension.class)
public class ServiceCalculatorTest {
    private final ServiceCalculatorImpl service = new ServiceCalculatorImpl();
    private final BigDecimal salary = new BigDecimal("100000.00");

    @Test
    void calculationOfTheAmountWithoutHolidayDay(CapturedOutput output) {
        LocalDate startDate = null;

        Double result = service.calculateVacationPay(salary, 14, startDate);
        assertNotNull(result);
        // 3981.80 получено путем расчета с учетом отсутствия праздничных дней.
        assertEquals(3981.80, result);
        assertThat(output.getOut())
                .contains("Пользователь не указал дату начала отпуска." +
                        " Расчет будет произведен на основе количества дней.");
    }

    @Test
    void calculationOfTheAmountForZeroHolidayDay(CapturedOutput output) {
        LocalDate startDate = LocalDate.of(2026, 8, 1); // 0 дней попадает на праздники.

        Double result = service.calculateVacationPay(salary, 14, startDate);

        assertNotNull(result);
        // 3981.80 получено путем расчета с учетом отсутствия праздничных дней.
        assertEquals(3981.80, result);
        assertThat(output.getOut())
                .contains("Пользователем была указана дата начала отпуска:" +
                        " 2026-08-01 Расчет будет произведен с учетом праздничных и перенесенных выходных дней.");
    }

    @Test
    void calculationOfTheAmountForOneHolidayDay(CapturedOutput output) {
        LocalDate startDate = LocalDate.of(2026, 5, 1); // 1 день попадает на праздники.

        Double result = service.calculateVacationPay(salary, 7, startDate);

        assertNotNull(result);
        // 1706.48 получено путем расчета с учетом вычета одного праздничного дня.
        assertEquals(1706.48, result);
        assertThat(output.getOut())
                .contains("Пользователем была указана дата начала отпуска:" +
                        " 2026-05-01 Расчет будет произведен с учетом праздничных и перенесенных выходных дней.");

    }

    @Test
    void numberOfVacationDaysCoincidesWithHolidays(CapturedOutput output) {
        LocalDate startDate = LocalDate.of(2026, 1, 1);

        Double result = service.calculateVacationPay(salary, 7, startDate);

        assertNotNull(result);
        assertEquals(0.00, result); // Для 7 дней отпуска.
        assertThat(output.getOut())
                .contains("Пользователем была указана дата начала отпуска:" +
                        " 2026-01-01 Расчет будет произведен с учетом праздничных и перенесенных выходных дней.");
        assertThat(output.getOut()).contains("Отпуск полностью пересекается с праздничными днями в связи" +
                " с чем расчет не может быть произведен. Пожалуйста выберете другие даты.");
    }
}
