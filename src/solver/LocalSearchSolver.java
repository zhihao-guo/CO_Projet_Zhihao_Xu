package solver;

import model.*;

import java.util.*;

public class LocalSearchSolver {

    public Solution solve(Instance ins) {
        Constructor constructor = new Constructor();
        Solution current = constructor.buildInitialSolution(ins);
        return localSearch(ins, current);
    }

    public Solution localSearch(Instance ins, Solution initial) {
        Solution best = initial.deepCopy();
        Evaluator.evaluateSolution(ins, best);

        boolean improved = true;
        while (improved) {
            improved = false;

            Solution s1 = bestInsert(ins, best);
            if (s1.totalScore > best.totalScore + 1e-9) {
                best = s1;
                improved = true;
                continue;
            }

            Solution s2 = bestIntraRelocate(ins, best);
            if (s2.totalScore > best.totalScore + 1e-9) {
                best = s2;
                improved = true;
                continue;
            }

            Solution s3 = bestInterRelocate(ins, best);
            if (s3.totalScore > best.totalScore + 1e-9) {
                best = s3;
                improved = true;
                continue;
            }

            Solution s4 = bestExchangeVisitedUnvisited(ins, best);
            if (s4.totalScore > best.totalScore + 1e-9) {
                best = s4;
                improved = true;
                continue;
            }

            Solution s5 = bestHotelChange(ins, best);
            if (s5.totalScore > best.totalScore + 1e-9) {
                best = s5;
                improved = true;
                continue;
            }
        }

        return best;
    }

    private Solution bestInsert(Instance ins, Solution base) {
        Solution best = base.deepCopy();
        Evaluator.evaluateSolution(ins, best);

        Set<Integer> visited = base.visitedCustomerIds();

        for (Node c : ins.customers) {
            if (visited.contains(c.id)) continue;

            for (int d = 0; d < base.routes.size(); d++) {
                int size = base.routes.get(d).customers.size();

                for (int pos = 0; pos <= size; pos++) {
                    Solution cand = base.deepCopy();
                    DayRoute candRoute = cand.routes.get(d);

                    if (pos < 0 || pos > candRoute.customers.size()) continue;

                    candRoute.customers.add(pos, c);

                    Evaluator.evaluateSolution(ins, cand);
                    if (cand.feasible && cand.totalScore > best.totalScore + 1e-9) {
                        best = cand;
                    }
                }
            }
        }
        return best;
    }

    private Solution bestIntraRelocate(Instance ins, Solution base) {
        Solution best = base.deepCopy();
        Evaluator.evaluateSolution(ins, best);

        for (int d = 0; d < base.routes.size(); d++) {
            int m = base.routes.get(d).customers.size();

            for (int i = 0; i < m; i++) {
                for (int j = 0; j <= m; j++) {
                    if (j == i || j == i + 1) continue;

                    Solution cand = base.deepCopy();
                    DayRoute route = cand.routes.get(d);

                    Node moved = route.customers.remove(i);

                    int newPos = j;
                    if (j > i) newPos = j - 1;

                    if (newPos < 0 || newPos > route.customers.size()) continue;

                    route.customers.add(newPos, moved);

                    Evaluator.evaluateSolution(ins, cand);
                    if (cand.feasible && cand.totalScore > best.totalScore + 1e-9) {
                        best = cand;
                    }
                }
            }
        }
        return best;
    }

    private Solution bestInterRelocate(Instance ins, Solution base) {
        Solution best = base.deepCopy();
        Evaluator.evaluateSolution(ins, best);

        for (int d1 = 0; d1 < base.routes.size(); d1++) {
            for (int d2 = 0; d2 < base.routes.size(); d2++) {
                if (d1 == d2) continue;

                int size1 = base.routes.get(d1).customers.size();
                int size2 = base.routes.get(d2).customers.size();

                for (int i = 0; i < size1; i++) {
                    for (int pos = 0; pos <= size2; pos++) {
                        Solution cand = base.deepCopy();
                        DayRoute r1 = cand.routes.get(d1);
                        DayRoute r2 = cand.routes.get(d2);

                        Node moved = r1.customers.remove(i);

                        if (pos < 0 || pos > r2.customers.size()) continue;

                        r2.customers.add(pos, moved);

                        Evaluator.evaluateSolution(ins, cand);
                        if (cand.feasible && cand.totalScore > best.totalScore + 1e-9) {
                            best = cand;
                        }
                    }
                }
            }
        }
        return best;
    }

    private Solution bestExchangeVisitedUnvisited(Instance ins, Solution base) {
        Solution best = base.deepCopy();
        Evaluator.evaluateSolution(ins, best);

        Set<Integer> visited = base.visitedCustomerIds();

        for (int d = 0; d < base.routes.size(); d++) {
            int m = base.routes.get(d).customers.size();

            for (int i = 0; i < m; i++) {
                for (Node cNew : ins.customers) {
                    if (visited.contains(cNew.id)) continue;

                    Solution cand = base.deepCopy();
                    cand.routes.get(d).customers.set(i, cNew);

                    Evaluator.evaluateSolution(ins, cand);
                    if (cand.feasible && cand.totalScore > best.totalScore + 1e-9) {
                        best = cand;
                    }
                }
            }
        }
        return best;
    }

    private Solution bestHotelChange(Instance ins, Solution base) {
        Solution best = base.deepCopy();
        Evaluator.evaluateSolution(ins, best);

        int D = base.routes.size();

        for (int d = 0; d < D - 1; d++) {
            for (Node h : ins.hotels) {
                Solution cand = base.deepCopy();
                cand.routes.get(d).endHotel = h;
                cand.routes.get(d + 1).startHotel = h;

                Evaluator.evaluateSolution(ins, cand);
                if (cand.feasible && cand.totalScore > best.totalScore + 1e-9) {
                    best = cand;
                }
            }
        }
        return best;
    }
}