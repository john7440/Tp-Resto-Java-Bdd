package main;

import dao.MenuItemDAO;
import model.MenuItem;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Scanner;

public final class Menus {
    private final Scanner scanner;
    private final MenuItemDAO menuItemDAO;
    private final DecimalFormat price = new DecimalFormat("0.00");

    public Menus(Scanner scanner, MenuItemDAO menuItemDAO) {
        this.scanner = scanner;
        this.menuItemDAO = menuItemDAO;
    }

    private MenuItem getChoice(String question, String category) throws SQLException {
        List<MenuItem> items = menuItemDAO.getAllbyCategory(category);
        if (items.isEmpty()) {
            throw new IllegalStateException("Aucun article disponible dans la catégorie " + category + ".");
        }

        System.out.println(question);
        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            System.out.printf("%d. %s (%s€)%n", i + 1, item.getName(), price.format(item.getPrice()));
        }

        while (true) {
            System.out.printf("Votre choix (de 1 à %d) :%n", items.size());
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("La saisie a été interrompue.");
            }
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 1 && choice <= items.size()) {
                    return items.get(choice - 1);
                }
            } catch (NumberFormatException ignored) {
                // The input is used only when it is a valid menu index.
            }
            System.out.println("Saisie incorrecte. Choisissez un numéro de la liste.");
        }
    }

    public MenuItem appetizerChoice() throws SQLException {
        return getChoice("Que souhaitez-vous comme entrée :", "ENTREE");
    }

    public MenuItem mainCourseChoice() throws SQLException {
        return getChoice("Que souhaitez-vous comme plat :", "PLAT");
    }

    public MenuItem sideChoice() throws SQLException {
        return getChoice("Que souhaitez-vous comme accompagnement :", "ACCOMPAGNEMENT");
    }

    public MenuItem drinkChoice() throws SQLException {
        return getChoice("Que souhaitez-vous comme boisson :", "BOISSON");
    }

    public MenuItem dessertChoice() throws SQLException {
        return getChoice("Que désirez-vous comme dessert :", "DESSERT");
    }
}
