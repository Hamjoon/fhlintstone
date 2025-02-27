package the.name.space.fhlintstone.cli.config;

import jakarta.xml.bind.annotation.XmlElement;

/**
 * The configuration of a package source (currently always a file, but might be extended to cover e.g. package
 * downloads in the future).
 */
public class PackageSource {

	private String sourceFile = null;

	/**
	 * Returns the source file name
	 * @return the source file name
	 */
	@XmlElement(name = "sourceFile")
	public String getSourceFile() {
		return this.sourceFile;
	}

	/**
	 * Sets the source file name
	 * @param sourceFile the source file name
	 */
	public void setSourceFile(String sourceFile) {
		this.sourceFile = sourceFile;
	}

}
