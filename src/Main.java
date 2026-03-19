import io.InstanceReader;
import io.PrintSolution;
import io.SolutionWriter;
import model.Instance;
import model.Solution;
import solver.Constructor;
import solver.LocalSearchSolver;
import solver.ILSSolver;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Comparator;

public class Main {

    static final int RUNS = 10;
    static final long TIME_LIMIT = 120000;

    enum Method {
        GREEDY,
        LOCAL_SEARCH,
        ILS,
        ALL
    }

    public static void main(String[] args) throws Exception {
        Method method = Method.ALL;  // Change the algorithm selection here

        String instanceFolder = "instances";
        String solutionFolder = "solutions";
        String csvPath = "solutions/results.csv";

        File folder = new File(instanceFolder);
        File[] files = folder.listFiles();

        if (files == null) {
            System.out.println("Instance folder not found.");
            return;
        }

        // Sort by the numerical values ​​in the filenames
        Arrays.sort(files, Comparator.comparingInt(f -> extractNumber(f.getName())));
        
        Constructor greedy = new Constructor();
        LocalSearchSolver local = new LocalSearchSolver();
        ILSSolver ils = new ILSSolver();

        // The results are output in a CSV file.
        PrintWriter csvWriter = new PrintWriter(new FileWriter(csvPath));
        csvWriter.println("Instance,Method,Best,AVG(10),Temps(en ms)");

        System.out.printf("%-15s %-12s %8s %10s %14s%n",
        "Instance", "Method", "Best", "AVG(10)", "Temps(en ms)");
        System.out.println("-----------------------------------------------------------------");

        for (File file : files) {
            if (!file.getName().endsWith(".txt")) continue;

            Instance ins = InstanceReader.read(file.getPath());

            if (method == Method.GREEDY || method == Method.ALL)
                runExperiment(ins, file.getName(), "GREEDY", greedy, solutionFolder, csvWriter);

            if (method == Method.LOCAL_SEARCH || method == Method.ALL)
                runExperiment(ins, file.getName(), "LOCAL_SEARCH", local, solutionFolder, csvWriter);

            if (method == Method.ILS || method == Method.ALL) {
                runExperiment(ins, file.getName(), "ILS", ils, solutionFolder, csvWriter);
                if (method == Method.ALL)
                    System.out.println("-----------------------------------------------------------------");
            }
        }

        csvWriter.close();
    }

    private static int extractNumber(String fileName) {
        String number = fileName.replaceAll("\\D+", "");
        if (number.isEmpty()) return Integer.MAX_VALUE;
        return Integer.parseInt(number);
    }
    
    static void runExperiment(Instance ins,
                              String instanceName,
                              String methodName,
                              Object solver,
                              String solutionFolder,
                              PrintWriter csvWriter) throws Exception {

        double bestScore = -1;
        double sumScore = 0;
        long sumTime = 0;
        Solution bestSolution = null;

        for (int r = 0; r < RUNS; r++) {
            long start = System.currentTimeMillis();
            Solution sol = null;

            if (solver instanceof Constructor)
                sol = ((Constructor) solver).buildInitialSolution(ins);

            else if (solver instanceof LocalSearchSolver)
                sol = ((LocalSearchSolver) solver).solve(ins);

            else if (solver instanceof ILSSolver)
                sol = ((ILSSolver) solver).solve(ins, TIME_LIMIT);

            long end = System.currentTimeMillis();
            long runtime = end - start;

            sumScore += sol.totalScore;
            sumTime += runtime;

            if (sol.totalScore > bestScore) {
                bestScore = sol.totalScore;
                bestSolution = sol;
            }
        }

        double avgScore = sumScore / RUNS;
        long avgTime = sumTime / RUNS;

        System.out.printf("%-15s %-12s %8.0f %10.2f %10d%n",
                instanceName, methodName, bestScore, avgScore, avgTime);

        csvWriter.printf("%s,%s,%.0f,%.2f,%d%n",
                instanceName, methodName, bestScore, avgScore, avgTime);
        csvWriter.flush();

        // // Print the paths in the terminal.
        // if (bestSolution != null) 
        //     PrintSolution.print(bestSolution);

        // Generates the .sol file containing the optimal ILS solution and its path.
        if (methodName.equals("ILS")) {
            String solName = instanceName.replace(".txt", ".sol");
            SolutionWriter.write(solutionFolder + "/" + solName, bestSolution);
        }
    }
}