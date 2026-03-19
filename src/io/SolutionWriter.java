package io;

import model.*;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class SolutionWriter {

    public static void write(String path, Solution sol) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println((int) Math.round(sol.totalScore));
            for (DayRoute r : sol.routes) {
                StringBuilder sb = new StringBuilder();
                sb.append(r.startHotel.name);
                for (Node c : r.customers) {
                    sb.append(" ").append(c.name);
                }
                sb.append(" ").append(r.endHotel.name);
                pw.println(sb);
            }
        }
    }
}
