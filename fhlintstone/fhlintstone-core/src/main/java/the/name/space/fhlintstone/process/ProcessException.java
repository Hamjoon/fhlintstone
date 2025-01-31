package the.name.space.fhlintstone.process;

/**
 * This exception signals that an error occurred during the process execution.
 */
public class ProcessException extends Exception {

	private static final long serialVersionUID = -7542228365963785686L;

	/**
	 * The reason for the exception.
	 */
	public enum Reason {
		/**
		 * No source packages have been specified.
		 */
		PACKAGES_MISSING("No source packages have been specified"),

		/**
		 * Unable to register a source package.
		 */
		PACKAGE_REGISTRATION_ERROR("Unable to register a source package");

		private final String formatString;

		Reason(String formatString) {
			this.formatString = formatString;
		}

		String getFormatString() {
			return this.formatString;
		}
	}

	private final Reason reason;

	/**
	 * Creates a new {@link ProcessException} with a wrapped exception.
	 * @param reason the {@link Reason} for the exception
	 * @param cause the wrapped exception
	 */
	public ProcessException(Reason reason, Throwable cause) {
		super(reason.getFormatString(), cause);
		this.reason = reason;
	}

	/**
	 * Creates a new {@link ProcessException} without a wrapped exception.
	 * @param reason the {@link Reason} for the exception
	 */
	public ProcessException(Reason reason) {
		super(reason.getFormatString());
		this.reason = reason;
	}

	/**
	 * Returns the {@link Reason} for the exception
	 * @return the {@link Reason} for the exception
	 */
	public Reason getReason() {
		return this.reason;
	}

}
