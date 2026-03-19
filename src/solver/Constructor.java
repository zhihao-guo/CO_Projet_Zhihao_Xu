package solver;

import model.*;

import java.util.*;

public class Constructor {

    public Solution buildInitialSolution(Instance ins) {
        List<Node> hotelChain = buildHotelChain(ins);
        Solution sol = new Solution();

        for (int d = 0; d < ins.days; d++) {
            sol.routes.add(new DayRoute(hotelChain.get(d), hotelChain.get(d + 1)));
        }

        greedyInsertCustomers(ins, sol);
        Evaluator.evaluateSolution(ins, sol);
        return sol;
    }

    private List<Node> buildHotelChain(Instance ins) {
        List<Node> hotels = ins.hotels;
        int D = ins.days;
        int H = hotels.size();

        boolean[][] reach = new boolean[D + 1][H];
        int[][] parent = new int[D + 1][H];
        for (int i = 0; i <= D; i++) Arrays.fill(parent[i], -1);

        int startIdx = 0;
        int finalIdx = 1;

        reach[0][startIdx] = true;

        for (int d = 1; d <= D; d++) {
            for (int h2 = 0; h2 < H; h2++) {
                for (int h1 = 0; h1 < H; h1++) {
                    if (!reach[d - 1][h1]) continue;
                    double dist = ins.d(hotels.get(h1), hotels.get(h2));
                    if (dist <= ins.tripMax[d - 1] + 1e-9) {
                        reach[d][h2] = true;
                        parent[d][h2] = h1;
                        break;
                    }
                }
            }
        }

        if (!reach[D][finalIdx]) {
            throw new RuntimeException("No feasible hotel chain found.");
        }

        LinkedList<Node> chain = new LinkedList<>();
        int cur = finalIdx;
        for (int d = D; d >= 1; d--) {
            chain.addFirst(hotels.get(cur));
            cur = parent[d][cur];
        }
        chain.addFirst(hotels.get(startIdx));
        return chain;
    }

    private void greedyInsertCustomers(Instance ins, Solution sol) {
        Set<Integer> visited = sol.visitedCustomerIds();
        boolean improved = true;

        while (improved) {
            improved = false;

            Node bestCustomer = null;
            int bestDay = -1;
            int bestPos = -1;
            double bestValue = -1.0;

            for (Node c : ins.customers) {
                if (visited.contains(c.id)) continue;

                for (int d = 0; d < sol.routes.size(); d++) {
                    DayRoute route = sol.routes.get(d);
                    List<Node> list = route.customers;

                    for (int pos = 0; pos <= list.size(); pos++) {
                        DayRoute test = route.deepCopy();
                        test.customers.add(pos, c);

                        Evaluator.RouteEval re = Evaluator.evaluateDay(ins, test, d);
                        if (!re.feasible) continue;

                        double addedDist = incrementalDistance(ins, route, c, pos);
                        if (addedDist <= 1e-9) addedDist = 1e-9;

                        double value = c.score / addedDist;
                        if (value > bestValue) {
                            bestValue = value;
                            bestCustomer = c;
                            bestDay = d;
                            bestPos = pos;
                        }
                    }
                }
            }

            if (bestCustomer != null) {
                sol.routes.get(bestDay).customers.add(bestPos, bestCustomer);
                visited.add(bestCustomer.id);
                improved = true;
            }
        }
    }

    private double incrementalDistance(Instance ins, DayRoute route, Node c, int pos) {
        Node prev = (pos == 0) ? route.startHotel : route.customers.get(pos - 1);
        Node next = (pos == route.customers.size()) ? route.endHotel : route.customers.get(pos);
        return ins.d(prev, c) + ins.d(c, next) - ins.d(prev, next);
    }
}