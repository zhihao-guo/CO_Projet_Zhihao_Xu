package model;

import java.util.ArrayList;
import java.util.List;

public class Instance {
    public int totalNodesHeader;
    public int extraHotels;
    public int days;

    public double[] tripMax;   // Td[d]
    public List<Node> nodes = new ArrayList<>();
    public List<Node> hotels = new ArrayList<>();
    public List<Node> customers = new ArrayList<>();

    public Node startHotel;    // first hotel in file
    public Node finalHotel;    // second hotel in file

    public double[][] dist;

    public void buildDistanceMatrix() {
        int n = nodes.size();
        dist = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                Node a = nodes.get(i);
                Node b = nodes.get(j);
                double dx = a.x - b.x;
                double dy = a.y - b.y;
                dist[i][j] = Math.hypot(dx, dy);
            }
        }
    }

    public double d(Node a, Node b) {
        return dist[a.id][b.id];
    }
}