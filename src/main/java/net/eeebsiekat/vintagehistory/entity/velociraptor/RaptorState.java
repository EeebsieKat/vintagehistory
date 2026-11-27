package net.eeebsiekat.vintagehistory.entity.velociraptor;

public enum RaptorState {
    IDLE, SLEEPING, ALERT, HUNTING, FLEEING, HIDING, BARTERING;

    private static final RaptorState[] VALUES = values();

    public static RaptorState byId(int id) {
        return VALUES[Math.max(0, Math.min(id, VALUES.length - 1))];
    }
}
