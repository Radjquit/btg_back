package src.appname;

import java.io.FileInputStream;
import java.io.IOException;

public class SonarDemo {

    // Bug: resource is never closed (rule S2095)
    public int readFirstByte(String path) throws IOException {
        FileInputStream in = new FileInputStream(path);
        return in.read();
    }

    // Bug: null pointer dereference (S2259)
    public int nullDeref() {
        String value = null;
        return value.length();
    }

    // Bug: identical operands on both sides (S1764)
    public boolean alwaysTrue(int a) {
        return a == a;
    }

    // Vulnerability / security hotspot: hard-coded credentials (S2068)
    public boolean login(String input) {
        String password = "admin123";
        return password.equals(input);
    }

    // Code smells: unused variable (S1481), System.out usage (S106)
    public void smell() {
        int unused = 42;
        System.out.println("smell");
    }
}