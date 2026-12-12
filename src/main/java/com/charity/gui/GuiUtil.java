package com.charity.gui;

import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Component;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class GuiUtil {

    private static final Color BACKGROUND = new Color(242, 246, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color PRIMARY = new Color(28, 104, 119);
    private static final Color DANGER = new Color(176, 55, 62);
    private static final Color TEXT = new Color(38, 51, 65);
    private static final Color BORDER = new Color(214, 223, 231);
    private static final Color ROW_ALT = new Color(246, 249, 251);

    private GuiUtil() {}

    public static void configureTheme() {
        Font regular = new Font(Font.DIALOG, Font.PLAIN, 14);
        Font bold = regular.deriveFont(Font.BOLD);
        UIManager.put("defaultFont", regular);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.font", bold);
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.disabledText", new Color(225, 232, 237));
        UIManager.put("TextField.font", regular);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextArea.font", regular);
        UIManager.put("TextArea.background", SURFACE);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("ComboBox.font", regular);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("Table.font", regular);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.selectionBackground", new Color(205, 231, 235));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.font", bold);
        UIManager.put("TableHeader.background", PRIMARY);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TabbedPane.font", bold);
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("OptionPane.messageFont", regular);
        UIManager.put("OptionPane.buttonFont", bold);
    }

    public static void styleComponentTree(Component component) {
        styleComponent(component);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                styleComponentTree(child);
            }
        }
    }

    private static void styleComponent(Component component) {
        component.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        component.setForeground(TEXT);
        if (component instanceof JComponent swingComponent) {
            swingComponent.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        }

        if (component instanceof JPanel panel) {
            panel.setBackground(SURFACE);
        } else if (component instanceof JLabel label) {
            label.setForeground(TEXT);
        } else if (component instanceof JButton button) {
            boolean danger = button.getText() != null && button.getText().contains("حذف");
            boolean secondary = button.getText() != null
                    && (button.getText().contains("مسح") || button.getText().contains("تحديث"));
            button.setUI(new BasicButtonUI());
            button.setBackground(danger ? DANGER : secondary ? new Color(83, 105, 124) : PRIMARY);
            button.setForeground(Color.WHITE);
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBorderPainted(true);
            button.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(danger ? new Color(145, 39, 45)
                            : secondary ? new Color(65, 83, 98) : new Color(20, 84, 98)),
                    new EmptyBorder(8, 12, 8, 12)));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension preferred = button.getPreferredSize();
            button.setPreferredSize(new Dimension(preferred.width, Math.max(38, preferred.height)));
        } else if (component instanceof JComboBox<?> comboBox) {
            comboBox.setBackground(SURFACE);
            comboBox.setForeground(TEXT);
            comboBox.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
            comboBox.setBorder(new LineBorder(BORDER));
            Dimension preferred = comboBox.getPreferredSize();
            comboBox.setPreferredSize(new Dimension(preferred.width, Math.max(36, preferred.height)));
        } else if (component instanceof javax.swing.text.JTextComponent textComponent) {
            textComponent.setBackground(SURFACE);
            textComponent.setForeground(TEXT);
            textComponent.setCaretColor(PRIMARY);
            textComponent.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
            textComponent.setBorder(new javax.swing.border.CompoundBorder(
                    new LineBorder(BORDER), new EmptyBorder(7, 9, 7, 9)));
            if (textComponent instanceof javax.swing.JTextField) {
                Dimension preferred = textComponent.getPreferredSize();
                textComponent.setPreferredSize(new Dimension(preferred.width, Math.max(36, preferred.height)));
            }
        } else if (component instanceof JTable table) {
            styleTable(table);
        } else if (component instanceof JScrollPane scrollPane) {
            scrollPane.setBorder(new LineBorder(BORDER));
            scrollPane.getViewport().setBackground(SURFACE);
        } else if (component instanceof JTabbedPane tabbedPane) {
            tabbedPane.setBackground(BACKGROUND);
            tabbedPane.setForeground(TEXT);
            tabbedPane.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
        }
    }

    private static void styleTable(JTable table) {
        table.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setSelectionBackground(new Color(205, 231, 235));
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.setRowHeight(34);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setHorizontalAlignment(JLabel.RIGHT);
                setBorder(new EmptyBorder(0, 9, 0, 9));
                if (selected) {
                    setBackground(source.getSelectionBackground());
                    setForeground(source.getSelectionForeground());
                } else {
                    setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                    setForeground(TEXT);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(Number.class, cellRenderer);
        table.setDefaultRenderer(java.math.BigDecimal.class, cellRenderer);

        if (table.getTableHeader() != null) {
            table.getTableHeader().setFont(new Font(Font.DIALOG, Font.BOLD, 14));
            table.getTableHeader().setBackground(PRIMARY);
            table.getTableHeader().setForeground(Color.WHITE);
            table.getTableHeader().setOpaque(true);
            table.getTableHeader().setPreferredSize(new Dimension(0, 40));
            table.getTableHeader().setReorderingAllowed(false);
            DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
            headerRenderer.setHorizontalAlignment(JLabel.RIGHT);
            headerRenderer.setBackground(PRIMARY);
            headerRenderer.setForeground(Color.WHITE);
            headerRenderer.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
            headerRenderer.setBorder(new EmptyBorder(0, 9, 0, 9));
            table.getTableHeader().setDefaultRenderer(headerRenderer);
        }
    }

    // ---------- رسائل ----------
    public static void showError(Component parent, Exception e) {
        String message = e.getMessage();
        if (message == null || message.isBlank()) {
            message = "حدث خطأ غير متوقع";
        } else {
            message = translateError(message);
        }
        JOptionPane.showMessageDialog(parent, message, "خطأ", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "معلومات", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        Object[] options = {"نعم", "لا"};
        return JOptionPane.showOptionDialog(parent, message, "تأكيد",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                options, options[1]) == 0;
    }

    private static String translateError(String message) {
        Map<String, String> translations = Map.ofEntries(
                Map.entry("Name", "الاسم"),
                Map.entry("National ID", "الرقم القومي"),
                Map.entry("Country", "الدولة"),
                Map.entry("City", "المدينة"),
                Map.entry("Donor ID", "رقم المتبرع"),
                Map.entry("Volunteer ID", "رقم المتطوع"),
                Map.entry("Beneficiary ID", "رقم المستفيد"),
                Map.entry("Donation ID", "رقم التبرع"),
                Map.entry("Amount", "المبلغ"),
                Map.entry("Currency", "العملة"),
                Map.entry("Payment method", "طريقة الدفع"),
                Map.entry("Description", "الوصف"),
                Map.entry("Used amount", "المبلغ المستخدم"),
                Map.entry("ID", "الرقم"),
                Map.entry("Name is required", "حقل الاسم مطلوب"),
                Map.entry("At least one beneficiary ID is required", "يجب إدخال رقم مستفيد واحد على الأقل"),
                Map.entry("Volunteer not found", "لم يتم العثور على المتطوع"),
                Map.entry("Beneficiary not found", "لم يتم العثور على المستفيد"),
                Map.entry("Donation not found", "لم يتم العثور على التبرع"),
                Map.entry("Aid not found", "لم يتم العثور على المساعدة"),
                Map.entry("Donor not found", "لم يتم العثور على المتبرع"),
                Map.entry("Select a row first", "اختر سجلًا من الجدول أولًا"),
                Map.entry("Amount must be greater than zero", "يجب أن يكون المبلغ أكبر من صفر"),
                Map.entry("Donation amount must be greater than zero", "يجب أن يكون مبلغ التبرع أكبر من صفر"),
                Map.entry("Total used donations cannot exceed aid amount", "إجمالي التبرعات المستخدمة لا يمكن أن يتجاوز مبلغ المساعدة"),
                Map.entry("Financial donation amount is required", "مبلغ التبرع المالي مطلوب"),
                Map.entry("Financial aid amount is required", "مبلغ المساعدة المالية مطلوب"),
                Map.entry("Donation type cannot be null", "نوع التبرع مطلوب"),
                Map.entry("Aid type is required", "نوع المساعدة مطلوب"),
                Map.entry("Aid type cannot be null", "نوع المساعدة مطلوب"),
                Map.entry("Donation date is required", "تاريخ التبرع مطلوب"),
                Map.entry("Invalid donor ID", "رقم المتبرع غير صالح"),
                Map.entry("Invalid volunteer ID", "رقم المتطوع غير صالح"),
                Map.entry("Invalid donation link", "رابط التبرع غير صالح"),
                Map.entry("Donation ID must be greater than zero", "يجب أن يكون رقم التبرع أكبر من صفر"),
                Map.entry("Used amount must be greater than zero", "يجب أن يكون المبلغ المستخدم أكبر من صفر"),
                Map.entry("Phone already exists", "رقم الهاتف مُسجل بالفعل"),
                Map.entry("Financial aid must have valid donation amounts", "يجب تحديد مبالغ صالحة للتبرعات المرتبطة بالمساعدة المالية"),
                Map.entry("Insert donor failed", "فشلت إضافة المتبرع"),
                Map.entry("Update donor failed", "فشل تحديث بيانات المتبرع"),
                Map.entry("Delete donor failed", "فشل حذف المتبرع"),
                Map.entry("Load donors failed", "فشل تحميل بيانات المتبرعين"),
                Map.entry("Count donors failed", "فشل حساب عدد المتبرعين"),
                Map.entry("Insert volunteer failed", "فشلت إضافة المتطوع"),
                Map.entry("Update volunteer failed", "فشل تحديث بيانات المتطوع"),
                Map.entry("Delete volunteer failed", "فشل حذف المتطوع"),
                Map.entry("Load volunteers failed", "فشل تحميل بيانات المتطوعين"),
                Map.entry("Insert beneficiary failed", "فشلت إضافة المستفيد"),
                Map.entry("Update beneficiary failed", "فشل تحديث بيانات المستفيد"),
                Map.entry("Delete beneficiary failed", "فشل حذف المستفيد"),
                Map.entry("Load beneficiaries failed", "فشل تحميل بيانات المستفيدين"),
                Map.entry("Count beneficiaries failed", "فشل حساب عدد المستفيدين"),
                Map.entry("Insert donation failed", "فشلت إضافة التبرع"),
                Map.entry("Update donation failed", "فشل تحديث التبرع"),
                Map.entry("Delete donation failed", "فشل حذف التبرع"),
                Map.entry("Load donations failed", "فشل تحميل بيانات التبرعات"),
                Map.entry("Query failed", "فشل تنفيذ الاستعلام على قاعدة البيانات"),
                Map.entry("Get remaining amount failed", "فشل حساب المبلغ المتبقي"),
                Map.entry("Insert aid failed", "فشلت إضافة المساعدة"),
                Map.entry("Update aid failed", "فشل تحديث المساعدة"),
                Map.entry("Delete aid failed", "فشل حذف المساعدة"),
                Map.entry("Load aids failed", "فشل تحميل بيانات المساعدات"),
                Map.entry("Count aids failed", "فشل حساب عدد المساعدات")
        );
        String translated = translations.get(message);
        if (translated != null) {
            return translated;
        }
        for (Map.Entry<String, String> entry : translations.entrySet()) {
            if (message.startsWith(entry.getKey() + ":")) {
                return entry.getValue() + message.substring(entry.getKey().length());
            }
        }
        if (message.endsWith(" is required")) {
            String field = message.substring(0, message.length() - " is required".length());
            return "حقل " + translations.getOrDefault(field, field) + " مطلوب";
        }
        if (message.endsWith(" must be a whole number")) {
            String field = message.substring(0, message.length() - " must be a whole number".length());
            return "يجب أن يكون " + translations.getOrDefault(field, field) + " عددًا صحيحًا";
        }
        if (message.endsWith(" must be a number (example: 150.50)")) {
            String field = message.substring(0, message.length() - " must be a number (example: 150.50)".length());
            return "يجب أن يكون " + translations.getOrDefault(field, field) + " رقمًا (مثال: 150.50)";
        }
        if (message.matches("Donor not found: \\d+")) {
            return "لم يتم العثور على المتبرع رقم " + message.substring("Donor not found: ".length());
        }
        if (message.matches("Volunteer not found: \\d+")) {
            return "لم يتم العثور على المتطوع رقم " + message.substring("Volunteer not found: ".length());
        }
        if (message.matches("Beneficiary not found: \\d+")) {
            return "لم يتم العثور على المستفيد رقم " + message.substring("Beneficiary not found: ".length());
        }
        if (message.matches("Donation \\d+ does not exist")) {
            return "التبرع رقم " + message.replaceAll("\\D+", "") + " غير موجود";
        }
        if (message.startsWith("Donation is used by an aid:")) {
            return "التبرع مرتبط بمساعدة؛ يجب أن يظل ماليًا وألا يقل المبلغ عن "
                    + message.substring("Donation is used by an aid: it must stay financial and amount >= ".length());
        }
        return message;
    }

    // ---------- الجدول ----------
    /** بيرجع الـ ID (العمود الأول) للصف المحدد، أو -1 لو مفيش صف محدد */
    public static int getSelectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Integer.parseInt(table.getValueAt(row, 0).toString());
    }

    // ---------- قراءة النصوص ----------
    /** نص فاضي -> null */
    public static String emptyToNull(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim();
        return t.isEmpty() ? null : t;
    }

    /** نص مطلوب: لو فاضي بيرمي رسالة خطأ واضحة */
    public static String required(String text, String fieldName) {
        String t = emptyToNull(text);
        if (t == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return t;
    }

    public static int parseInt(String text, String fieldName) {
        String t = required(text, fieldName);
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number");
        }
    }

    /** رقم اختياري: فاضي -> null */
    public static Integer parseOptionalInt(String text, String fieldName) {
        if (emptyToNull(text) == null) {
            return null;
        }
        return parseInt(text, fieldName);
    }

    public static BigDecimal parseDecimal(String text, String fieldName) {
        String t = required(text, fieldName);
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number (example: 150.50)");
        }
    }

    /** "a, b, c" -> [a, b, c] (بيتجاهل الفاضي) */
    public static List<String> splitCsv(String text) {
        List<String> result = new ArrayList<>();
        if (text == null) {
            return result;
        }
        for (String part : text.split(",")) {
            String p = part.trim();
            if (!p.isEmpty()) {
                result.add(p);
            }
        }
        return result;
    }

    /** "1, 2, 3" -> [1, 2, 3] */
    public static List<Integer> splitIds(String text) {
        List<Integer> ids = new ArrayList<>();
        for (String part : splitCsv(text)) {
            ids.add(parseInt(part, "ID"));
        }
        return ids;
    }
}