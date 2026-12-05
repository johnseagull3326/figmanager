package johnseagull.figManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CollectionFig extends Fig{
    public Item.ItemProperties itemType;
    public int maxLength;
    public int dispLength;
    /**
     * Fig-type object for storing a map of a String and an Object
     */
    public static class MapFig extends CollectionFig {
        public HashMap<String, Item> value;
        public String keyDesc;
        public String valueDesc;
        /**
         * Creates a MapFig of a String and a data type.
         *
         * @param maxLength  Maximum length of the Map
         * @param dispLength Number of entries to be displayed before scrolling is required
         * @param itemType   ItemProperties properties for map values
         * @param keyDesc    Short description of what the key is
         * @param valueDesc  Short description of what the value is
         */
        public MapFig(String name, String desc, int maxLength, int dispLength, Item.ItemProperties itemType, String keyDesc, String valueDesc) {
            this.name = name;
            this.description = desc;
            this.maxLength = maxLength;
            this.value = new HashMap<>(maxLength);
            this.itemType = itemType;
            this.keyDesc = keyDesc;
            this.valueDesc = valueDesc;
            this.dispLength = dispLength;
            this.dataType = DataType.MAP;
            this.widgetType = "map";
        }

        @Override
        public Result validate() {
            List<String> errors = new ArrayList<>();
            for (Map.Entry<String, Item> entry : value.entrySet()) {
                Result v = entry.getValue().validate();
                if(v.changed) {
                    errors.addAll(v.errors);
                }
            }
            return new Result(errors,(!errors.isEmpty()));
        }

        @Override
        public JsonElement toJson() {
            JsonObject obj = new JsonObject();
            this.value.forEach((k,v)->{
                obj.add(k, new JsonPrimitive(v.toString()));
            });
            return obj;
        }

        @Override
        public Result fromJson(JsonElement data) {
            return super.fromJson(data);
        }
    }

    public static class ListFig extends CollectionFig {
        public List<String> value;
        public String valueDesc;

        /**
         * Creates a MapFig of a String and a data type.
         *
         * @param maxLength  Maximum length of the Map
         * @param dispLength Number of entries to be displayed before scrolling is required
         * @param valueDesc  Short description of what the value is
         */
        public ListFig(String name, String desc, int maxLength, int dispLength, String valueDesc) {
            this.name = name;
            this.description = desc;
            this.maxLength = maxLength;
            this.value = new ArrayList<>(maxLength);
            this.valueDesc = valueDesc;
            this.dispLength = dispLength;
            this.dataType = DataType.LIST;
            this.widgetType = "list";
        }

        public void add(String key) {
            if (this.value.size() < maxLength) {
                this.value.add(key);
            }
        }
    }
}
