import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Random random = new Random();

        // Load favourites saved during previous sessions.
        ArrayList<String> favorites;

        try {
            favorites = loadFavorites();
        } catch (IOException e) {
            System.out.println(
                    "Could not load favourites: " + e.getMessage()
            );
            return;
        }

        // -1 means no quote has been shown yet.
        int previousIndex = -1;

        // Automatically close the scanner when finished.
        try (Scanner scanner = new Scanner(System.in)) {
            String[] quotes = chooseCategory(scanner);

            while (true) {
                previousIndex = printRandomQuote(
                        quotes, random, previousIndex
                );


                        System.out.println(
                                "Press Enter for another quote, f to save a favourite, "
                                        + "v to view favourites, r to remove a favourite, "
                                        + "c to change category, or q to quit."
                        );

                if (!scanner.hasNextLine()) {
                    break;
                }

                String answer = scanner.nextLine().trim();

                if (answer.equalsIgnoreCase("f")) {
                    String currentQuote = quotes[previousIndex];

                    // Prevent duplicate favourites.
                    if (!favorites.contains(currentQuote)) {
                        favorites.add(currentQuote);
                        System.out.println("Quote added to favourites!");
                    } else {
                        System.out.println(
                                "This quote is already in your favourites."
                        );
                    }

                } else if (answer.equalsIgnoreCase("v")) {
                    // Display saved favourite quotes.
                    if (favorites.isEmpty()) {
                        System.out.println("No favourites saved yet.");
                    } else {
                        System.out.println("Your favourite quotes (" + favorites.size() + "):");
                        // Display each favourite with a number.
                        for (int i = 0; i < favorites.size(); i++) {
                            System.out.println((i + 1) + ". " + favorites.get(i));
                        }
                    }

                } else if (answer.equalsIgnoreCase("c")) {
                    // Reset the previous index when choosing a category.
                    quotes = chooseCategory(scanner);
                    previousIndex = -1;

                } else if (answer.equalsIgnoreCase("r")) {
                    removeFavorite(favorites, scanner);

                } else if (answer.equalsIgnoreCase("q")) {
                    break;

                }
            }
        }

        // Save the current favourites before exiting.
        saveFavorites(favorites);

        System.out.println("Thanks for using the quote generator!");
    }
    public static void removeFavorite(
            ArrayList<String> favorites, Scanner scanner) {

        if (favorites.isEmpty()) {
            System.out.println("No favourites to remove.");
            return;
        }

        // Display favourites with their numbers.
        for (int i = 0; i < favorites.size(); i++) {
            System.out.println((i + 1) + ". " + favorites.get(i));
        }

        System.out.println("Enter the number of the favourite to remove:");

        if (!scanner.hasNextLine()) {
            return;
        }

        try {
            int number = Integer.parseInt(scanner.nextLine().trim());

            // Check that the number matches an item in the list.
            if (number < 1 || number > favorites.size()) {
                System.out.println("Invalid favourite number.");
                return;
            }

            favorites.remove(number - 1);
            System.out.println("Favourite removed.");

        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole number.");
        }
    }
    public static ArrayList<String> loadFavorites() throws IOException {
        // Start with an empty list if the file does not exist yet.
        if (Files.notExists(Paths.get("favorites.txt"))) {
            return new ArrayList<>();
        }

        // Read each line as a favourite quote.
        return new ArrayList<>(
                Files.readAllLines(Paths.get("favorites.txt"))
        );
    }

    public static void saveFavorites(ArrayList<String> favorites) {
        try {
            // Write the current favourites to a file, one quote per line.
            Files.write(Paths.get("favorites.txt"), favorites);
            System.out.println("Favourites saved to favorites.txt.");
        } catch (IOException e) {
            System.out.println(
                    "Could not save favourites: " + e.getMessage()
            );
        }
    }

    public static String[] chooseCategory(Scanner scanner) {
        System.out.println("Choose a category:");
        System.out.println("1. Motivation");
        System.out.println("2. Studying");

        String category = scanner.nextLine().trim();

        // Keep asking until the user enters a valid category.
        while (!category.equals("1") && !category.equals("2")) {
            System.out.println("Invalid choice. Please enter 1 or 2.");
            category = scanner.nextLine().trim();
        }

        if (category.equals("1")) {
            System.out.println("Selected category: Motivation");
            return QuoteCategories.getMotivationQuotes();
        } else {
            System.out.println("Selected category: Studying");
            return QuoteCategories.getStudyQuotes();
        }
    }

    public static int printRandomQuote(
            String[] quotes, Random random, int previousIndex) {

        int index;

        // Avoid consecutive repeats when multiple quotes exist.
        do {
            index = random.nextInt(quotes.length);
        } while (quotes.length > 1 && index == previousIndex);

        System.out.println("\nYour quote: " + quotes[index]);

        return index;
    }
}