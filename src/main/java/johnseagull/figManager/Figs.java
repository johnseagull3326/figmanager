package johnseagull.figManager;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Template class for writing configuration options "Figs"<br>
 * Declare each Fig option as a public field of any class that extends <code>Fig</code><br>
 * For more information on each type of <code>Fig</code>, review the JavaDoc for any subclass of <code>johnseagull.figManager.Fig</code>
 */
public class Figs {

    /**
     * Validates the all Fig objects in the given Figs class and returns a report.
     * @return Result : Contains error count, messages, and correction flag
     */
    public Fig.Result validate() {

        List<String> errors = new ArrayList<>();
        for (Field field : this.getClass().getFields()) {
            try {
                Fig fig = (Fig) field.get(this);
                if (fig != null) {
                    Fig.Result v = fig.validate();
                    errors.addAll(v.errors);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Failed to access field: " + field.getName(), e);
            }

        }
        return new Fig.Result(errors,(!errors.isEmpty()));
    }
    public Fig.Result getFig(String fieldName) {
        List<String> errors = new ArrayList<>();
        for (Field field : this.getClass().getFields()) {
            try {
                if (field.getName().equals(fieldName)) {
                    Fig fig = (Fig) field.get(this);
                    return new Fig.Result(errors, false,fig);
                }
            } catch (IllegalAccessException e) {
                errors.add("Failed to access field: " + fieldName);
                errors.add(e.getMessage());
                return new Fig.Result(errors,false,null);
            }
        }
        return  new Fig.Result(errors,false,null);
    }

}
