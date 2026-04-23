package com.example.session14_ex4;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class CartCleanupTask {

    private final DataSource dataSource;

    public CartCleanupTask(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Scheduled(fixedRate = 5000)
    public void releaseExpiredReservations() {
        String findExpiredOrdersSql = "SELECT id, product_id, quantity FROM orders WHERE status = 'PENDING' AND TIMESTAMPDIFF(SECOND, created_at, NOW()) > 10";
        String cancelOrderSql = "UPDATE orders SET status = 'CANCELLED' WHERE id = ?";
        String refundStockSql = "UPDATE products SET stock = stock + ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection()) {

            try (PreparedStatement findStmt = conn.prepareStatement(findExpiredOrdersSql);
                 ResultSet rs = findStmt.executeQuery()) {

                while (rs.next()) {
                    Long orderId = rs.getLong("id");
                    Long productId = rs.getLong("product_id");
                    int quantity = rs.getInt("quantity");

                    conn.setAutoCommit(false);
                    try (PreparedStatement cancelStmt = conn.prepareStatement(cancelOrderSql);
                         PreparedStatement refundStmt = conn.prepareStatement(refundStockSql)) {

                        cancelStmt.setLong(1, orderId);
                        cancelStmt.executeUpdate();

                        refundStmt.setInt(1, quantity);
                        refundStmt.setLong(2, productId);
                        refundStmt.executeUpdate();

                        conn.commit();
                        System.out.println("♻️ [HỆ THỐNG QUÉT]: Đơn hàng " + orderId + " đã QUÁ HẠN. Đã tự động HỦY và HOÀN KHO " + quantity + " sản phẩm.");

                    } catch (Exception e) {
                        conn.rollback();
                        System.out.println("Lỗi khi hoàn kho đơn hàng " + orderId);
                    } finally {
                        conn.setAutoCommit(true);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}