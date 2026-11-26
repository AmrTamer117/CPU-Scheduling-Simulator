public class ContextSwitch {
    private final int CS;
    private int remainingCsTime = 0;
    private Process lastProcess = null;
    private boolean switchCompleted = false;

    public ContextSwitch(int CS) {
        if (CS < 0) {
            throw new IllegalArgumentException("Context-switch time cannot be negative");
        }
        this.CS = CS;
    }

    public boolean isSwitching() {
        if (remainingCsTime > 0) {
            remainingCsTime--;
            if (remainingCsTime == 0) {
                switchCompleted = true;
            }
            return true;
        }
        return false;
    }

    public boolean shouldSwitch(Process selectedProcess) {
        if (CS == 0 || selectedProcess == null || lastProcess == null
                || selectedProcess.getId().equals(lastProcess.getId())) {
            return false;
        }

        if (switchCompleted || remainingCsTime > 0) {
            return false;
        }

        remainingCsTime = CS - 1;
        switchCompleted = (remainingCsTime == 0);
        return true;
    }

    public void markRunning(Process process) {
        if (process != null) {
            lastProcess = process;
        }
        switchCompleted = false;
    }
    public boolean hasPendingSwitch() {
        return remainingCsTime > 0 || switchCompleted;
    }

    public void resetLastProcess() {
        lastProcess = null;
        remainingCsTime = 0;
        switchCompleted = false;
    }
}
