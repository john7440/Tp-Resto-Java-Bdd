package dao.impl;

import dao.OrderDao;
import db.DatabaseConnection;
import model.Order;
import model.OrderDetail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

public class OrderDAOImpl implements OrderDao {
    @Override
    public int saveOrder(Order order) throws SQLException {
        String insertOrder = "INSERT INTO orders (order_number, total_price) VALUES (?, ?)";
        String insertDetail = "INSERT INTO order_details (order_id, menu_number, appetizer_id, "
                + "main_course_id, side_id, drink_id, dessert_id, menu_total) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            int orderId;
            try (PreparedStatement orderStatement = connection.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement detailStatement = connection.prepareStatement(insertDetail)) {
                orderStatement.setInt(1, order.getOrderNumber());
                orderStatement.setDouble(2, order.getTotalPrice());
                if (orderStatement.executeUpdate() != 1) {
                    throw new SQLException("La commande n'a pas été insérée.");
                }
                try (ResultSet generatedKeys = orderStatement.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        throw new SQLException("Identifiant de commande introuvable.");
                    }
                    orderId = generatedKeys.getInt(1);
                }

                for (OrderDetail detail : order.getOrderDetails()) {
                    detailStatement.setInt(1, orderId);
                    detailStatement.setInt(2, detail.getMenuNumber());
                    detailStatement.setObject(3, detail.getAppetizer() == null ? null : detail.getAppetizer().getId(), Types.INTEGER);
                    detailStatement.setObject(4, detail.getMainCourse() == null ? null : detail.getMainCourse().getId(), Types.INTEGER);
                    detailStatement.setObject(5, detail.getSide() == null ? null : detail.getSide().getId(), Types.INTEGER);
                    detailStatement.setObject(6, detail.getDrink() == null ? null : detail.getDrink().getId(), Types.INTEGER);
                    detailStatement.setObject(7, detail.getDessert() == null ? null : detail.getDessert().getId(), Types.INTEGER);
                    detailStatement.setDouble(8, detail.getMenuTotal());
                    detailStatement.addBatch();
                }
                detailStatement.executeBatch();
            } catch (SQLException e) {
                rollback(connection, e);
                throw e;
            }

            try {
                connection.commit();
            } catch (SQLException e) {
                rollback(connection, e);
                throw e;
            }
            order.setId(orderId);
            return orderId;
        }
    }

    private static void rollback(Connection connection, SQLException original) {
        try {
            connection.rollback();
        } catch (SQLException failure) {
            original.addSuppressed(failure);
        }
    }

    @Override
    public int getLastOrderNumber() throws SQLException {
        String sql = "SELECT MAX(order_number) AS last_order FROM orders";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            return rs.next() ? rs.getInt("last_order") : 0;
        }
    }

    @Override
    public Order getOrderById(int id) {
        String sql = "SELECT * FROM orders WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getInt("id"));
                    order.setOrderNumber(rs.getInt("order_number"));
                    order.setOrderDate(rs.getTimestamp("order_date"));
                    order.setTotalPrice(rs.getDouble("total_price"));
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
