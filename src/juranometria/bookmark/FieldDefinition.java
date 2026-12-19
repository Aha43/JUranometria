package juranometria.bookmark;

/**
 * A field a folder defines for the bookmarks in it and in the folders
 * inside it (#753, rulings F-1 and F-2): a stable identity, the reader's
 * name for it, and its type. Values refer to the identity, so a renamed
 * field keeps every value.
 *
 * <p>The type is a token, not a closed set: every value is text, so a type
 * a later JUranometria adds is shown as text here and written back as read.
 */
public record FieldDefinition(String id, String name, String type) {

    /** Plain text. */
    public static final String TEXT = "text";
    /** An address the reader can open in the browser. */
    public static final String LINK = "link";

    public FieldDefinition {
        if (id == null || id.isBlank() || name == null || name.isBlank() || type == null || type.isBlank()) {
            throw new IllegalArgumentException("a field has an id, a name and a type");
        }
    }

    /** Whether its values may be opened as links. */
    public boolean isLink() {
        return type.equals(LINK);
    }
}
