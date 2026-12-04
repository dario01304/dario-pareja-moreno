package com.example.insw.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    private static final Logger log = LoggerFactory.getLogger(OrderRepository.class);
    private final ObjectMapper mapper;

    public OrderRepository() {
        this.mapper = new ObjectMapper();
        this.mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private File resolveStorageFile() {
        File devFile = new File("src/main/resources/orders.json");
        if (devFile.exists()) {
            return devFile;
        }
        File subProjectDevFile = new File("darioparejamoreno/src/main/resources/orders.json");
        if (subProjectDevFile.exists()) {
            return subProjectDevFile;
        }
        return new File("orders.json");
    }

    public List<Order> loadOrders() throws IOException {
        File storageFile = resolveStorageFile();

        if (storageFile.exists()) {
            log.debug("Cargando pedidos desde fichero en disco: {}", storageFile.getAbsolutePath());
            return mapper.readValue(storageFile, new TypeReference<List<Order>>() {});
        }

        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("orders.json")) {
            if (inputStream == null) {
                return new ArrayList<>();
            }
            List<Order> initialOrders = mapper.readValue(inputStream, new TypeReference<List<Order>>() {});
            saveOrders(initialOrders);
            return initialOrders;
        }
    }

    public void saveOrders(List<Order> orders) throws IOException {
        File storageFile = resolveStorageFile();
        mapper.writerWithDefaultPrettyPrinter().writeValue(storageFile, orders);
        log.debug("Fichero orders.json sobrescrito correctamente en: {}", storageFile.getAbsolutePath());
    }
}
