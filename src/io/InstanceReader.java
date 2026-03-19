package io;

import model.*;

import java.io.*;
import java.util.*;

public class InstanceReader {

    public static Instance read(String path) throws IOException {
        Instance ins = new Instance();

        try (Scanner sc = new Scanner(new File(path))) {
            ins.totalNodesHeader = sc.nextInt();
            ins.extraHotels = sc.nextInt();
            ins.days = sc.nextInt();

            double tmax = sc.nextDouble(); 

            ins.tripMax = new double[ins.days];
            for (int d = 0; d < ins.days; d++) {
                ins.tripMax[d] = sc.nextDouble();
            }

            List<String[]> rows = new ArrayList<>();
            while (sc.hasNext()) {
                String name = sc.next();
                String x = sc.next();
                String y = sc.next();
                String si = sc.next();
                String st = sc.next(); 
                String oi = sc.next();
                String ci = sc.next();
                rows.add(new String[]{name, x, y, si, oi, ci});
            }

            for (int i = 0; i < rows.size(); i++) {
                String[] r = rows.get(i);
                String name = r[0];
                double x = Double.parseDouble(r[1]);
                double y = Double.parseDouble(r[2]);
                int score = (int) Double.parseDouble(r[3]);
                double open = Double.parseDouble(r[4]);
                double close = Double.parseDouble(r[5]);

                NodeType type = name.startsWith("H") ? NodeType.HOTEL : NodeType.CUSTOMER;
                Node node = new Node(i, name, type, x, y, score, open, close);

                ins.nodes.add(node);
                if (type == NodeType.HOTEL) ins.hotels.add(node);
                else ins.customers.add(node);
            }

            ins.startHotel = ins.hotels.get(0);
            ins.finalHotel = ins.hotels.get(1);
            ins.buildDistanceMatrix();
        }

        return ins;
    }
}