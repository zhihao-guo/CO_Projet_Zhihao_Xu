package model;

import java.util.*;

public class Solution {
    public List<DayRoute> routes = new ArrayList<>();
    public double totalScore;
    public boolean feasible;

    public Solution deepCopy() {
        Solution copy = new Solution();
        for (DayRoute r : routes) {
            copy.routes.add(r.deepCopy());
        }
        copy.totalScore = totalScore;
        copy.feasible = feasible;
        return copy;
    }

    public Set<Integer> visitedCustomerIds() {
        Set<Integer> set = new HashSet<>();
        for (DayRoute r : routes) {
            for (Node c : r.customers) {
                set.add(c.id);
            }
        }
        return set;
    }
}