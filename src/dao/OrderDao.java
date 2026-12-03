package dao;

import model.Order;

import java.sql.SQLException;

public interface OrderDao {
	int saveOrder(Order order) throws SQLException;
	int getLastOrderNumber() throws SQLException;
	Order getOrderById(int id);

}
