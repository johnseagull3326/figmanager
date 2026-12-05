package johnseagull.figManager;

import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import johnseagull.figManager.Fig.*;

public class Item {
    public ItemProperties properties;
    public JsonElement toJson() {
        return new JsonPrimitive("null");
    }
    public Result fromJson(JsonElement data) {
        return null;
    }


    public static class ItemProperties {
        public static class IntItemProperties extends ItemProperties {
            public int min = 0;
            public int max = 0;
            public IntItemProperties(int min, int max) {
                this.min = min;
                this.max = max;
            }
        }
        public static class FloatItemProperties extends ItemProperties {
            public float min = 0;
            public float max = 0;
            public FloatItemProperties(float min, float max) {
                this.min = min;
                this.max = max;
            }
        }
        public static class StringItemProperties extends ItemProperties {
            public int max = 0;
            public StringItemProperties(int max) {
                this.max = max;
            }
        }
        public static class BooleanItemProperties extends ItemProperties {

        }
    }

    public Result validate() {
        return new Result(List.of("Cannot validate generic item"),false);
    }


    public static class IntItem extends Item {
        public int value;
        public IntItem(int value) {
            this.value = value;
        }

        @Override
        public Result validate() {
            if (this.properties instanceof ItemProperties.IntItemProperties p) {
                if (this.value > p.max) {
                    this.value = p.max;
                    return new Result(List.of("Item value was above maximum value"),false);
                }
            }
            return new Result(List.of(),false);
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        @Override
        public Result fromJson(JsonElement data) {
            try {
            this.value = data.getAsInt();
            return this.validate();
            } catch (Exception e) {
                return new Result(List.of("IntItem value was invalid."),false);
            }
        }
    }
    public static class FloatItem extends Item {
        public float value;
        public FloatItem(float value) {
            this.value = value;
        }

        @Override
        public Result validate() {
            if (this.properties instanceof ItemProperties.FloatItemProperties p) {
                if (this.value > p.max) {
                    this.value = p.max;
                    return new Result(List.of("Item value was above maximum value"),false);
                }

            }
            return new Result(List.of(),false);
        }

        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        @Override
        public Result fromJson(JsonElement data) {
            this.value = data.getAsFloat();
            return this.validate();
        }
    }
    public static class StringItem extends Item {
        public String value;
        public StringItem(String value) {
            this.value = value;
        }
        @Override
        public Result validate() {
            if (this.properties instanceof ItemProperties.StringItemProperties p) {
                if (this.value.length() > p.max) {
                    this.value = this.value.substring(0, p.max);
                    return new Result(List.of("Item value was longer than maximum value"),false);
                }
            }
            return new Result(List.of(),false);
        }
    }
    public static class BooleanItem extends Item {
        public boolean value;
        public BooleanItem(boolean value) {
            this.value = value;
        }
        @Override
        public Result validate() {
            return new Result(List.of(),false);
        }
        @Override
        public JsonElement toJson() {
            return new JsonPrimitive(this.value);
        }
        @Override
        public Result fromJson(JsonElement data) {
            try {
            this.value = data.getAsBoolean();
            return this.validate();
        } catch (Exception e) {
            return new Result(List.of("BooleanItem value was invalid."),false);
        }
        }
    }


}
