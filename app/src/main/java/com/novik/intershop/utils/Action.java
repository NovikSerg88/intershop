package com.novik.intershop.utils;

public enum Action {
    PLUS("plus"),
    MINUS("minus"),
    DELETE("delete");

    private final String value;

    Action(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Action getAction(String value) {
        for (Action action : Action.values()) {
            if (action.getValue().equals(value)) {
                return action;
            }
        }
        throw new IllegalArgumentException("Unknown action: " + value);
    }

}
