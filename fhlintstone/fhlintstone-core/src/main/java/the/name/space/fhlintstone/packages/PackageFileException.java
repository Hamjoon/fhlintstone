package the.name.space.fhlintstone.packages;

/**
 * This exception signals that a FHIR package file could not be processed by the package registry.
 */
public class PackageFileException extends Exception {

	private static final long serialVersionUID = 5097257248721269106L;

	public enum Reason {
		FILE_NOT_ACCESSIBLE,
		ARCHIVE_FORMAT_ERROR,
		NO_PACKAGE_FOLDER,
		MANIFEST_NAME_INVALID,
		MANIFEST_VERSION_INVALID,
		MANIFEST_CANONICAL_INVALID,
		MANIFEST_DEPENDENCIES_INVALID;

		String toFormatString() {
			switch(this) {
			case FILE_NOT_ACCESSIBLE:
				return "Package file %s is not a file or could not be read";
			case ARCHIVE_FORMAT_ERROR:
				return "Package file %s is not a valid .tar.gz archive";
			case NO_PACKAGE_FOLDER:
				return "Package file %s does not contain a package folder";
			case MANIFEST_NAME_INVALID:
				return "Manifest of package file %s contains an invalid name";
			case MANIFEST_VERSION_INVALID:
				return "Manifest of package file %s contains an invalid version";
			case MANIFEST_CANONICAL_INVALID:
				return "Manifest of package file %s contains an invalid canonical URL";
			case MANIFEST_DEPENDENCIES_INVALID:
				return "Manifest of package file %s contains invalid dependencies";
			default:
				return "%s is not a valid package file";
			}
		}
	}

	private final Reason reason;

	public PackageFileException(String fileName, Reason reason, Throwable cause) {
		super(String.format(reason.toFormatString(), fileName), cause);
		this.reason = reason;
	}

	public PackageFileException(String fileName, Reason reason) {
		super(String.format(reason.toFormatString(), fileName));
		this.reason = reason;
	}

	public Reason getReason() {
		return this.reason;
	}

}
