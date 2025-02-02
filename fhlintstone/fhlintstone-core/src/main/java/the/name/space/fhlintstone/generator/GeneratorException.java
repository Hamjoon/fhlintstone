package the.name.space.fhlintstone.generator;

/**
 * This exception signals an error within the code generation process.
 */
public class GeneratorException extends Exception {

	private static final long serialVersionUID = -5625778591829870361L;

	/**
	 * Constructs a new exception with the specified detail message and
	 * cause.
	 * @param message the detail message
	 * @param cause the cause
	 */
	public GeneratorException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Constructs a new exception with the specified detail message.
	 * @param message the detail message
	 */
	public GeneratorException(String message) {
		super(message);
	}

}
