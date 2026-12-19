package juranometria.bookmark;

import java.util.Optional;

/**
 * A bookmark's text for one field, held by the field's identity (#753,
 * F-1). While a folder above the bookmark defines the field, the folder is
 * the only holder of its name and type; once none does, the value carries
 * the last name and type, so what the reader entered keeps its label.
 */
public record FieldValue(String fieldId, Optional<Last> last, String value) {

    /** The name and type a field had when it went out of the bookmark's reach. */
    public record Last(String name, String type) {
        public Last {
            if (name == null || name.isBlank() || type == null || type.isBlank()) {
                throw new IllegalArgumentException("a field's last name and type");
            }
        }
    }

    public FieldValue {
        if (fieldId == null || fieldId.isBlank() || last == null || value == null || value.isBlank()) {
            throw new IllegalArgumentException("a value has its field's id and some text");
        }
    }

    /** A value for a field; the library adds a label if the field is out of reach. */
    public FieldValue(String fieldId, String value) {
        this(fieldId, Optional.empty(), value);
    }
}
