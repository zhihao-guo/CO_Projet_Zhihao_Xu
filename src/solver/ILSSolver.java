package solver;

import model.*;

import java.util.*;

public class ILSSolver {

    private final Random random = new Random(42);

    public Solution solve(Instance ins, long timeLimitMillis) {
        LocalSearchSolver ls = new LocalSearchSolver();
        Constructor constructor = new Constructor();

        Solution current = ls.localSearch(ins, constructor.buildInitialSolution(ins));
        Solution best = current.deepCopy();

        int noImprove = 0;
        int maxNoImprove = 1000;

        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < timeLimitMillis) {
            Solution perturbed = perturb(ins, current, 3);
            Solution improved = ls.localSearch(ins, perturbed);

            if (improved.feasible && improved.totalScore > best.totalScore + 1e-9) {
                best = improved.deepCopy();
                current = improved.deepCopy();
                noImprove = 0;
            } else {
                current = improved.deepCopy();
                noImprove++;
            }

            // The optimal solution remains unchanged, then stop.
            if (noImprove >= maxNoImprove) {
                break;
            }
        }

        return best;
    }

    private Solution perturb(Instance ins, Solution sol, int k) {
        Solution s = sol.deepCopy();

        // 1) Randomly delete k customers
        List<int[]> positions = new ArrayList<>();
        for (int d = 0; d < s.routes.size(); d++) {
            for (int i = 0; i < s.routes.get(d).customers.size(); i++) {
                positions.add(new int[]{d, i});
            }
        }

        Collections.shuffle(positions, random);
        int removed = 0;
        Set<Integer> removedIds = new HashSet<>();

        for (int[] p : positions) {
            if (removed >= k) break;
            DayRoute r = s.routes.get(p[0]);
            if (p[1] < r.customers.size()) {
                Node c = r.customers.remove(p[1]);
                removedIds.add(c.id);
                removed++;
            }
        }

        // 2) Randomly change an intermediate hotel
        if (s.routes.size() >= 2) {
            int d = random.nextInt(s.routes.size() - 1);
            Node h = ins.hotels.get(random.nextInt(ins.hotels.size()));
            s.routes.get(d).endHotel = h;
            s.routes.get(d + 1).startHotel = h;
        }

        // 3) Try to randomly reinsert removed customers
        List<Node> removedCustomers = new ArrayList<>();
        for (Node c : ins.customers) {
            if (removedIds.contains(c.id)) {
                removedCustomers.add(c);
            }
        }
        Collections.shuffle(removedCustomers, random);

        for (Node c : removedCustomers) {
            boolean inserted = false;

            List<Integer> dayOrder = new ArrayList<>();
            for (int d = 0; d < s.routes.size(); d++) {
                dayOrder.add(d);
            }
            Collections.shuffle(dayOrder, random);

            for (int d : dayOrder) {
                DayRoute route = s.routes.get(d);

                List<Integer> posOrder = new ArrayList<>();
                for (int p = 0; p <= route.customers.size(); p++) {
                    posOrder.add(p);
                }
                Collections.shuffle(posOrder, random);

                for (int pos : posOrder) {
                    Solution test = s.deepCopy();
                    DayRoute testRoute = test.routes.get(d);

                    if (pos < 0 || pos > testRoute.customers.size()) continue;

                    testRoute.customers.add(pos, c);
                    Evaluator.evaluateSolution(ins, test);

                    if (test.feasible) {
                        s = test;
                        inserted = true;
                        break;
                    }
                }
                if (inserted) break;
            }
        }

        Evaluator.evaluateSolution(ins, s);
        return s.feasible ? s : sol.deepCopy();
    }
}