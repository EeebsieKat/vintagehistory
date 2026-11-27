package net.eeebsiekat.vintagehistory.entity.mudcat;

public enum MudcatState {
    IDLE, EATING, DIGESTING, EXPELLING;

    private static final MudcatState[] VALUES = values();

    public static MudcatState byId(int id) {
        return VALUES[Math.max(0, Math.min(id, VALUES.length - 1))];
    }
}