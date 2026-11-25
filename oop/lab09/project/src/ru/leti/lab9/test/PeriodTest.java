package ru.leti.lab9.test;

import static org.junit.Assert.*;

import org.junit.Test;
import ru.leti.lab9.HotelForm;
import ru.leti.lab9.StayPeriodException;

/**
 * Тесты проверки срока проживания и строки поиска:
 * checkPeriod, stayDays, checkGuestName.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 1.0
 */
public class PeriodTest {

    /** Проверяемый объект */
    private HotelForm hotel = new HotelForm();

    /**
     * Количество суток, в том числе с переходом через месяц.
     *
     * @throws Exception не ожидается
     */
    @Test
    public void testStayDays() throws Exception {
        assertEquals(5, hotel.stayDays("01.10.2026", "06.10.2026"));
        assertEquals(3, hotel.stayDays("30.10.2026", "02.11.2026"));
    }

    /**
     * Дата выезда раньше даты заезда.
     *
     * @throws Exception ожидается StayPeriodException
     */
    @Test(expected = StayPeriodException.class)
    public void testCheckPeriodOrder() throws Exception {
        hotel.checkPeriod("10.10.2026", "05.10.2026");
    }

    /**
     * Выезд в день заезда тоже ошибка.
     *
     * @throws Exception ожидается StayPeriodException
     */
    @Test(expected = StayPeriodException.class)
    public void testCheckPeriodSameDay() throws Exception {
        hotel.checkPeriod("05.10.2026", "05.10.2026");
    }

    /**
     * Несуществующая дата.
     *
     * @throws Exception ожидается StayPeriodException
     */
    @Test(expected = StayPeriodException.class)
    public void testCheckPeriodWrongDate() throws Exception {
        hotel.checkPeriod("30.02.2026", "03.03.2026");
    }

    /**
     * Неверный формат даты.
     *
     * @throws Exception ожидается StayPeriodException
     */
    @Test(expected = StayPeriodException.class)
    public void testCheckPeriodFormat() throws Exception {
        hotel.checkPeriod("1.10.2026", "2026-10-05");
    }

    /**
     * Допустимые строки поиска не вызывают исключения.
     */
    @Test
    public void testGuestNameOk() {
        hotel.checkGuestName("Иванова");
        hotel.checkGuestName("Римский-Корсаков");
        hotel.checkGuestName("");
    }

    /**
     * Цифры в фамилии.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testGuestNameDigits() {
        hotel.checkGuestName("Иванов2");
    }
}
