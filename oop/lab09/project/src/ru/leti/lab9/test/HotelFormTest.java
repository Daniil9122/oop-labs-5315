package ru.leti.lab9.test;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;
import ru.leti.lab9.DuplicateRoomException;
import ru.leti.lab9.HotelForm;
import ru.leti.lab9.StayPeriodException;

/**
 * Тесты методов работы с номерами гостиницы:
 * checkRoom, addRoom, freeRooms, stayCost, roomInfo.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 1.0
 */
public class HotelFormTest {

    /** Проверяемый объект, создается перед каждым тестом */
    private HotelForm hotel;

    /** Создание нового объекта с начальными данными (5 номеров) */
    @Before
    public void setUp() {
        hotel = new HotelForm();
    }

    /**
     * Свободный номер без проживающего проходит проверку.
     *
     * @throws Exception не ожидается
     */
    @Test
    public void testCheckRoomFree() throws Exception {
        hotel.checkRoom(new String[]{"302", "Люкс", "4", "12000", "", "", ""}, -1);
    }

    /**
     * Повторяющийся номер комнаты.
     *
     * @throws Exception ожидается DuplicateRoomException
     */
    @Test(expected = DuplicateRoomException.class)
    public void testCheckRoomDuplicate() throws Exception {
        hotel.checkRoom(new String[]{"101", "Стандарт", "1", "2800", "", "", ""}, -1);
    }

    /**
     * При изменении записи ее собственный номер не считается повтором.
     *
     * @throws Exception не ожидается
     */
    @Test
    public void testCheckRoomSameRow() throws Exception {
        hotel.checkRoom(new String[]{"101", "Стандарт", "1", "3000", "", "", ""}, 0);
    }

    /**
     * Цена не число.
     *
     * @throws Exception ожидается NumberFormatException
     */
    @Test(expected = NumberFormatException.class)
    public void testCheckRoomPrice() throws Exception {
        hotel.checkRoom(new String[]{"401", "Люкс", "2", "дорого", "", "", ""}, -1);
    }

    /**
     * Даты указаны, а проживающего нет.
     *
     * @throws Exception ожидается StayPeriodException
     */
    @Test(expected = StayPeriodException.class)
    public void testCheckRoomDatesWithoutGuest() throws Exception {
        hotel.checkRoom(new String[]{"401", "Люкс", "2", "9000", "", "01.10.2026", "03.10.2026"}, -1);
    }

    /**
     * Добавление номера увеличивает число записей и свободных номеров.
     *
     * @throws Exception не ожидается
     */
    @Test
    public void testAddRoom() throws Exception {
        int before = hotel.getRooms().getRowCount();
        hotel.addRoom(new String[]{"302", "Люкс", "4", "12000", "", "", ""});
        assertEquals(before + 1, hotel.getRooms().getRowCount());
        assertEquals(2, hotel.freeRooms("Люкс"));
    }

    /**
     * Подсчет свободных номеров по категориям.
     */
    @Test
    public void testFreeRooms() {
        assertEquals("всего свободно", 2, hotel.freeRooms("Любая категория"));
        assertEquals("стандарт", 1, hotel.freeRooms("Стандарт"));
        assertEquals("улучшенный", 0, hotel.freeRooms("Улучшенный"));
    }

    /**
     * Стоимость проживания: 5 суток по 2800 и 7 суток по 3500; свободный номер - 0.
     *
     * @throws Exception не ожидается
     */
    @Test
    public void testStayCost() throws Exception {
        assertEquals(14000, hotel.stayCost(0));
        assertEquals(24500, hotel.stayCost(1));
        assertEquals(0, hotel.stayCost(2));
    }

    /**
     * Справка о занятом и о свободном номере.
     */
    @Test
    public void testRoomInfo() {
        String busy = hotel.roomInfo(3);
        assertTrue(busy.contains("Кузнецов Дмитрий Олегович"));
        assertTrue(busy.contains("3 сут."));
        assertTrue(busy.contains("14400 руб."));
        assertTrue(hotel.roomInfo(4).contains("свободен"));
    }
}
