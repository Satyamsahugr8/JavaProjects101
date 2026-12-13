class Config {
    private int loadCount;
    private Config() { loadCount++; }        // private: no outside 'new'

    // The holder is loaded only on first access, and the JVM makes it thread-safe.
    private static class Holder {
        static final Config INSTANCE = new Config();
    }

    static Config get() { return Holder.INSTANCE; }
    int getLoadCount() { return loadCount; }
}

enum EnumConfig {
    INSTANCE;                                 // an enum singleton, the simplest correct one
    int value = 42;
}

public class SingletonDemo {
    public static void main(String[] args) {
        Config a = Config.get();
        Config b = Config.get();
        System.out.println("Same instance? " + (a == b));
        System.out.println("Constructed times: " + a.getLoadCount());   // 1

        System.out.println("Enum singleton value: " + EnumConfig.INSTANCE.value);
    }
}
