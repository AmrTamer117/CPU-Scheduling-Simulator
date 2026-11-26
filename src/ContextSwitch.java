public class ContextSwitch {
    private final int CS;
    private int remainingCsTime = 0;
    private Process lastProcess = null;
    private Process switchingTarget = null;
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
        if (CS == 0 || selectedProcess == null || lastProcess == null) {
            return false;
        }

        if (switchCompleted && switchingTarget != null
                && selectedProcess.getPid() == switchingTarget.getPid()) {
            return false;
        }

        if (!switchCompleted && remainingCsTime == 0
                && selectedProcess.getPid() == lastProcess.getPid()) {
            return false;
        }

        switchingTarget = selectedProcess;
        remainingCsTime = CS - 1;
        switchCompleted = (remainingCsTime == 0);
        return true;
    }

    public void markRunning(Process process) {
        if (process != null) {
            lastProcess = process;
        }
        switchingTarget = null;
        switchCompleted = false;
    }

    public boolean hasPendingSwitch() {
        return remainingCsTime > 0 || switchCompleted;
    }

    public boolean isSwitchingToDifferentTarget(Process candidate) {
        return hasPendingSwitch() && candidate != null && switchingTarget != null
                && candidate.getPid() != switchingTarget.getPid();
    }

    public void abortPendingSwitch() {
        switchingTarget = null;
        remainingCsTime = 0;
        switchCompleted = false;
    }

    public void resetLastProcess() {
        lastProcess = null;
        switchingTarget = null;
        remainingCsTime = 0;
        switchCompleted = false;
    }
}