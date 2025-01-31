package the.name.space.fhlintstone.maven.plugin;

import java.io.File;

import org.apache.maven.plugins.annotations.Parameter;

/**
 * The configuration of a package source (currently always a file, but might be extended to cover e.g. package
 * downloads in the future).
 */
public class PackageSource {

	@Parameter(name = "sourceFile")
	private File sourceFile = null;

	/**
	 * Returns the source file
	 * @return the source file
	 */
	public File getSourceFile() {
		return this.sourceFile;
	}

	/**
	 * Sets the source file
	 * @param sourceFile the source file
	 */
	public void setSourceFile(File sourceFile) {
		this.sourceFile = sourceFile;
	}

}
