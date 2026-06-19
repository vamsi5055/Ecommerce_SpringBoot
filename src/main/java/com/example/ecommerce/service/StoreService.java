package com.example.ecommerce.service;

import com.example.ecommerce.dto.CreateCustomerRequest;
import com.example.ecommerce.dto.CreateOrderRequest;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class StoreService {
    private final AtomicLong customerIds = new AtomicLong(1);
    private final AtomicLong orderIds = new AtomicLong(1);
    private final Map<Long, Customer> customers = new ConcurrentHashMap<>();
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();

    public StoreService() {
        addProduct(new Product(1L, "Wireless Headphones", "Noise-reducing headphones for daily use.", new BigDecimal("2499.00")));
        addProduct(new Product(2L, "Smart Watch", "Fitness tracking, calls, and notifications.", new BigDecimal("3999.00")));
        addProduct(new Product(3L, "Laptop Backpack", "Water-resistant backpack with laptop storage.", new BigDecimal("1199.00")));
        addProduct(new Product(4L, "Bluetooth Speaker", "Portable speaker with deep bass.", new BigDecimal("1799.00")));
    }

    public List<Product> getProducts() {
        return products.values().stream()
                .sorted(Comparator.comparing(Product::getId))
                .toList();
    }

    public List<Customer> getCustomers() {
        return customers.values().stream()
                .sorted(Comparator.comparing(Customer::getId))
                .toList();
    }

    public Customer createCustomer(CreateCustomerRequest request) {
        long id = customerIds.getAndIncrement();
        Customer customer = new Customer(id, request.getFullName(), request.getEmail(), request.getPhone(), request.getAddress());
        customers.put(id, customer);
        return customer;
    }

    public List<Order> getOrders() {
        return orders.values().stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .toList();
    }

    public Order createOrder(CreateOrderRequest request) {
        Customer customer = customers.get(request.getCustomerId());
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderRequest.OrderLineRequest line : request.getItems()) {
            Product product = products.get(line.getProductId());
            if (product == null) {
                throw new IllegalArgumentException("Product not found: " + line.getProductId());
            }

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            orderItems.add(new OrderItem(product.getId(), product.getName(), line.getQuantity(), product.getPrice(), lineTotal));
            total = total.add(lineTotal);
        }

        long id = orderIds.getAndIncrement();
        Order order = new Order(id, customer, orderItems, request.getPaymentMode(), total, LocalDateTime.now());
        orders.put(id, order);
        return order;
    }

    private void addProduct(Product product) {
        products.put(product.getId(), product);
    }
}
