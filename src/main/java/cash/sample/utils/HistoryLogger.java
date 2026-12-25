package cash.sample.utils;

import cash.sample.data.HistoryAction;
import java.util.Stack;

public class HistoryLogger {
    private Stack<HistoryAction> history;

    public HistoryLogger(Stack<HistoryAction> providedItemHistory) {
        this.history = providedItemHistory;
    }

    public void addToHistory(HistoryAction action) {
        history.push(action);
    }

    public void clearHistory() {
        history.clear();
    }
}
