package com.example.insw;

import com.example.insw.controller.OrderController;
import com.example.insw.model.Order;
import com.example.insw.model.OrderRepository;
import com.example.insw.view.OrderView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws IOException {
        OrderRepository repository = new OrderRepository();
        List<Order> orders = repository.loadOrders();

        for (Order order : orders) {
            log.debug("Loaded order: {}", order.getId());
        }

        OrderView view = new OrderView();
        new OrderController(view, orders, repository);
    }
}