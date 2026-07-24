package programs.core;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

public class ProgramExecutor implements Closeable {
    List<Object> programs = new LinkedList<>();
    Iterator<Object> programIterator = null;
    InputStreamReader inputStreamReader;
    ExecutorService executor;

    public ProgramExecutor() {}

    public ProgramExecutor addProgram(Object program) {
        programs.add(program);
        return this;
    }
    public ProgramExecutor attachInputStream(InputStreamReader isr) {
        inputStreamReader = isr;
        return this;
    }
    public ProgramExecutor attachExecutor(ExecutorService executor) {
        this.executor = executor;
        return this;
    }

    public void processNextProgram() {
        if (programIterator == null) {
            programIterator = programs.iterator();
        }
        if (programIterator.hasNext()) {
            Object program = programIterator.next();
            if (program instanceof ProgramInputReader) {
                ((ProgramInputReader) program).readInput(inputStreamReader);
            }
            if (program instanceof Initialiser) {
                ((Initialiser) program).initialise();
            }

            if (program instanceof Runnable runnable) {
                if (this.executor != null) {
                    this.executor.submit(runnable);
                }
                else {
                    runnable.run();
                }
            }
        }
    }

    @Override
    public void close() throws IOException {
        for (Object program : programs) {
            if (program instanceof  PostExecutionCleaner) {
                ((PostExecutionCleaner) program).cleanUp();
            }
        }
        if (this.executor != null) {
            this.executor.close();
        }
        this.inputStreamReader.close();
    }
}
