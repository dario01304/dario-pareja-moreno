package com.example.insw.controller;

import com.example.insw.CurrencyService;
import com.example.insw.Searcher;
import com.example.insw.model.Order;
import com.example.insw.model.OrderRepository;
import com.example.insw.view.CreateOrderDialog;
import com.example.insw.view.OrderView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private OrderView view;
    private List<Order> orders;
    private Searcher searcher;
    private OrderRepository repository;

    public OrderController(OrderView view, List<Order> orders, OrderRepository repository) {
        this.view = view;
        this.orders = orders;
        this.repository = repository;
        this.searcher = new Searcher();

        // Mostrar desde el inicio la lista de IDs disponibles
        refreshOrderIdsList();

        // Buscar mediante botón
        this.view.getSearchButton().addActionListener(e -> searchOrder());

        // Buscar al hacer clic en un ID de la lista lateral
        this.view.getOrderIdsList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedId = view.getOrderIdsList().getSelectedValue();
                if (selectedId != null) {
                    view.setSearchId(selectedId);
                    searchOrder();
                }
            }
        });

        // Crear nuevo pedido
        this.view.getCreateButton().addActionListener(e -> createOrder());

        // Borrar pedido seleccionado/buscado
        this.view.getDeleteButton().addActionListener(e -> deleteOrder());
    }

    private void refreshOrderIdsList() {
        List<String> ids = orders.stream()
                .map(Order::getId)
                .collect(Collectors.toList());
        view.setOrderIds(ids);
    }

    private void searchOrder() {
        String id = view.getSearchId();
        log.debug("Searching order with ID: {}", id);

        Order foundOrder = searcher.searchOrderById(orders, id);

        if (foundOrder != null) {
            double rate = CurrencyService.getEurToUsdRate();
            view.displayOrder(foundOrder, rate);
        } else {
            view.displayOrder(null, 1.0);
        }
    }

    private void createOrder() {
        CreateOrderDialog dialog = new CreateOrderDialog(view);
        dialog.setVisible(true);

        Order newOrder = dialog.getCreatedOrder();
        if (newOrder == null) {
            return; // Usuario canceló
        }

        // Validación de ID único
        if (searcher.searchOrderById(orders, newOrder.getId()) != null) {
            JOptionPane.showMessageDialog(
                    view,
                    "An order with ID '" + newOrder.getId() + "' already exists. Order ID must be unique.",
                    "Duplicate Order ID",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            orders.add(newOrder);
            repository.saveOrders(orders);
            refreshOrderIdsList();

            view.setSearchId(newOrder.getId());
            searchOrder();

            JOptionPane.showMessageDialog(view, "Order '" + newOrder.getId() + "' created and saved successfully.");
        } catch (IOException ex) {
            orders.remove(newOrder);
            log.error("Error saving new order to JSON", ex);
            JOptionPane.showMessageDialog(view, "Error saving order to file: " + ex.getMessage(), "Storage Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteOrder() {
        String id = view.getSearchId();
        if (id.isEmpty() && view.getOrderIdsList().getSelectedValue() != null) {
            id = view.getOrderIdsList().getSelectedValue();
        }

        Order orderToDelete = searcher.searchOrderById(orders, id);
        if (orderToDelete == null) {
            JOptionPane.showMessageDialog(
                    view,
                    "Please select an order from the list or enter a valid Order ID to delete.",
                    "No Order Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to delete order '" + orderToDelete.getId() + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            orders.remove(orderToDelete);
            repository.saveOrders(orders);
            refreshOrderIdsList();
            view.clearDisplay();

            JOptionPane.showMessageDialog(view, "Order '" + orderToDelete.getId() + "' deleted successfully.");
        } catch (IOException ex) {
            orders.add(orderToDelete);
            log.error("Error deleting order from JSON", ex);
            JOptionPane.showMessageDialog(view, "Error updating JSON file: " + ex.getMessage(), "Storage Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
