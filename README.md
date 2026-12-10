# FigManager

FigManager is a versatile configuration manager. It has various option types ("figs") and can easily be expanded using a simple extendable design.

It uses GSON to write and load configuration files to and from `.json` files. 

## Configurations for the configuration manager
A `FigManager` instance can have the following configured before initialization:
- A path for configuration files
- A project name
- A project version
- A `LogProvider`

## LogProvider
FigMAanager logs whenever there is a malformed value or when saving and loading, so to make sure you see its output in whatever console you need (SLF4J, System.out, etc), I made it so you can create your own `LogProvider` instance in which you can set what to do with different types of messages, letting you forward them to whatever logger your project uses (you could also use it to completely silence FigManager). 

## Figs
The basic configuration object.

This unmodified version has quite a few Fig types built in:
- `Fig` - base Fig type that stores a human readable name, description and default value
  - `NumFig` - number related Figs that store a minimum value, and maximum value on top of `Fig`'s base fields
    - `IntFig` - stores an integer
    - `FloatFig` - stores a float
    - `LongFig` - stores a long
    - `DoubleFig` - stores a double
  - `StringFig` - holds a string as well as a maximum length
  - `BooleanFig` - holds a boolean value
 
### Experimental Figs - Not completely functional and probably very broken right now
  - `CollectionFig` - collection related Figs that store a maximum length, display length, and an `ItemProperties` instance
    - `ListFig` - stores a list of `Item`s as well as a description of what the items are for
    - `MapFig` - stores a map of a `String` and `Item` as well as a description for both the key and the value

## Data validation

Each `Fig` object has its own `validate` method which updates its internal value to align with its rules as well as returning a `Result` object that can contain error messages and if the Fig was changed.

## Storage

Each `Fig` object has its own `toJson`/`fromJson` methods which create a Json element from its data / updates its data based on a given Json element.
Once all Figs are validated, they are written to a `figs.json` file in FigManager's set directory.
Upon the first time a `FigManager` instance is initialized in a new directory, two file will be created:
- `config/figs.json` - the JSON file where options are stored
- `config/info.txt` - a text file containing object properties for editing outside a GUI. **THIS FEATURE IS A WORK IN PROGRESS AND IS KINDA BROKEN RIGHT NOW**

# Setup

Dependancies:
- GSON 2.11
- Java 21+

### Setting up environment
FigManager is not on a public Maven repository so you will need to add it to your MavenLocal repository.

To add it to your machine, clone the repo and run the gradle task named `publicToMAvenLocal`. Once it builds, add it to your project along with GSON like so:
```gradle
repositories {
    mavenLocal() //if not already there
}
dependencies {
    implementation("johnseagull:figmanager:3.0")
    implementation("com.google.code.gson:gson:2.11.0")
}
```
> [!NOTE]
> If you are distributing your project prebuilt, you should include FigManager by means of ShadowGradle, JPackage or your preferred tool.

### Creating a `Figs` class
Before you initialize a `FigManager` instance you need a `Figs` file that holds all the options your program will need to access.

```java
public class Figs extends johnseagull.figManager.Figs {
    public BooleanFig thisIsABoolean = new BooleanFig("This is a boolean","It can be true or false!",true);
    public IntFig someInteger = new IntFig("Really cool integer value","Really cool description for the really cool integer value",0,-25,25);
    public StringFig text = new StringFig("This Fig can hold text","description","This is its default value",Integer.MAX_VALUE);
}
```
### Starting a FigManager instance
Now you have a `Figs` class. Here's how to start up a `FigManager` instance.

```java
Figs figs = new Figs(); // the Figs file you just made
FigManager figManager = new FigManager();
figManager.setLogger(LOGGER); // the LogProvider you made
figManager.setPath(configDir +"/"); // the path for config files
figManager.init("project name","v3.14",figs);
figs = (Figs) FigManager.FIGS; // rebind to FigManager's copy
```
### Reading, writing, and saving
Now you can read and write to your Figs all you want, just remember to save at some point (on app close / on option field update)
```java
System.out.println(figs.text.value); // reading

figs.someInteger.value += 20; // writing

figManager.save("project name"); // saving
```


