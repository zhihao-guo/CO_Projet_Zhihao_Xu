package model;

import java.util.ArrayList;
import java.util.List;

public class DayRoute {
    public Node startHotel;
    public Node endHotel;
    public List<Node> customers = new ArrayList<>();

    public DayRoute(Node startHotel, Node endHotel) {
        this.startHotel = startHotel;
        this.endHotel = endHotel;
    }

    public DayRoute deepCopy() {
        DayRoute copy = new DayRoute(startHotel, endHotel);
        copy.customers = new ArrayList<>(customers);
        return copy;
    }
}
