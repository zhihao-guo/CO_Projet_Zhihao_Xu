package model;

public class Node {
    public final int id;
    public final String name;
    public final NodeType type;
    public final double x;
    public final double y;
    public final int score;
    public final double open;
    public final double close;

    public Node(int id, String name, NodeType type, double x, double y, int score, double open, double close) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.x = x;
        this.y = y;
        this.score = score;
        this.open = open;
        this.close = close;
    }

    public boolean isHotel() {
        return type == NodeType.HOTEL;
    }

    public boolean isCustomer() {
        return type == NodeType.CUSTOMER;
    }

    @Override
    public String toString() {
        return name;
    }
}
