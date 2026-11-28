import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Shopping Checkout System
 * CIS 150 Programming Capstone
 *
 * Sequence:   collect the product count, then each product, then the totals.
 * Selection:  if-then-else statements validate every entry and decide whether
 *             the 10% discount applies.
 * Looping:    a counter-controlled for loop processes every product.
 * Repetition: while loops let the cashier correct invalid information.
 */
public class ShoppingCheckoutSystem {

    private static final int MIN_PRODUCTS = 0;
    private static final int MAX_PRODUCTS = 20;
    private static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("100.00");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal NO_DISCOUNT = new BigDecimal("0.00");

    /** One product on the receipt. */
    private static class ReceiptItem {
        private final String name;
        private final BigDecimal price;
        private final int quantity;
        private final BigDecimal lineTotal;

        ReceiptItem(String name, BigDecimal price, int quantity, BigDecimal lineTotal) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
            this.lineTotal = lineTotal;
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        printHeader();

        // SEQUENCE: ask for the number of products first.
        int productCount = readProductCount(input);

        List<ReceiptItem> items = new ArrayList<>();

        // LOOPING: counter-controlled loop that processes every product.
        for (int index = 1; index <= productCount; index++) {
            System.out.println();
            System.out.println("Product " + index + " of " + productCount);

            ReceiptItem item = readItem(input);
            items.add(item);

            System.out.println("  Added: " + item.name
                    + " | price " + money(item.price)
                    + " | quantity " + item.quantity
                    + " | line total " + money(item.lineTotal));
        }

        // SEQUENCE: totals are calculated after every product is collected.
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ReceiptItem item : items) {
            subtotal = subtotal.add(item.lineTotal);
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = calculateDiscount(subtotal);
        BigDecimal finalTotal = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);

        displayReceipt(items, subtotal, discount, finalTotal);

        input.close();
    }

    /** Prints the program title. */
    private static void printHeader() {
        System.out.println("========================================");
        System.out.println("     SHOPPING CHECKOUT SYSTEM");
        System.out.println("========================================");
        System.out.println("Enter between " + MIN_PRODUCTS + " and " + MAX_PRODUCTS + " products.");
        System.out.println();
    }

    /** Reads the number of products, repeating until it is 0 through 20. */
    private static int readProductCount(Scanner input) {
        while (true) {
            System.out.print("How many products? (" + MIN_PRODUCTS + "-" + MAX_PRODUCTS + "): ");
            String text = input.nextLine().trim();

            if (text.isEmpty()) {
                System.out.println("Entry cannot be blank. Please try again.");
                continue;
            }

            int count;
            try {
                count = Integer.parseInt(text);
            } catch (NumberFormatException error) {
                System.out.println("That is not a whole number. Please try again.");
                continue;
            }

            // SELECTION: only counts inside the allowed range are accepted.
            if (count < MIN_PRODUCTS || count > MAX_PRODUCTS) {
                System.out.println("Please enter a number from " + MIN_PRODUCTS
                        + " to " + MAX_PRODUCTS + ".");
            } else {
                return count;
            }
        }
    }

    /** Reads one product, repeating until validateItem() reports no problems. */
    private static ReceiptItem readItem(Scanner input) {
        // REPETITION: the cashier may re-enter invalid information.
        while (true) {
            System.out.print("  Product name: ");
            String name = input.nextLine().trim();

            System.out.print("  Price (example 4.50): ");
            String priceText = input.nextLine().trim();

            System.out.print("  Quantity: ");
            String quantityText = input.nextLine().trim();

            String problem = validateItem(name, priceText, quantityText);

            if (!problem.isEmpty()) {
                System.out.println("  Invalid entry: " + problem);
                System.out.println("  Please enter this product again.");
                continue;
            }

            BigDecimal price = new BigDecimal(priceText).setScale(2, RoundingMode.HALF_UP);
            int quantity = Integer.parseInt(quantityText);
            BigDecimal lineTotal = calculateItemTotal(price, quantity);

            return new ReceiptItem(name, price, quantity, lineTotal);
        }
    }

    /**
     * validateItem()
     * Returns a String, not a boolean: an empty string means the entry is
     * valid, and any other text is the message telling the cashier what to
     * correct. Returning the reason lets the loop print it directly.
     */
    private static String validateItem(String name, String priceText, String quantityText) {
        // Blank product names are rejected.
        if (name == null || name.trim().isEmpty()) {
            return "Product name cannot be blank.";
        }

        if (priceText == null || priceText.trim().isEmpty()) {
            return "Price cannot be blank.";
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceText.trim());
        } catch (NumberFormatException error) {
            return "Price must be a number, for example 4.50.";
        }

        // Negative prices are rejected.
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            return "Price cannot be negative.";
        }

        if (quantityText == null || quantityText.trim().isEmpty()) {
            return "Quantity cannot be blank.";
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText.trim());
        } catch (NumberFormatException error) {
            return "Quantity must be a whole number, for example 3.";
        }

        // Quantities must be positive whole numbers.
        if (quantity <= 0) {
            return "Quantity must be greater than zero.";
        }

        return "";
    }

    /**
     * calculateItemTotal()
     * Multiplies the price by the quantity for one product.
     */
    private static BigDecimal calculateItemTotal(BigDecimal price, int quantity) {
        BigDecimal total = price.multiply(new BigDecimal(quantity));
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * calculateDiscount()
     * Returns 10% of the subtotal when the subtotal is $100.00 or more,
     * and $0.00 when the subtotal is below $100.00.
     */
    private static BigDecimal calculateDiscount(BigDecimal subtotal) {
        if (subtotal.compareTo(DISCOUNT_THRESHOLD) >= 0) {
            return subtotal.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP);
        } else {
            return NO_DISCOUNT;
        }
    }

    /** Formats money as $0.00. */
    private static String money(BigDecimal amount) {
        return "$" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * displayReceipt()
     * Prints the finished receipt with every product, the subtotal,
     * the discount percentage and amount, and the final total.
     */
    private static void displayReceipt(List<ReceiptItem> items, BigDecimal subtotal,
            BigDecimal discount, BigDecimal finalTotal) {
        String rule = "----------------------------------------";
        String doubleRule = "========================================";
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a"));

        System.out.println();
        System.out.println(doubleRule);
        System.out.println("        SHOPPING CHECKOUT SYSTEM");
        System.out.println("            SALES RECEIPT");
        System.out.println(timestamp);
        System.out.println(doubleRule);
        System.out.printf("%-18s %8s %4s %8s%n", "ITEM", "PRICE", "QTY", "TOTAL");
        System.out.println(rule);

        if (items.isEmpty()) {
            System.out.println("No products were entered.");
        } else {
            for (ReceiptItem item : items) {
                String name = item.name.length() > 18 ? item.name.substring(0, 18) : item.name;
                System.out.printf("%-18s %8s %4d %8s%n",
                        name,
                        money(item.price),
                        item.quantity,
                        money(item.lineTotal));
            }
        }

        System.out.println(rule);
        System.out.printf("%-30s %9s%n", "Items entered", items.size());
        System.out.printf("%-30s %9s%n", "Subtotal", money(subtotal));

        int discountPercent = discount.compareTo(BigDecimal.ZERO) > 0
                ? DISCOUNT_RATE.multiply(new BigDecimal("100")).intValue()
                : 0;
        System.out.printf("%-30s %9s%n",
                "Discount (" + discountPercent + "%)",
                "-" + money(discount));

        System.out.println(doubleRule);
        System.out.printf("%-30s %9s%n", "FINAL TOTAL", money(finalTotal));
        System.out.println(doubleRule);
        System.out.println("      Thank you for shopping with us!");
        System.out.println(doubleRule);
    }
}
