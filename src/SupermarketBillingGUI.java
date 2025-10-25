import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.awt.image.BufferedImage;

public class SupermarketBillingGUI extends JFrame {
    static class Item {
        String name;
        int quantity;
        double pricePerUnit;
        Item next;

        public Item(String name, int quantity, double pricePerUnit) {
            this.name = name;
            this.quantity = quantity;
            this.pricePerUnit = pricePerUnit;
        }

        public double getTotalPrice() {
            return quantity * pricePerUnit;
        }
    }

    static class SupermarketBilling {
        private Item head;
        private final double discountRate = 0.1;
        private final double gstRate = 0.05;

        public void addItem(String name, int quantity, double pricePerUnit) {
            Item newItem = new Item(name, quantity, pricePerUnit);
            if (head == null) head = newItem;
            else {
                Item temp = head;
                while (temp.next != null) temp = temp.next;
                temp.next = newItem;
            }
        }

        public void removeItem(String name) {
            if (head == null) return;
            if (head.name.equalsIgnoreCase(name)) {
                head = head.next;
                return;
            }
            Item prev = head, curr = head.next;
            while (curr != null) {
                if (curr.name.equalsIgnoreCase(name)) {
                    prev.next = curr.next;
                    return;
                }
                prev = curr;
                curr = curr.next;
            }
        }

        public boolean hasItems() {
            return head != null;
        }

        public double calculateSubtotal() {
            double total = 0;
            for (Item t = head; t != null; t = t.next) total += t.getTotalPrice();
            return total;
        }

        public double calculateDiscount(double total) {
            return total > 1000 ? total * discountRate : 0;
        }

        public double calculateGST(double total) {
            return total * gstRate;
        }

        public String generateBill(String customerName, String customerPhone, String billId) {
            StringBuilder sb = new StringBuilder();
            sb.append("=============== SUPERMARKET BILL ===============\n");
            sb.append("Bill ID: ").append(billId).append("\n");
            sb.append("Customer: ").append(customerName).append("\n");
            sb.append("Phone: ").append(customerPhone).append("\n");
            sb.append("Date: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())).append("\n");
            sb.append("--------------------------------------------------------------\n");
            sb.append(String.format("%-20s %-10s %-15s %-15s\n", "Item", "Qty", "Price/Unit", "Total"));
            sb.append("--------------------------------------------------------------\n");

            for (Item t = head; t != null; t = t.next)
                sb.append(String.format("%-20s %-10d %-15.2f %-15.2f\n", t.name, t.quantity, t.pricePerUnit, t.getTotalPrice()));

            double subtotal = calculateSubtotal();
            double discount = calculateDiscount(subtotal);
            double gst = calculateGST(subtotal - discount);
            double payable = subtotal - discount + gst;

            sb.append("--------------------------------------------------------------\n");
            sb.append(String.format("%45s %.2f\n", "Subtotal:", subtotal));
            sb.append(String.format("%45s %.2f\n", "Discount:", discount));
            sb.append(String.format("%45s %.2f\n", "GST (5%):", gst));
            sb.append(String.format("%45s %.2f\n", "Total Payable:", payable));
            sb.append("=============== THANK YOU FOR SHOPPING! ===============\n");
            sb.append("📦 Barcode: ").append(billId).append("\n");
            return sb.toString();
        }
    }

    private JTextField itemNameField, quantityField, priceField, customerNameField, customerPhoneField;
    private JTextArea billArea;
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private SupermarketBilling billingSystem;
    private JLabel barcodeLabel;
    private boolean darkMode = false;

    public SupermarketBillingGUI() {
        billingSystem = new SupermarketBilling();
        setTitle("🛒 Supermarket Billing System Pro");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        Color baseBg = new Color(245, 250, 255);
        Color teal = new Color(0, 128, 128);
        Color accent = new Color(255, 165, 0);
        Color cardBg = new Color(255, 255, 255);

        // Header
        JPanel header = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, teal, getWidth(), getHeight(), accent);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(950, 70));
        JLabel title = new JLabel("Supermarket Billing System", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        header.setLayout(new BorderLayout());
        header.add(title, BorderLayout.CENTER);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(cardBg);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(teal, 2, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLbl = new JLabel("Item Name:");
        JLabel qtyLbl = new JLabel("Quantity:");
        JLabel priceLbl = new JLabel("Price/Unit:");
        JLabel custNameLbl = new JLabel("Customer Name:");
        JLabel custPhoneLbl = new JLabel("Phone:");

        Font labelFont = new Font("Segoe UI", Font.BOLD, 17);
        nameLbl.setFont(labelFont);
        qtyLbl.setFont(labelFont);
        priceLbl.setFont(labelFont);
        custNameLbl.setFont(labelFont);
        custPhoneLbl.setFont(labelFont);

        itemNameField = new JTextField();
        quantityField = new JTextField();
        priceField = new JTextField();
        customerNameField = new JTextField();
        customerPhoneField = new JTextField();

        JButton addBtn = styledButton("➕ Add Item", teal, accent);
        JButton delBtn = styledButton("❌ Delete Item", new Color(200, 50, 50), accent);
        JButton billBtn = styledButton("🧾 Print Bill", new Color(0, 102, 204), accent);
        JButton saveBtn = styledButton("💾 Save Bill", new Color(102, 0, 204), accent);
        JButton clearBtn = styledButton("🧹 Clear All", new Color(150, 75, 0), accent);
        JButton themeBtn = styledButton("🌗 Toggle Theme", Color.DARK_GRAY, accent);

        c.gridx = 0; c.gridy = 0; inputPanel.add(nameLbl, c);
        c.gridx = 1; inputPanel.add(itemNameField, c);
        c.gridx = 0; c.gridy = 1; inputPanel.add(qtyLbl, c);
        c.gridx = 1; inputPanel.add(quantityField, c);
        c.gridx = 0; c.gridy = 2; inputPanel.add(priceLbl, c);
        c.gridx = 1; inputPanel.add(priceField, c);
        c.gridx = 0; c.gridy = 3; inputPanel.add(custNameLbl, c);
        c.gridx = 1; inputPanel.add(customerNameField, c);
        c.gridx = 0; c.gridy = 4; inputPanel.add(custPhoneLbl, c);
        c.gridx = 1; inputPanel.add(customerPhoneField, c);
        c.gridx = 0; c.gridy = 5; inputPanel.add(addBtn, c);
        c.gridx = 1; inputPanel.add(delBtn, c);

        // Table for items
        String[] columns = {"Item", "Quantity", "Price/Unit", "Total"};
        tableModel = new DefaultTableModel(columns, 0);
        itemTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(itemTable);
        tableScroll.setPreferredSize(new Dimension(450, 200));
        tableScroll.setBorder(BorderFactory.createTitledBorder("Current Items"));

        // Bill Area + Barcode
        billArea = new JTextArea(12, 40);
        billArea.setEditable(false);
        billArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        billArea.setBorder(BorderFactory.createLineBorder(accent, 2, true));
        JScrollPane billScroll = new JScrollPane(billArea);
        billScroll.setBorder(BorderFactory.createTitledBorder("Generated Bill"));

        barcodeLabel = new JLabel();
        barcodeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.add(tableScroll, BorderLayout.NORTH);
        rightPanel.add(billScroll, BorderLayout.CENTER);
        rightPanel.add(barcodeLabel, BorderLayout.SOUTH);

        JPanel bottom = new JPanel();
        bottom.add(billBtn);
        bottom.add(saveBtn);
        bottom.add(clearBtn);
        bottom.add(themeBtn);

        add(header, BorderLayout.NORTH);
        add(inputPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Event Handling
        addBtn.addActionListener(e -> addItem());
        delBtn.addActionListener(e -> deleteSelectedItem());
        billBtn.addActionListener(e -> printBill());
        saveBtn.addActionListener(e -> saveBill());
        clearBtn.addActionListener(e -> clearAll());
        themeBtn.addActionListener(e -> toggleTheme());
    }

    private JButton styledButton(String text, Color base, Color hoverAccent) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(base);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverAccent.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(base); }
        });
        return btn;
    }

    private void addItem() {
        String name = itemNameField.getText().trim();
        String qtyText = quantityField.getText().trim();
        String priceText = priceField.getText().trim();
        if (name.isEmpty() || qtyText.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            int q = Integer.parseInt(qtyText);
            double p = Double.parseDouble(priceText);
            billingSystem.addItem(name, q, p);
            tableModel.addRow(new Object[]{name, q, p, q * p});
            itemNameField.setText(""); quantityField.setText(""); priceField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric values.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedItem() {
        int row = itemTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to delete.");
            return;
        }
        String name = (String) tableModel.getValueAt(row, 0);
        billingSystem.removeItem(name);
        tableModel.removeRow(row);
    }

    private void printBill() {
        if (!billingSystem.hasItems()) {
            JOptionPane.showMessageDialog(this, "No items added to print.");
            return;
        }
        String name = customerNameField.getText().trim();
        String phone = customerPhoneField.getText().trim();
        String billId = "BILL" + System.currentTimeMillis();
        String bill = billingSystem.generateBill(name.isEmpty() ? "N/A" : name, phone.isEmpty() ? "N/A" : phone, billId);
        billArea.setText(bill);

        // Generate simple barcode image
        barcodeLabel.setIcon(new ImageIcon(generateSimpleBarcode(billId)));

        try { billArea.print(); }
        catch (PrinterException e) { JOptionPane.showMessageDialog(this, "Print failed: " + e.getMessage()); }
    }

    private BufferedImage generateSimpleBarcode(String text) {
        int width = text.length() * 15;
        int height = 50;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);

        int x = 0;
        for (char c : text.toCharArray()) {
            int barWidth = (c % 5 + 1) * 2; // Random-ish width based on char
            g.fillRect(x, 0, barWidth, height);
            x += barWidth + 2;
        }
        g.dispose();
        return img;
    }

    private void saveBill() {
        if (billArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No bill to save!");
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("SupermarketBill.txt"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(fileChooser.getSelectedFile())) {
                fw.write(billArea.getText());
                JOptionPane.showMessageDialog(this, "Bill saved successfully!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
            }
        }
    }

    private void clearAll() {
        tableModel.setRowCount(0);
        billArea.setText("");
        barcodeLabel.setIcon(null);
        billingSystem = new SupermarketBilling();
        customerNameField.setText("");
        customerPhoneField.setText("");
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        Color bg = darkMode ? new Color(40, 44, 52) : new Color(245, 250, 255);
        Color fg = darkMode ? Color.WHITE : Color.BLACK;
        getContentPane().setBackground(bg);
        billArea.setBackground(darkMode ? new Color(60, 63, 70) : Color.WHITE);
        billArea.setForeground(fg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SupermarketBillingGUI().setVisible(true));
    }
}
