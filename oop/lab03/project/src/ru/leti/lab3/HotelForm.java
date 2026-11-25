package ru.leti.lab3;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Главная экранная форма программы администратора гостиницы.
 * К компонентам формы подключены слушатели событий.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 2.0
 */
public class HotelForm {

    /** Окно программы */
    private JFrame window;
    /** Модель данных таблицы номеров */
    private DefaultTableModel rooms;
    /** Таблица номеров */
    private JTable table;
    /** Сортировщик таблицы, через него задается фильтр строк */
    private TableRowSorter<DefaultTableModel> sorter;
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
    /** Категории номеров */
    private String[] categories = {"Стандарт", "Улучшенный", "Люкс"};

    /**
     * Создает панель инструментов с кнопками.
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
     * Ячейки таблицы не редактируются, изменение выполняется через окно ввода.
     */
    private void createTable() {
        String[][] data = {
            {"101", "Стандарт", "1", "2800", "Смирнов Алексей Петрович", "01.10.2026", "06.10.2026"},
            {"102", "Стандарт", "2", "3500", "Иванова Мария Сергеевна", "03.10.2026", "10.10.2026"},
            {"103", "Стандарт", "2", "3500", "", "", ""},
            {"201", "Улучшенный", "2", "4800", "Кузнецов Дмитрий Олегович", "05.10.2026", "08.10.2026"},
            {"301", "Люкс", "2", "9000", "", "", ""}
        };
        rooms = new DefaultTableModel(data, header) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(rooms);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(40);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);
        sorter = new TableRowSorter<DefaultTableModel>(rooms);
        table.setRowSorter(sorter);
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
     * Подключение слушателей событий к компонентам формы.
     */
    private void addListeners() {
        /**
         * ActionListener кнопки "Найти": применяет фильтр и сообщает,
         * сколько номеров найдено.
         */
        btnFind.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                applyFilter();
                JOptionPane.showMessageDialog(window, "Найдено номеров: " + table.getRowCount(),
                        "Поиск", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        /**
         * ItemListener флажка "только свободные": таблица сразу
         * перестраивается при установке или снятии флажка.
         */
        onlyFree.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                applyFilter();
            }
        });

        /**
         * KeyListener поля "Гость": таблица фильтруется по мере ввода фамилии.
         */
        guest.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter();
            }
        });

        /**
         * ListSelectionListener таблицы: при выборе строки в строке состояния
         * выводится справка о жильце номера или о том, что номер свободен.
         */
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                    status.setText(" " + roomInfo(table.convertRowIndexToModel(table.getSelectedRow())));
                }
            }
        });

        /**
         * ActionListener кнопки "Заселить": добавляет новую запись о номере.
         */
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String[] row = editDialog("Заселение / новый номер", new String[]{"", "Стандарт", "", "", "", "", ""});
                if (row != null) {
                    rooms.addRow(row);
                    showCount();
                }
            }
        });

        /**
         * ActionListener кнопки "Изменить": изменяет выбранную запись.
         */
        btnEdit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (table.getSelectedRow() < 0) {
                    JOptionPane.showMessageDialog(window, "Сначала выберите номер в таблице");
                    return;
                }
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                String[] old = new String[header.length];
                for (int i = 0; i < header.length; i++) {
                    old[i] = (String) rooms.getValueAt(r, i);
                }
                String[] row = editDialog("Изменение номера " + old[0], old);
                if (row != null) {
                    for (int i = 0; i < header.length; i++) {
                        rooms.setValueAt(row[i], r, i);
                    }
                    status.setText(" " + roomInfo(r));
                }
            }
        });

        /**
         * ActionListener кнопки "Удалить": после подтверждения удаляет номер.
         */
        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (table.getSelectedRow() < 0) {
                    JOptionPane.showMessageDialog(window, "Сначала выберите номер в таблице");
                    return;
                }
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                if (JOptionPane.showConfirmDialog(window, "Удалить номер " + rooms.getValueAt(r, 0) + "?",
                        "Удаление", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    rooms.removeRow(r);
                    showCount();
                }
            }
        });

        /**
         * WindowListener окна: перед закрытием программы запрашивается подтверждение.
         */
        window.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(window, "Завершить работу программы?",
                        "Выход", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
    }

    /**
     * Фильтрация таблицы по категории, занятости и фамилии гостя.
     */
    private void applyFilter() {
        final String cat = (String) category.getSelectedItem();
        final boolean free = onlyFree.isSelected();
        final String name = guest.getText().trim().toLowerCase();
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                if (!cat.equals("Любая категория") && !cat.equals(e.getStringValue(1))) {
                    return false;
                }
                if (free && e.getStringValue(4).length() > 0) {
                    return false;
                }
                return e.getStringValue(4).toLowerCase().contains(name);
            }
        });
        showCount();
    }

    /**
     * Выводит в строку состояния число показанных и свободных номеров.
     */
    private void showCount() {
        int free = 0;
        for (int i = 0; i < rooms.getRowCount(); i++) {
            if (((String) rooms.getValueAt(i, 4)).length() == 0) {
                free++;
            }
        }
        status.setText(" Показано номеров: " + table.getRowCount() + " из " + rooms.getRowCount()
                + ", свободно: " + free);
    }

    /**
     * Справка о номере: кто проживает, срок проживания и стоимость.
     *
     * @param r номер строки в модели таблицы
     * @return текст справки
     */
    private String roomInfo(int r) {
        String number = (String) rooms.getValueAt(r, 0);
        String name = (String) rooms.getValueAt(r, 4);
        if (name.length() == 0) {
            return "Номер " + number + " (" + rooms.getValueAt(r, 1) + ", мест: " + rooms.getValueAt(r, 2)
                    + ") свободен, цена " + rooms.getValueAt(r, 3) + " руб./сутки";
        }
        String text = "Номер " + number + ": " + name + ", с " + rooms.getValueAt(r, 5)
                + " по " + rooms.getValueAt(r, 6);
        try {
            SimpleDateFormat f = new SimpleDateFormat("dd.MM.yyyy");
            long days = (f.parse((String) rooms.getValueAt(r, 6)).getTime()
                    - f.parse((String) rooms.getValueAt(r, 5)).getTime()) / 86400000L;
            text += " (" + days + " сут.), к оплате " + days * Integer.parseInt((String) rooms.getValueAt(r, 3)) + " руб.";
        } catch (ParseException e) {
            text += " (даты введены неверно)";
        }
        return text;
    }

    /**
     * Окно ввода данных номера. Категория выбирается из списка.
     *
     * @param title заголовок окна
     * @param values начальные значения полей
     * @return введенные значения или null, если нажата "Отмена"
     */
    private String[] editDialog(String title, String[] values) {
        JPanel p = new JPanel(new GridLayout(header.length, 2, 4, 4));
        JTextField[] f = new JTextField[header.length];
        JComboBox<String> cat = new JComboBox<String>(categories);
        cat.setSelectedItem(values[1]);
        for (int i = 0; i < header.length; i++) {
            p.add(new JLabel(header[i]));
            if (i == 1) {
                p.add(cat);
            } else {
                f[i] = new JTextField(values[i], 18);
                p.add(f[i]);
            }
        }
        if (JOptionPane.showConfirmDialog(window, p, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return null;
        }
        String[] res = new String[header.length];
        for (int i = 0; i < header.length; i++) {
            res[i] = (i == 1) ? (String) cat.getSelectedItem() : f[i].getText().trim();
        }
        return res;
    }

    /**
     * Построение и отображение экранной формы.
     */
    public void show() {
        window = new JFrame("Гостиница - номерной фонд");
        window.setSize(860, 400);
        window.setLocation(100, 100);
        window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        /** 1. Панель инструментов с кнопками */
        createToolBar();
        /** 2. Таблица номеров в полосе прокрутки */
        createTable();
        /** 3. Размещение частей формы по краям и в центре окна */
        window.setLayout(new BorderLayout());
        window.add(tools, BorderLayout.NORTH);
        window.add(scroll, BorderLayout.CENTER);
        window.add(createBottom(), BorderLayout.SOUTH);
        /** 4. Подключение слушателей */
        addListeners();
        /** 5. Отображение окна */
        window.setVisible(true);
    }

    /**
     * Запуск программы.
     *
     * @param args не используются
     */
    public static void main(String[] args) {
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        HotelForm form = new HotelForm();
        form.show();
    }
}
