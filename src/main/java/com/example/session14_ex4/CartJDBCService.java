package com.example.session14_ex4;

import org.springframework.stereotype.Service;
import javax.sql.DataSource;
import java.sql.*;

@Service
public class CartJDBCService {

    private final DataSource dataSource;

    public CartJDBCService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Long reserveProduct(Long productId, int quantity) {
        Long orderId = null;
        String checkStockSql = "SELECT stock FROM products WHERE id = ?";
        String updateStockSql = "UPDATE products SET stock = stock - ? WHERE id = ?";
        String insertOrderSql = "INSERT INTO orders (product_id, quantity, status, created_at) VALUES (?, ?, 'PENDING', NOW())";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkStockSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateStockSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {

                checkStmt.setLong(1, productId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    int currentStock = rs.getInt("stock");
                    if (currentStock < quantity) {
                        throw new RuntimeException("Lỗi: Không đủ hàng trong kho!");
                    }
                } else {
                    throw new RuntimeException("Lỗi: Sản phẩm không tồn tại!");
                }

                updateStmt.setInt(1, quantity);
                updateStmt.setLong(2, productId);
                updateStmt.executeUpdate();
                insertStmt.setLong(1, productId);
                insertStmt.setInt(2, quantity);
                insertStmt.executeUpdate();

                ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    orderId = generatedKeys.getLong(1);
                }

                conn.commit();
                System.out.println("Đã giữ " + quantity + " sản phẩm vào giỏ. Mã đơn: " + orderId + ". Đang chờ thanh toán...");

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderId;
    }

    public void confirmPayment(Long orderId) {
        String updateOrderSql = "UPDATE orders SET status = 'PAID' WHERE id = ? AND status = 'PENDING'";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateOrderSql)) {

            stmt.setLong(1, orderId);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Đơn hàng " + orderId + " đã THANH TOÁN THÀNH CÔNG. Trừ kho vĩnh viễn!");
            } else {
                System.out.println("Thanh toán thất bại. Đơn hàng không tồn tại hoặc đã quá hạn.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}