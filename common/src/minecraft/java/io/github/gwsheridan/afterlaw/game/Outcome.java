package io.github.gwsheridan.afterlaw.game;

enum Outcome {
    UNHANDLED, BLOCKED, APPLIED;

    static Outcome of(boolean applied) {
        return applied ? APPLIED : BLOCKED;
    }
}
