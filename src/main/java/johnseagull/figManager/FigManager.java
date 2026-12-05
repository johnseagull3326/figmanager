package johnseagull.figManager;


import com.google.gson.*;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.util.Arrays;

import static java.nio.file.Files.readAllBytes;

import johnseagull.figManager.Fig.*;

/**
 * Main server-side manager for interpreting incoming config packets, saving/loading, conversion, and validation.
 */
public class FigManager {

    public static LogProvider LOGGER = new LogProvider("FigManager");
    public static  Figs FIGS;
    public static  Class FIGCLASS;
    public static  String name = "";
    public static  String version = "";
    public static  String exName = "";
    public static String path = "";
    public static boolean moreLogs = false;
    /**
     * Saves the current configuration for the given project
     * @param projectName
     */
    public static void save(String projectName) {
        File file = new File(path +"config/" + projectName + "/figs.json");
        try {
            file.getParentFile().mkdirs();
            String json = toJson(FIGS).toString();
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(json);
            }
            LOGGER.info("Figs saved");
        } catch (Exception e) {
            LOGGER.error("Failed to save figs :(");
            LOGGER.error(e.getMessage());
        }
    }
    public static void genInfo() {
        Figs defaults;
        try {
            defaults =((Figs) FIGCLASS.getDeclaredConstructor().newInstance());
        } catch (Exception e) {
            LOGGER.error("uhuh... smth bad happen :(");
            LOGGER.error(e.getMessage());
            return;
        }
        File file = new File(path +"config/" + name + "/info.txt");
        StringBuilder temp = new StringBuilder();
        temp.append(name+" version: "+version+"\n\n");
        temp.append("CONFIGURATION GUIDE");
        temp.append("\n");
        temp.append("This text file is a reference for editing the configuration.\nThis is NOT the configuration file, use config/"+name+"/figs.json instead.");
        temp.append("\n\n");
        for (Field field : defaults.getClass().getFields()) {
            try {
                Fig f = (Fig) field.get(defaults);
                temp.append("\n");
                temp.append(f.helpEntry);
                temp.append("\n");
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Failed to access field: " + field.getName(), e);
            }

        }

        try {
            file.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(temp.toString());
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage());
        }
    }
    /**
     * Loads the configuration for the given project
     * @param projectName project name for file path
     */
    public static void load(String projectName) {
        File file = new File(path + "config/" + projectName + "/figs.json");
        try {
            if (!file.exists()) {
                save(projectName);
                return;
            }
            String json = new String(readAllBytes(file.toPath()));
            LOGGER.debug(json);
            Figs temp = fromJson((JsonObject) JsonParser.parseString(json), FIGCLASS);
            assert temp != null;
            FIGS = temp;
            LOGGER.info("Figs loaded");
        } catch (Exception e) {
            LOGGER.error("Failed to load figs :(");
            LOGGER.error(e.getMessage());
        }
    }

    public static void rebuildIDs() {
        for (Field field : FIGS.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object o = field.get(FIGS);
                if (o instanceof Fig f) {
                    f.id = field.getName();
                }
            } catch (IllegalAccessException e) {
                LOGGER.error(e.getMessage());

            }

        }

    }



    /**
     * Sets a custom LogProvider
     * @param logger a LogProvider instance with complete methods
     */
    public void setLogger(LogProvider logger) {
        LOGGER = logger;
    }

    /**
     * Sets a custom path
     * @param p path for config/ to go in
     */
    public void setPath(String p) {
        path = p;
    }

    /**
     * Initializes a FigManager instance by loading Figs and running validation checks.
     * @param projectName name of project
     * @param projectVersion version
     * @param figs Figs instance
     */
    public void init(String projectName,String projectVersion, Figs figs) {

        LOGGER.info("Initializing FigManager for project: " + projectName + " v"+ projectVersion);
        name = projectName;
        version = projectVersion;
        FIGS = figs;
        FIGCLASS = figs.getClass();

        rebuildIDs();
        extension();
        if(!exName.isEmpty()) {
            LOGGER.info("Extension \""+exName+"\" loaded successfully!");
        } else {
            LOGGER.debug("Found no extension data, proceeding with base program.");
        }
        File infoFile = new File(path +"config/" + projectName + "/info.txt");
        if (!infoFile.exists()) {
            genInfo();
        }
        load(name);
        Fig.Result r = FIGS.validate();

        LOGGER.debug("Validation completed with "+ r.errorCount + " faults.");
        r.errors.forEach(error -> LOGGER.error(error));

        save(name);
        LOGGER.info("Initialized for "+projectName);

    }
    /**
     * Entrypoint for loading various expansion layers on top of the base Fig Manager.
     */
    public void extension() {

    }
    /**
     * Creates a JSON string from a Figs instance. It only includes values, all other metadata such as names and descriptions is redundant, so they are discarded and re-added when loadign from the String.
     * @param instance {@code Figs} instance to be converted
     * @return String of converted JSON
     */
    public static JsonObject toJson(Figs instance) {
        JsonObject output = new JsonObject();
        for (Field field : instance.getClass().getDeclaredFields()) {
            try {
                Fig figObj = (Fig) field.get(instance);
                if (figObj != null) {
                    output.add(field.getName(), figObj.toJson());
                    LOGGER.debug("Converted fig to JSON: " + field.getName());
                }
            } catch (Exception ex) {
                LOGGER.error("Failed to access field: "+ field.getName());
                LOGGER.error(ex.getMessage());
                LOGGER.error(Arrays.toString(ex.getStackTrace()));
            }
        }
        return output;
    }

    /**
     * Creates a Figs instance from a JSON string and a template class. Reconstructs Fig metadata using provided FigClass
     * @param figs JSON string to be converted
     * @param figClass Template Fig Class
     * @return <code>Figs</code> instance
     */
    public static <T extends Figs> T fromJson(JsonObject figs, Class<T> figClass) {
        T output;
        try {
            output = figClass.getDeclaredConstructor().newInstance();
        } catch (Exception ex) {
            LOGGER.error("Failed to access field: "+ figClass.getName());
            LOGGER.error(ex.getMessage());
            LOGGER.error(Arrays.toString(ex.getStackTrace()));
            return null;
        }
        if (figs == null || figs.isEmpty()) return output;
        try {
            for (Field field : output.getClass().getFields()) {
                if (figs.has(field.getName())) {
                    LOGGER.debug("Converted fig from JSON: " + field.getName());
                    if ( field.get(output) instanceof Fig f) {
                        Result r = f.fromJson(figs.get(field.getName()));
                        field.set(output, r.corrected);
                        if (r.errorCount > 0) {
                            LOGGER.warn("Validation issues loading field :" + field.getName());
                        }
                    }

                }
            }

        } catch (Exception ex) {
            LOGGER.error("Failed to load figs from JSON");
            LOGGER.error(ex.getMessage());
            LOGGER.error(Arrays.toString(ex.getStackTrace()));
        }

        return output;
    }

    public static void selfDestruct() {
        LOGGER.info("You're gonna have to try a bit harder to stop me...");
    }



}