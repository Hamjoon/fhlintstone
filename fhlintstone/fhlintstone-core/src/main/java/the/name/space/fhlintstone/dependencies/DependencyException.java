package the.name.space.fhlintstone.dependencies;

/**
 * This exception signals an error during the creation of the dependency graph.
 */
public class DependencyException extends Exception {

	private static final long serialVersionUID = 3625905773017132837L;

	/**
	 * Constructs a new exception with the specified detail message and
	 * cause.
	 * @param message the detail message
	 * @param cause the cause
	 */
	public DependencyException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Constructs a new exception with the specified detail message.
	 * @param message the detail message
	 */
	public DependencyException(String message) {
		super(message);
	}

}
