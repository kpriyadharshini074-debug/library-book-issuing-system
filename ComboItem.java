package library.util;

public class ComboItem {
    private final String id;
    private final String label;

    public ComboItem(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return label;
    }
}
