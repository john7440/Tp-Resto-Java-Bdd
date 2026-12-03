package main;

import dao.OrderDao;
import dao.impl.MenuItemDAOImpl;
import dao.impl.OrderDAOImpl;
import model.MenuItem;
import model.Order;
import model.OrderDetail;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.Scanner;

public class MainMenu {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            placeOrder(scanner);
        } catch (SQLException | IllegalStateException e) {
            System.err.println("Commande non confirmée : " + e.getMessage());
            System.exit(1);
        }
    }

    private static void placeOrder(Scanner scanner) throws SQLException {
        System.out.println("Bonjour, combien de menus désirez-vous commander ?");
        int count;
        try {
            count = scanner.hasNextLine() ? Integer.parseInt(scanner.nextLine().trim()) : 0;
        } catch (NumberFormatException e) {
            count = 0;
        }
        if (count < 1) {
            throw new IllegalStateException("Saisissez un nombre entier strictement positif.");
        }

        OrderDao orders = new OrderDAOImpl();
        int orderNumber = orders.getLastOrderNumber() + 1;
        Menus menus = new Menus(scanner, new MenuItemDAOImpl());
        Order order = new Order(orderNumber, 0.0);
        double total = 0.0;

        for (int i = 1; i <= count; i++) {
            System.out.printf("%n============ Menu #%d ============%n", i);
            OrderDetail detail = new OrderDetail(i, menus.appetizerChoice(),
                    menus.mainCourseChoice(), menus.sideChoice(), menus.drinkChoice(), menus.dessertChoice());
            order.addOrderDetail(detail);
            total += detail.getMenuTotal();
        }

        order.setTotalPrice(total);
        orders.saveOrder(order);
        String summary = formatOrder(order);
        System.out.println(summary);
        System.out.println("Commande enregistrée en base de données.");

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get("order.txt"), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(summary);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("La commande reste en base, mais le récapitulatif local n'a pas été écrit.");
        }
    }

    private static String formatOrder(Order order) {
        DecimalFormat price = new DecimalFormat("0.00");
        String newline = System.lineSeparator();
        StringBuilder text = new StringBuilder("=== Résumé de la commande n°")
                .append(order.getOrderNumber()).append(" ===").append(newline)
                .append("Date : ").append(new Date()).append(newline);

        for (OrderDetail detail : order.getOrderDetails()) {
            text.append(newline).append("------ Menu #").append(detail.getMenuNumber()).append(" ------").append(newline);
            appendItem(text, "Entrée", detail.getAppetizer(), price, newline);
            appendItem(text, "Plat", detail.getMainCourse(), price, newline);
            appendItem(text, "Accompagnement", detail.getSide(), price, newline);
            appendItem(text, "Boisson", detail.getDrink(), price, newline);
            appendItem(text, "Dessert", detail.getDessert(), price, newline);
            text.append("Total du menu : ").append(price.format(detail.getMenuTotal())).append("€").append(newline);
        }
        return text.append(newline).append("TOTAL : ")
                .append(price.format(order.getTotalPrice())).append("€").append(newline).toString();
    }

    private static void appendItem(StringBuilder text, String label, MenuItem item, DecimalFormat price, String newline) {
        text.append("- ").append(label).append(" : ").append(item.getName()).append(" (")
                .append(price.format(item.getPrice())).append("€)").append(newline);
    }
}
