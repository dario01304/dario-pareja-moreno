package com.example.insw.view;

import com.example.insw.model.Article;
import com.example.insw.model.Order;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.List;
import java.util.Locale;

public class OrderView extends JFrame {

    private JTextField searchField = new JTextField(10);
    private JButton searchButton = new JButton("Search");
    private JButton createButton = new JButton("Create Order");
    private JButton deleteButton = new JButton("Delete Order");

    private DefaultListModel<String> orderIdsModel = new DefaultListModel<>();
    private JList<String> orderIdsList = new JList<>(orderIdsModel);

    private JTextArea resultArea = new JTextArea(12, 42);

    public OrderView() {
        setTitle("Order Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        URL iconUrl = getClass().getClassLoader().getResource("app.png");
        if (iconUrl != null) {
            setIconImage(new ImageIcon(iconUrl).getImage());
        }

        // Panel superior: Búsqueda y acciones CRUD
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Order ID:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(createButton);
        topPanel.add(deleteButton);
        add(topPanel, BorderLayout.NORTH);

        // Panel izquierdo: Lista de IDs de pedidos disponibles
        orderIdsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(orderIdsList);
        listScrollPane.setBorder(BorderFactory.createTitledBorder("Available Orders"));
        listScrollPane.setPreferredSize(new Dimension(140, 220));
        add(listScrollPane, BorderLayout.WEST);

        // Panel central: Detalle del pedido
        resultArea.setEditable(false);
        JScrollPane detailScrollPane = new JScrollPane(resultArea);
        detailScrollPane.setBorder(BorderFactory.createTitledBorder("Order Details"));
        add(detailScrollPane, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void setOrderIds(List<String> ids) {
        orderIdsModel.clear();
        for (String id : ids) {
            orderIdsModel.addElement(id);
        }
    }

    public JList<String> getOrderIdsList() {
        return orderIdsList;
    }

    public String getSearchId() {
        return searchField.getText().trim();
    }

    public void setSearchId(String id) {
        searchField.setText(id);
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JButton getCreateButton() {
        return createButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public void clearDisplay() {
        searchField.setText("");
        resultArea.setText("");
        orderIdsList.clearSelection();
    }

    public void displayOrder(Order order, double rate) {
        if (order == null) {
            resultArea.setText("Order not found.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Order ").append(order.getId()).append(":\n");

        double grossTotal = 0.0;
        double discountedTotal = 0.0;

        if (order.getArticles() != null) {
            for (Article article : order.getArticles()) {
                double itemGross = article.getQuantity() * article.getPrice();
                double itemDiscounted = itemGross * (1.0 - (article.getDiscount() / 100.0));

                sb.append(article.getName())
                  .append(" x").append(article.getQuantity())
                  .append(" @ ").append(String.format(Locale.US, "%.2f", article.getPrice())).append("€")
                  .append(" (discount ").append(article.getDiscount()).append("%) = ")
                  .append(String.format(Locale.US, "%.2f", itemDiscounted)).append("€\n");

                grossTotal += itemGross;
                discountedTotal += itemDiscounted;
            }
        }

        sb.append("Gross total (EUR): ").append(String.format(Locale.US, "%.2f", grossTotal)).append("€\n");
        sb.append("Discounted total (EUR): ").append(String.format(Locale.US, "%.2f", discountedTotal)).append("€\n");
        sb.append("Gross total (USD): ").append(String.format(Locale.US, "%.2f", grossTotal * rate)).append("$\n");
        sb.append("Discounted total (USD): ").append(String.format(Locale.US, "%.2f", discountedTotal * rate)).append("$");

        resultArea.setText(sb.toString());
    }
}