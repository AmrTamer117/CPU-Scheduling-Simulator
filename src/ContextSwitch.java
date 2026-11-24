public class ContextSwitch {
    private int CS;
    private int remainingCsTime = 0;
    private Process lastProcess = null;

    public ContextSwitch(int CS) {
        this.CS = CS;
    }

    public boolean isSwitching() {
        if (remainingCsTime > 0) {
            remainingCsTime--;
            return true;
        }
        return false;
    }

    public boolean shouldSwitch(Process selectedProcess) {
        if (csTime <= 0 || selectedProcess == null || lastProcess == null) {
            if (selectedProcess != null) {
                lastProcess = selectedProcess;
            }
            return false;
        }
        if (!selectedProcess.getId().equals(lastProcess.getId())) {
            remainingCsTime = csTime - 1;
            lastProcess = selectedProcess;
            return true;
        }

        return false;
    }
    public void resetLastProcess() {
        this.lastProcess = null;
    }
}