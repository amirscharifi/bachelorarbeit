package tau.smlab.syntech.richcontrollerwalker.ui.action;

import tau.smlab.syntech.richcontrollerwalker.util.IBreakpoint;

public record RunOutcome(Status status, int step, IBreakpoint breakpoint, String message){ 
	
	public enum Status {
		PASSED,
		BREAKPOINT,
		DEADLOCK,
		ERROR
	}
	
	public static RunOutcome passed() {
	    return new RunOutcome(Status.PASSED, -1, null, null);
	}

	public static RunOutcome deadlock(int step) {
	    return new RunOutcome(Status.DEADLOCK, step, null, null);
	}

	public static RunOutcome breakpoint(int step, IBreakpoint breakpoint) {
	    return new RunOutcome(Status.BREAKPOINT, step, breakpoint, null);
	}

	public static RunOutcome error(int step) {
	    return new RunOutcome(Status.ERROR, step, null, null);
	}
}
