package the.name.space.fhlintstone.process;

/**
 * This exception signals that an error occurred during the process execution.
 */
public class ProcessException extends Exception {

	private static final long serialVersionUID = -7542228365963785686L;

	/**
	 * Constructs a new exception with the specified detail message and
	 * cause.
	 * @param message the detail message
	 * @param cause the cause
	 */
	public ProcessException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Constructs a new exception with the specified detail message.
	 * @param message the detail message
	 */
	public ProcessException(String message) {
		super(message);
	}

}
