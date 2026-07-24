import programs.HelloWorld;
import programs.core.ProgramExecutor;

import java.io.IOException;
import java.io.InputStreamReader;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        try(ProgramExecutor programExecutor = new ProgramExecutor()) {
            programExecutor.attachInputStream(new InputStreamReader(System.in));
            programExecutor.addProgram(new HelloWorld());
            programExecutor.processNextProgram();

        } catch (IOException e) {
            e.printStackTrace();
        }


    }
}