package library.util;

public final class Validators {
    private Validators() {
    }

    public static String requireText(String value, String label, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(label + " must be " + maxLength + " characters or fewer.");
        }
        return trimmed;
    }

    public static String requireCode(String value, String label) {
        String code = requireText(value, label, 20);
        if (!code.matches("[A-Za-z0-9_-]{2,20}")) {
            throw new IllegalArgumentException(
                    label + " must be 2 to 20 characters and use only letters, numbers, hyphens, or underscores.");
        }
        return code;
    }

    public static int requirePositiveInt(String value, String label) {
        String text = requireText(value, label, 6);
        try {
            int number = Integer.parseInt(text);
            if (number <= 0) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a whole number greater than 0.");
        }
    }

    public static String requireContact(String value) {
        String text = requireText(value, "Contact", 20);
        String digits = text.replaceAll("\\D", "");
        if (digits.length() < 7 || digits.length() > 15) {
            throw new IllegalArgumentException("Enter a valid contact number with 7 to 15 digits.");
        }
        return digits;
    }

    public static String optionalEmail(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String email = value.trim();
        if (email.length() > 150 || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Enter a valid email address, or leave the field blank.");
        }
        return email;
    }
}
