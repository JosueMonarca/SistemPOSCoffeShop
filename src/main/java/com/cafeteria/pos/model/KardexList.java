package com.cafeteria.pos.model;

import java.util.List;

public class KardexList {
    private List<KardexEntry> movements;

    public List<KardexEntry> getMovements() { return movements; }
    public void setMovements(List<KardexEntry> movements) { this.movements = movements; }
}
