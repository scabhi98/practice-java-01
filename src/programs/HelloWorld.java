package programs;

import programs.core.Initialiser;
import programs.core.PostExecutionCleaner;
import programs.core.ProgramInputReader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class HelloWorld implements ProgramInputReader, Initialiser, PostExecutionCleaner, Runnable {

    String name = "";
    @Override
    public void initialise() {
        System.out.println("Program Initialised");
    }

    @Override
    public void cleanUp() {
        name = "";
        System.out.println("Cleanup successful");
    }

    @Override
    public void run() {
        System.out.println("Hello " + name + "!");
    }

    @Override
    public void readInput(InputStreamReader isr) {
        BufferedReader br = new BufferedReader(isr);
        try {
            name = br.readLine();
        } catch (IOException e) {
            name = "Unknown";
        }
    }
}
