package johnseagull.figManager;


import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.*;

/**
 * Standard Fig object type. <br>
 * Includes basic details such: <br>as a human-readable name<br>
 * a short description<br>
 * an rendered flag to determine how its rendered<br>
 * an identifier that will automatically be set to the Fig's field name. Used for internal saving and data handling<br><br>
 * all Fig types must extend this class in order to be detected/processed correctly
 *
 */
public class Fig {
    //generic properties for other figs
    public String name = "";
    public String widgetType = "";
    public String description = "";
    public String id = "";
    public int dataType = -1;
    public boolean hidden = false;
    public Map<String,String> customData = null;
    public String helpEntry = "";
    public static class DataType {

        public static final int STRING = 0;
        public static final int INTEGER = 1;
        public static final int FLOAT = 2;
        public static final int BOOLEAN = 3;
        public static final int LONG = 4;
        public static final int DOUBLE = 5;
        public static final int MAP = 6;
        public static final int LIST = 7;
    }
    public Result validate() {
        return new Result(List.of("Cannot validate generic Fig"),false);
    }
    public JsonElement toJson() {
        return new  JsonPrimitive("null");
    }
    public Result fromJson(JsonElement data) {
        return null;
    }
    public static class Result {
        public List<String> errors = new ArrayList<>();
        public int errorCount = 0;
        public boolean changed = false;
        public Fig corrected = null;
        public Result(List<String> errors, boolean changed) {
            this.errors = errors;
            this.errorCount = errors.size();
            this.changed = changed;
        }
        public Result(List<String> errors, boolean changed, Fig fig) {
            this.errors = errors;
            this.errorCount = errors.size();
            this.changed = changed;
            this.corrected = fig;
        }
    }
    public <T extends Fig> T withCustomData(Map<String,String> d) {
        customData = d;
        return (T) this;
    }
    public <T extends Fig> T withCustomWidget(String widgetType) {
        this.widgetType = widgetType;
        return (T) this;
    }
    public <T extends Fig> T hidden() {
        hidden = true;
        return (T) this;
    }


    public static class NumFig extends Fig {

    }
    /**
     * Fig-type object for storing an Integer
     */
    public static class IntFig extends NumFig {
        public int value;
        public int min;
        public int max;

        public IntFig(String name, String description, int value, int min, int max) {
            this.widgetType = "box";
            this.dataType = DataType.INTEGER;
            this.name = name;
            this.description = description;
            this.value = value;
            this.min = min;
            this.max = max;
            this.helpEntry = name + "\n" + description + "\nMin: " + min + "\nMax: " + max;
        }
        @Override
        public Result validate() {
            if (this.value > this.max) {
                this.value = this.max;
                return new Result(List.of("IntFig value was above maximum value."),true);
            }
            if (this.value < this.min) {
                this.value = this.min;
                return new Result(List.of("IntFig value was below minimum value."),true);
            }
            return new Result(List.of(),false, this);
        }
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        public Result fromJson(JsonElement data) {
            try {
                this.value = data.getAsInt();
                Result r = this.validate();
                return new Result(r.errors, r.changed, this);
            } catch (Exception e) {
                return new Result(List.of("IntFig value was invalid."),false,this);
            }
        }
    }

    /**
     * Fig-type object for storing a Long
     */
    public static class LongFig extends NumFig {
        public long value;
        public long min;
        public long max;

        /**
         * Stores an integer in the Fig format
         *
         * @param value Default value
         * @param min   Minimum value
         * @param max   Maximum value
         *
         */
        public LongFig(String name, String description, long value, long min, long max) {
            this.widgetType = "box";
            this.dataType = DataType.LONG;
            this.name = name;
            this.description = description;
            this.value = value;
            this.min = min;
            this.max = max;
            this.helpEntry = name + "\n" + description + "\nMin: " + min + "\nMax: " + max;
        }
        @Override
        public Result validate() {
            if (this.value > this.max) {
                this.value = this.max;
                return new Result(List.of("LongFig value was above maximum value."),true);
            }
            if (this.value < this.min) {
                this.value = this.min;
                return new Result(List.of("LongFig value was below minimum value."),true);
            }
            return new Result(List.of(),false, this);
        }
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        public Result fromJson(JsonElement data) {
            try {
                this.value = data.getAsLong();
                Result r = this.validate();
                return new Result(r.errors, r.changed, this);
            } catch (Exception e) {
                return new Result(List.of("LongFig value was invalid."),false,this);
            }
        }
    }

    /**
     * Fig-Type object for storing a Float
     */
    public static class FloatFig extends NumFig {
        public float value;
        public float min;
        public float max;

        /**
         * Stores a float in the Fig format
         *
         * @param value Default value
         * @param min   Minimum value
         * @param max   Maximum value
         *
         */
        public FloatFig(String name, String description, float value, float min, float max) {
            this.name = name;
            this.description = description;
            this.value = value;
            this.min = min;
            this.max = max;
            this.widgetType = "box";
            this.dataType = DataType.FLOAT;
            this.helpEntry = name + "\n" + description + "\nMin: " + min + "\nMax: " + max;
        }
        @Override
        public Result validate() {
            if (this.value > this.max) {
                this.value = this.max;
                return new Result(List.of("FloatFig value was above maximum value."),true);
            }
            if (this.value < this.min) {
                this.value = this.min;
                return new Result(List.of("FloatFig value was below minimum value."),true);
            }
            return new Result(List.of(),false, this);
        }
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        public Result fromJson(JsonElement data) {
            try {
                this.value = data.getAsFloat();
                Result r = this.validate();
                return new Result(r.errors, r.changed, this);
            } catch (Exception e) {
                return new Result(List.of("FloatFig value was invalid."),false,this);
            }
        }
    }

    /**
     * Fig-Type object for storing a Double
     */
    public static class DoubleFig extends NumFig {
        public double value;
        public double min;
        public double max;

        /**
         * Stores a float in the Fig format
         *
         * @param value Default value
         * @param min   Minimum value
         * @param max   Maximum value
         *
         */
        public DoubleFig(String name, String description, double value, double min, double max) {
            this.name = name;
            this.description = description;
            this.value = value;
            this.min = min;
            this.max = max;
            this.widgetType = "box";
            this.dataType = DataType.DOUBLE;
            this.helpEntry = name + "\n" + description + "\nMin: " + min + "\nMax: " + max;
        }
        @Override
        public Result validate() {
            if (this.value > this.max) {
                this.value = this.max;
                return new Result(List.of("doubleFig value was above maximum value."),true);
            }
            if (this.value < this.min) {
                this.value = this.min;
                return new Result(List.of("DoubleFig value was below minimum value."),true);
            }
            return new Result(List.of(),false, this);
        }
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        public Result fromJson(JsonElement data) {
            try {
                this.value = data.getAsDouble();
                Result r = this.validate();
                return new Result(r.errors, r.changed, this);
            } catch (Exception e) {
                return new Result(List.of("DoubleFig value was invalid."),false,this);
            }
        }
    }

    /**
     * Fig-type object for storing a String
     */
    public static class StringFig extends Fig {
        public String value;
        public int max;

        /**
         * Stores a string in the Fig format
         *
         * @param value Default value
         * @param max   Maximum amount of characters
         *
         */
        public StringFig(String name, String description, String value, int max) {
            this.value = value;
            this.name = name;
            this.description = description;
            this.max = max;
            this.widgetType = "box";
            this.dataType = DataType.STRING;
        }

        @Override
        public Result validate() {
            if (this.value.length() > this.max) {
                this.value = this.value.substring(0, this.max);
                return new Result(List.of("StringFig length was above maximum value."),true);
            }
            return new Result(List.of(),false, this);
        }
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        public Result fromJson(JsonElement data) {
            try {
                this.value = data.getAsString();
                Result r = this.validate();
                return new Result(r.errors, r.changed, this);
            } catch (Exception e) {
                return new Result(List.of("StringFig value was invalid."),false,this);
            }
        }
    }

    /**
     * Fig-type object for storing a Boolean
     */
    public static class BooleanFig extends Fig {
        public boolean value;

        /**
         * Stores a boolean in the Fig format
         *
         * @param value Default value
         *
         */
        public BooleanFig(String name, String description, Boolean value) {
            this.value = value;
            this.name = name;
            this.description = description;
            this.widgetType = "check";
            this.dataType = DataType.BOOLEAN;
        }
        @Override
        public Result validate() {
            return new Result(List.of(),false, this);
        }
        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        @Override
        public Result fromJson(JsonElement data) {
            try {
                this.value = data.getAsBoolean();
                Result r = this.validate();
                return new Result(r.errors, r.changed, this);
            } catch (Exception e) {
                return new Result(List.of("BooleanFig value was invalid."),false,this);
            }
        }
    }




}
