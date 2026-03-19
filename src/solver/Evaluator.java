package solver;

import model.*;

import java.util.HashSet;
import java.util.Set;

public class Evaluator {

    public static class RouteEval {
        public boolean feasible;
        public double distance;
        public double score;
        public double endTime;
    }

    public static RouteEval evaluateDay(Instance ins, DayRoute route, int dayIndex) {
        RouteEval out = new RouteEval();

        double time = 0.0;
        double dist = 0.0;
        double score = 0.0;

        Node prev = route.startHotel;

        for (Node c : route.customers) {
            double travel = ins.d(prev, c);
            dist += travel;
            time += travel;

            double serviceStart = Math.max(time, c.open);
            if (serviceStart > c.close) {
                out.feasible = false;
                return out;
            }

            time = serviceStart; 
            score += c.score;
            prev = c;
        }

        double back = ins.d(prev, route.endHotel);
        dist += back;
        time += back;

        if (dist > ins.tripMax[dayIndex] + 1e-9) {
            out.feasible = false;
            return out;
        }

        out.feasible = true;
        out.distance = dist;
        out.score = score;
        out.endTime = time;
        return out;
    }

    public static void evaluateSolution(Instance ins, Solution sol) {
        sol.feasible = true;
        sol.totalScore = 0.0;

        Set<Integer> visited = new HashSet<>();

        for (int d = 0; d < sol.routes.size(); d++) {
            DayRoute r = sol.routes.get(d);

            if (d == 0 && r.startHotel.id != ins.startHotel.id) {
                sol.feasible = false; return;
            }
            if (d == sol.routes.size() - 1 && r.endHotel.id != ins.finalHotel.id) {
                sol.feasible = false; return;
            }
            if (d > 0) {
                if (sol.routes.get(d - 1).endHotel.id != r.startHotel.id) {
                    sol.feasible = false; return;
                }
            }

            for (Node c : r.customers) {
                if (!c.isCustomer() || visited.contains(c.id)) {
                    sol.feasible = false; return;
                }
                visited.add(c.id);
            }

            RouteEval re = evaluateDay(ins, r, d);
            if (!re.feasible) {
                sol.feasible = false; return;
            }
            sol.totalScore += re.score;
        }
    }

    public static boolean isFeasible(Instance ins, Solution sol) {
        evaluateSolution(ins, sol);
        return sol.feasible;
    }

    public static double score(Instance ins, Solution sol) {
        evaluateSolution(ins, sol);
        return sol.feasible ? sol.totalScore : -1e18;
    }
}
