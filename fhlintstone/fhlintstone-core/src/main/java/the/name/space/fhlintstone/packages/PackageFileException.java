package the.name.space.fhlintstone.packages;

/**
 * This exception signals that a FHIR package file could not be processed by the package registry.
 */
public class PackageFileException extends Exception {

	private static final long serialVersionUID = 5097257248721269106L;

	/**
	 * Constructs a new exception with the specified detail message and
	 * cause.
	 * @param message the detail message
	 * @param cause the cause
	 */
	public PackageFileException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Constructs a new exception with the specified detail message.
	 * @param message the detail message
	 */
	public PackageFileException(String message) {
		super(message);
	}

}
