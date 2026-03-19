package io;

import model.DayRoute;
import model.Node;
import model.Solution;

public class PrintSolution {

    public static void print(Solution sol) {
        for (DayRoute day : sol.routes) {
            StringBuilder line = new StringBuilder();
            line.append(" ").append(day.startHotel).append(" ");
            for (Node c : day.customers) {
                line.append(" ").append(c).append(" ");
            }
            line.append(" ").append(day.endHotel);
            System.out.println(line.toString());
        }
    }
}
