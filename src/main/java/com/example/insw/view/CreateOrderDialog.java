package com.example.insw.view;

import com.example.insw.model.Article;
import com.example.insw.model.Order;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CreateOrderDialog extends JDialog {

    private JTextField idField = new JTextField(12);
    private JTextField articleNameField = new JTextField(12);
    private JTextField quantityField = new JTextField(5);
    private JTextField priceField = new JTextField(7);
    private JTextField discountField = new JTextField("0", 5);

    private DefaultListModel<String> articlesListModel = new DefaultListModel<>();
    private JList<String> articlesList = new JList<>(articlesListModel);
    private List<Article> articles = new ArrayList<>();

    private Order createdOrder = null;

    public CreateOrderDialog(JFrame parent) {
        super(parent, "Create New Order", true);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel superior: ID del pedido
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Order ID (unique):"));
        topPanel.add(idField);
        add(topPanel, BorderLayout.NORTH);

        // Panel central: Añadir artículos y listado temporal
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));

        JPanel articleFormPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        articleFormPanel.setBorder(BorderFactory.createTitledBorder("Add Article"));
        articleFormPanel.add(new JLabel("Article Name:"));
        articleFormPanel.add(articleNameField);
        articleFormPanel.add(new JLabel("Quantity:"));
        articleFormPanel.add(quantityField);
        articleFormPanel.add(new JLabel("Unit Price (€):"));
        articleFormPanel.add(priceField);
        articleFormPanel.add(new JLabel("Discount (%):"));
        articleFormPanel.add(discountField);

        JButton addArticleBtn = new JButton("Add Article");
        JButton removeArticleBtn = new JButton("Remove Selected");
        articleFormPanel.add(addArticleBtn);
        articleFormPanel.add(removeArticleBtn);

        centerPanel.add(articleFormPanel, BorderLayout.NORTH);

        JScrollPane listScroll = new JScrollPane(articlesList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Articles in Order"));
        listScroll.setPreferredSize(new Dimension(350, 120));
        centerPanel.add(listScroll, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Panel inferior: Guardar o Cancelar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save Order");
        JButton cancelButton = new JButton("Cancel");
        bottomPanel.add(saveButton);
        bottomPanel.add(cancelButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Eventos internos del formulario
        addArticleBtn.addActionListener(e -> handleAddArticle());
        removeArticleBtn.addActionListener(e -> handleRemoveArticle());
        saveButton.addActionListener(e -> handleSaveOrder());
        cancelButton.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(parent);
    }

    private void handleAddArticle() {
        String name = articleNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Article name cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int qty = Integer.parseInt(quantityField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim().replace(",", "."));
            double discount = Double.parseDouble(discountField.getText().trim().replace(",", "."));

            if (qty <= 0 || price < 0 || discount < 0 || discount > 100) {
                JOptionPane.showMessageDialog(this, "Check numeric values (qty > 0, price >= 0, discount 0-100).", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Article article = new Article();
            article.setName(name);
            article.setQuantity(qty);
            article.setPrice(price);
            article.setDiscount(discount);

            articles.add(article);
            articlesListModel.addElement(name + " x" + qty + " @ " + price + "€ (-" + discount + "%)");

            articleNameField.setText("");
            quantityField.setText("");
            priceField.setText("");
            discountField.setText("0");
            articleNameField.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity, price and discount must be valid numbers.", "Format Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemoveArticle() {
        int selectedIndex = articlesList.getSelectedIndex();
        if (selectedIndex >= 0) {
            articles.remove(selectedIndex);
            articlesListModel.remove(selectedIndex);
        }
    }

    private void handleSaveOrder() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Order ID cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (articles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one article to the order.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Order order = new Order();
        order.setId(id);
        order.setArticles(new ArrayList<>(articles));
        this.createdOrder = order;
        dispose();
    }

    public Order getCreatedOrder() {
        return createdOrder;
    }
}
