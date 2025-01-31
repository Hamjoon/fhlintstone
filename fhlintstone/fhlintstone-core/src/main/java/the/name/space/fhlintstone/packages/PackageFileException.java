package the.name.space.fhlintstone.packages;

/**
 * This exception signals that a FHIR package file could not be processed by the package registry.
 */
public class PackageFileException extends Exception {

	private static final long serialVersionUID = 5097257248721269106L;

	/**
	 * The reason for the exception.
	 */
	public enum Reason {
		/**
		 * The package file is not a file or could not be read.
		 */
		FILE_NOT_ACCESSIBLE("Package file %s is not a file or could not be read"),

		/**
		 * The package file is not a valid .tar.gz archive.
		 */
		ARCHIVE_FORMAT_ERROR("Package file %s is not a valid .tar.gz archive"),

		/**
		 * The package file does not contain a package folder.
		 */
		NO_PACKAGE_FOLDER("Package file %s does not contain a package folder"),

		/**
		 * The manifest of the package file contains an invalid name.
		 */
		MANIFEST_NAME_INVALID("Manifest of package file %s contains an invalid name"),

		/**
		 * The manifest of the package file contains an invalid version
		 */
		MANIFEST_VERSION_INVALID("Manifest of package file %s contains an invalid version"),

		/**
		 * The manifest of the package file contains an invalid canonical URL
		 */
		MANIFEST_CANONICAL_INVALID("Manifest of package file %s contains an invalid canonical URL"),

		/**
		 * The manifest of the package file contains invalid dependencies
		 */
		MANIFEST_DEPENDENCIES_INVALID("Manifest of package file %s contains invalid dependencies");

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
	 * Creates a new {@link PackageFileException} with a wrapped exception.
	 * @param fileName the package file name
	 * @param reason the {@link Reason} for the exception
	 * @param cause the wrapped exception
	 */
	public PackageFileException(String fileName, Reason reason, Throwable cause) {
		super(String.format(reason.getFormatString(), fileName), cause);
		this.reason = reason;
	}

	/**
	 * Creates a new {@link PackageFileException} without a wrapped exception.
	 * @param fileName the package file name
	 * @param reason the {@link Reason} for the exception
	 */
	public PackageFileException(String fileName, Reason reason) {
		super(String.format(reason.getFormatString(), fileName));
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
