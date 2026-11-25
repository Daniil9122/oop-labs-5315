package ru.leti.lab2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Главная экранная форма программы администратора гостиницы.
 * Показывает номерной фонд гостиницы: номер, категорию, вместимость,
 * цену за сутки и сведения о проживающем.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 1.0
 */
public class HotelForm {

    /** Окно программы */
    private JFrame window;
    /** Модель данных таблицы номеров */
    private DefaultTableModel rooms;
    /** Таблица номеров */
    private JTable table;
    /** Полоса прокрутки таблицы */
    private JScrollPane scroll;
    /** Панель инструментов */
    private JToolBar tools;
    /** Кнопка "Открыть" */
    private JButton btnLoad;
    /** Кнопка "Сохранить" */
    private JButton btnSave;
    /** Кнопка "Заселить" (добавить запись) */
    private JButton btnAdd;
    /** Кнопка "Изменить" */
    private JButton btnEdit;
    /** Кнопка "Удалить" */
    private JButton btnDelete;
    /** Кнопка "Отчет" */
    private JButton btnReport;
    /** Выбор категории номера */
    private JComboBox<String> category;
    /** Флажок "только свободные" */
    private JCheckBox onlyFree;
    /** Поле ввода фамилии гостя */
    private JTextField guest;
    /** Кнопка "Найти" */
    private JButton btnFind;
    /** Строка состояния */
    private JLabel status;

    /** Заголовки столбцов таблицы */
    private String[] header = {"Номер", "Категория", "Мест", "Цена, руб.", "Проживающий", "Заезд", "Выезд"};

    /**
     * Создает панель инструментов с кнопками.
     * Кнопки имеют иконку и подпись.
     */
    private void createToolBar() {
        btnLoad = new JButton("Открыть", new ImageIcon("img/load.png"));
        btnSave = new JButton("Сохранить", new ImageIcon("img/store.png"));
        btnAdd = new JButton("Заселить", new ImageIcon("img/new.png"));
        btnEdit = new JButton("Изменить", new ImageIcon("img/change.png"));
        btnDelete = new JButton("Удалить", new ImageIcon("img/remove.png"));
        btnReport = new JButton("Отчет", new ImageIcon("img/report.png"));
        btnLoad.setToolTipText("Загрузить данные о номерах из файла");
        btnSave.setToolTipText("Сохранить данные о номерах в файл");
        btnAdd.setToolTipText("Добавить номер или заселить гостя");
        btnEdit.setToolTipText("Изменить данные выбранного номера");
        btnDelete.setToolTipText("Удалить выбранный номер");
        btnReport.setToolTipText("Сформировать отчет");
        tools = new JToolBar("Инструменты");
        tools.add(btnLoad);
        tools.add(btnSave);
        tools.addSeparator();
        tools.add(btnAdd);
        tools.add(btnEdit);
        tools.add(btnDelete);
        tools.addSeparator();
        tools.add(btnReport);
    }

    /**
     * Создает таблицу номеров с начальными данными и полосой прокрутки.
     */
    private void createTable() {
        String[][] data = {
            {"101", "Стандарт", "1", "2800", "Смирнов Алексей Петрович", "01.10.2026", "06.10.2026"},
            {"102", "Стандарт", "2", "3500", "Иванова Мария Сергеевна", "03.10.2026", "10.10.2026"},
            {"103", "Стандарт", "2", "3500", "", "", ""},
            {"201", "Улучшенный", "2", "4800", "Кузнецов Дмитрий Олегович", "05.10.2026", "08.10.2026"},
            {"301", "Люкс", "2", "9000", "", "", ""}
        };
        rooms = new DefaultTableModel(data, header);
        table = new JTable(rooms);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(40);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);
        scroll = new JScrollPane(table);
    }

    /**
     * Создает нижнюю панель: строку поиска и строку состояния.
     *
     * @return панель для размещения внизу окна
     */
    private JPanel createBottom() {
        category = new JComboBox<String>(new String[]{"Любая категория", "Стандарт", "Улучшенный", "Люкс"});
        onlyFree = new JCheckBox("только свободные");
        guest = new JTextField(15);
        btnFind = new JButton("Найти");
        JPanel find = new JPanel(new FlowLayout(FlowLayout.LEFT));
        find.add(category);
        find.add(onlyFree);
        find.add(new JLabel("Гость:"));
        find.add(guest);
        find.add(btnFind);
        status = new JLabel(" Номеров: " + rooms.getRowCount());
        status.setBorder(BorderFactory.createEtchedBorder());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(find, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        return bottom;
    }

    /**
     * Построение и отображение экранной формы.
     * Окно делится компоновщиком BorderLayout: сверху панель инструментов,
     * в центре таблица, снизу панель поиска и строка состояния.
     */
    public void show() {
        window = new JFrame("Гостиница - номерной фонд");
        window.setSize(860, 400);
        window.setLocation(100, 100);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        /** 1. Панель инструментов с кнопками */
        createToolBar();
        /** 2. Таблица номеров в полосе прокрутки */
        createTable();
        /** 3. Размещение частей формы по краям и в центре окна */
        window.setLayout(new BorderLayout());
        window.add(tools, BorderLayout.NORTH);
        window.add(scroll, BorderLayout.CENTER);
        window.add(createBottom(), BorderLayout.SOUTH);
        /** 4. Отображение окна */
        window.setVisible(true);
    }

    /**
     * Запуск программы.
     *
     * @param args не используются
     */
    public static void main(String[] args) {
        HotelForm form = new HotelForm();
        form.show();
    }
}
