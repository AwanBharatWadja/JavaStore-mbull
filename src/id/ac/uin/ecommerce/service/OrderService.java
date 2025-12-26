package id.ac.uin.ecommerce.service;

import id.ac.uin.ecommerce.dao.OrderDAO;
import id.ac.uin.ecommerce.dao.ProductDAO;
import id.ac.uin.ecommerce.model.CartItem;
import id.ac.uin.ecommerce.model.Order;
import id.ac.uin.ecommerce.model.OrderItem;
import id.ac.uin.ecommerce.model.Product;
import id.ac.uin.ecommerce.model.User;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final DiscountService discountService = new DiscountService();

    public int checkout(User user, CartService cartService, String paymentMethod, String note) {
        if (user == null)
            return -1;
        if (cartService == null || cartService.getItems().isEmpty())
            return -1;
        LocalDate today = LocalDate.now();
        List<CartItem> cartItems = new ArrayList<>(cartService.getItems());
        double totalBefore = 0.0;
        double totalDiscountItemLevel = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        // Hitung subtotal dan diskon per item (product/category-level)
        for (CartItem ci : cartItems) {
            Product p = ci.getProduct();
            int qty = ci.getQuantity();
            double unitPrice = p.getPrice();
            double subtotal = unitPrice * qty;
            totalBefore += subtotal;
            double itemDiscPct = discountService.getBestItemDiscountPercentage(p, today);
            double lineDisc = subtotal * (itemDiscPct / 100.0);
            double lineTotal = subtotal - lineDisc;
            totalDiscountItemLevel += lineDisc;
            OrderItem oi = new OrderItem();
            oi.setProduct(p);
            oi.setQuantity(qty);
            oi.setUnitPrice(unitPrice);
            oi.setDiscountPercentage(itemDiscPct);
            oi.setLineTotal(lineTotal);
            orderItems.add(oi);
        }
        // Diskon level order (ORDER discount)
        double afterItemDiscount = totalBefore - totalDiscountItemLevel;
        double orderDiscPct = discountService.getBestOrderDiscountPercentage(afterItemDiscount, today);
        double orderDiscAmount = afterItemDiscount * (orderDiscPct / 100.0);
        double totalDiscount = totalDiscountItemLevel + orderDiscAmount;
        double totalAfter = totalBefore - totalDiscount;
        // Buat Order object
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalBeforeDiscount(totalBefore);
        order.setTotalDiscount(totalDiscount);
        order.setTotalAfterDiscount(totalAfter);
        order.setPaymentMethod(paymentMethod);
        order.setNote(note);
        order.setItems(orderItems);
        // Simpan ke database
        int orderId = orderDAO.insertOrder(order);
        if (orderId <= 0) {
            return -1;
        }
        orderDAO.insertOrderItems(orderId, orderItems);
        // Update stok produk
        for (CartItem ci : cartItems) {
            Product p = ci.getProduct();
            int newStock = p.getStock() - ci.getQuantity();
            if (newStock < 0)
                newStock = 0;
            productDAO.updateStock(p.getId(), newStock);
        }
        // Kosongkan keranjang
        cartService.clear();
        return orderId;
    }
}
