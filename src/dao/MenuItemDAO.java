package dao;

import model.MenuItem;
import java.sql.SQLException;
import java.util.List;

public interface MenuItemDAO {
	List<MenuItem> getAllbyCategory(String category) throws SQLException;
	MenuItem getById(int id);
	MenuItem getByName(String name);

}
