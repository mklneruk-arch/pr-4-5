import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class SmartHomeLab {


    interface RemoteControl {

        void executeCommand(String command);


        default String runDiagnostics() {
            return "General Diagnostics: Connection OK. Ping < 10ms.";
        }
    }


    static abstract class SmartDevice implements RemoteControl {
        protected String id;
        protected String name;
        protected boolean isOn;

        public SmartDevice(String name) {
            this.id = UUID.randomUUID().toString().substring(0, 8);
            this.name = name;
            this.isOn = false;
        }

        public void turnOn() {
            this.isOn = true;
            System.out.println("[" + name + "] is now ON.");
        }

        public void turnOff() {
            this.isOn = false;
            System.out.println("[" + name + "] is now OFF.");
        }

        public String getName() { return name; }
        public boolean isOn() { return isOn; }


        public abstract double getPowerUsageWatts();
    }


    static class SmartLight extends SmartDevice {
        private int brightness = 100;

        public SmartLight(String name) { super(name); }

        @Override
        public void executeCommand(String command) {
            if (command.startsWith("DIM")) {
                this.brightness = 50;
                System.out.println(name + ": Dimmed to 50%");
            } else {
                System.out.println(name + ": Unknown light command");
            }
        }

        @Override
        public double getPowerUsageWatts() {
            return isOn ? 10.5 : 0.5;
        }

    }


    static class Thermostat extends SmartDevice {
        private double temperature = 22.0;

        public Thermostat(String name) { super(name); }

        @Override
        public void executeCommand(String command) {
            if (command.startsWith("SET_TEMP")) {
                this.temperature = Double.parseDouble(command.split(" ")[1]);
                System.out.println(name + ": Temperature set to " + temperature);
            }
        }

        @Override
        public double getPowerUsageWatts() {
            return isOn ? 1500.0 : 5.0; 
        }


        @Override
        public String runDiagnostics() {
            return "Thermostat Diagnostics: Sensors Calibrated. Gas pressure OK.";
        }
    }


    static class RobotVacuum extends SmartDevice {
        private int batteryLevel = 100;

        public RobotVacuum(String name) { super(name); }

        @Override
        public void executeCommand(String command) {
            if (command.equals("CLEAN")) {
                batteryLevel -= 10;
                System.out.println(name + ": Cleaning started.");
            } else if (command.equals("DOCK")) {
                System.out.println(name + ": Returning to base.");
            }
        }

        @Override
        public double getPowerUsageWatts() {
            return isOn ? 50.0 : 2.0;
        }
    }


    enum DeviceType { LIGHT, THERMOSTAT, VACUUM }

    static class DeviceFactory {
        public static SmartDevice createDevice(DeviceType type, String name) {
            switch (type) {
                case LIGHT: return new SmartLight(name);
                case THERMOSTAT: return new Thermostat(name);
                case VACUUM: return new RobotVacuum(name);
                default: throw new IllegalArgumentException("Unknown device type");
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Демонстрація Поліморфізму ===");
        runDemo();

        System.out.println("\n=== Запуск Модульних Тестів ===");
        runUnitTests();
    }

    private static void runDemo() {

        List<SmartDevice> homeDevices = new ArrayList<>();
        
        homeDevices.add(DeviceFactory.createDevice(DeviceType.LIGHT, "Living Room Light"));
        homeDevices.add(DeviceFactory.createDevice(DeviceType.THERMOSTAT, "Main HVAC"));
        homeDevices.add(DeviceFactory.createDevice(DeviceType.VACUUM, "RoboCleaner"));

        for (SmartDevice device : homeDevices) {
            System.out.println("--- Processing: " + device.getName() + " ---");
            
  
            device.turnOn();
            

            System.out.println("Current Power: " + device.getPowerUsageWatts() + "W");


            System.out.println("Status: " + device.runDiagnostics());


            if (device instanceof SmartLight) device.executeCommand("DIM");
            if (device instanceof Thermostat) device.executeCommand("SET_TEMP 24.5");
            if (device instanceof RobotVacuum) device.executeCommand("CLEAN");
        }
    }


    private static void runUnitTests() {
        int passed = 0;
        int failed = 0;

        try {
        
            SmartDevice d1 = DeviceFactory.createDevice(DeviceType.LIGHT, "TestLight");
            assertCondition(d1 instanceof SmartLight, "Factory creates SmartLight");
            passed++;

       
            String diag1 = d1.runDiagnostics();
            assertCondition(diag1.contains("General"), "SmartLight uses default diagnostics");
            passed++;

 
            SmartDevice d2 = DeviceFactory.createDevice(DeviceType.THERMOSTAT, "TestThermo");
            String diag2 = d2.runDiagnostics();
            assertCondition(diag2.contains("Sensors"), "Thermostat overrides diagnostics");
            passed++;

            
            d1.turnOn(); 
            d2.turnOn(); 
            assertCondition(d1.getPowerUsageWatts() == 10.5, "Light power calc correct");
            assertCondition(d2.getPowerUsageWatts() == 1500.0, "Thermostat power calc correct");
            passed++;

   
            d1.turnOff();
            assertCondition(d1.getPowerUsageWatts() == 0.5, "Light standby power correct");
            passed++;


            try {

                SmartDevice d3 = DeviceFactory.createDevice(DeviceType.VACUUM, "ValidName");
                assertCondition(d3.getName().equals("ValidName"), "Factory assigns names correctly");
                passed++;
            } catch (Exception e) {
               throw new RuntimeException("Factory logic error");
            }

        } catch (Exception e) {
            System.err.println("TEST FAILED: " + e.getMessage());
            failed++;
        }

        System.out.println("Tests passed: " + passed + ", Failed: " + failed);
    }

    private static void assertCondition(boolean condition, String testName) {
        if (!condition) throw new RuntimeException(testName + " FAILED");
        System.out.println("[TEST] " + testName + ": OK");
    }
}