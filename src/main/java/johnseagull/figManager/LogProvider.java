package johnseagull.figManager;

public class LogProvider {
    public String source;
    public LogProvider(String source) {
        this.source = source;
    }
    public void info(String info){
        System.out.println(info);
    }
    public void warn(String warn){
        System.out.println(warn);
    }
    public void error(String error){
        System.err.println(error);
    }
    public void debug(String debug){
        System.out.println(debug);
    }
}
