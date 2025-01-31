package the.name.space.fhlintstone.packages;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javax.inject.Named;
import javax.inject.Singleton;

import org.hl7.fhir.utilities.json.model.JsonObject;
import org.hl7.fhir.utilities.npm.NpmPackage;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import the.name.space.fhlintstone.packages.PackageFileException.Reason;

/**
 * Default implementation of {@link IPackageRegistry}.
 */
@Named
@Singleton
public class PackageRegistry implements IPackageRegistry {

	final XLogger logger = XLoggerFactory.getXLogger(PackageRegistry.class);

	final Collection<IFhirPackage> packages = new ArrayList< >();

	@Override
	public IFhirPackage register(File packageFile) throws PackageFileException {
		this.logger.entry(packageFile);

		// ensure that we're dealing with a readable file
		final String packageFileName = packageFile.getAbsolutePath();
		if (!packageFile.isFile() || !packageFile.canRead()) {
			throw new PackageFileException(packageFileName, Reason.FILE_NOT_ACCESSIBLE);
		}

		// load the package contents
		this.logger.debug("Attempting to load package file {}", packageFileName);
		try (var is = new FileInputStream(packageFile)) {
			final var npmPackage = NpmPackage.fromPackage(is);
			final var manifest = npmPackage.getNpm();

			// extract and validate manifest information
			final var name = getSingleStringChecked(packageFileName, manifest, "name", Reason.MANIFEST_NAME_INVALID);
			final var version = getSingleStringChecked(packageFileName, manifest, "version",
					Reason.MANIFEST_VERSION_INVALID);
			final var canonical = getSingleStringChecked(packageFileName, manifest, "canonical",
					Reason.MANIFEST_CANONICAL_INVALID);
			URL canonicalURL;
			try {
				canonicalURL = new URI(canonical).toURL();
			} catch (final URISyntaxException e) {
				this.logger.error("Invalid canonical URL {} in package file {}", canonical, packageFileName, e);
				throw new PackageFileException(packageFileName, Reason.MANIFEST_CANONICAL_INVALID, e);
			}

			// check folder structure
			final var folders = npmPackage.getFolders();
			if (!folders.containsKey("package")) {
				throw new PackageFileException(packageFileName, Reason.NO_PACKAGE_FOLDER);
			}
			final var packageFolder = folders.get("package");

			this.logger.info("Loaded package {} version {} from file {}", name, version, packageFileName);

			// TODO extract dependencies
			final var dependencies = getDependencies(packageFileName, manifest);
			// final var dependencies = manifest.get("dependencies");

			// TODO extract contents
			// final var types = pkg.getTypes();
			// for (final String nextFile : packageFolder.listFiles()) {
			// if (nextFile.toLowerCase(Locale.US).endsWith(".json")) {
			// // String input = new String(packageFolder.getContent().get(nextFile),
			// StandardCharsets.UTF_8);
			// // IParser parser = getFhirContext().newJsonParser();
			// // parser.setParserErrorHandler(new LenientErrorHandler(false));
			// // IBaseResource resource = parser.parseResource(input);
			// // super.addResource(resource);
			// }
			// }

			final var fhirPackage = FhirPackage.builder().withSourceFile(packageFile).withName(name)
					.withVersion(version).withCanonicalURL(canonicalURL).withDependencies(dependencies).build();
			this.packages.add(fhirPackage);
			return this.logger.exit(fhirPackage);
		} catch (final IOException e) {
			throw new PackageFileException(packageFileName, Reason.ARCHIVE_FORMAT_ERROR, e);
		}
	}

	private String getSingleStringChecked(String packageFileName, JsonObject manifest, String name,
			PackageFileException.Reason failureReason) throws PackageFileException {
		this.logger.entry(name);
		final var entries = manifest.getStrings(name);
		if (entries.size() != 1) {
			throw new PackageFileException(packageFileName, failureReason);
		}
		return this.logger.exit(entries.getFirst());
	}

	private Map<String, String> getDependencies(String packageFileName, JsonObject manifest)
			throws PackageFileException {
		this.logger.entry(manifest);
		final var result = new HashMap<String, String>();

		// dependencies entry must exist and be an object
		// see https://hl7.org/fhir/packages.html#2.1.10.2: "A dependency on a core
		// package is required"
		final var deps = manifest.get("dependencies");
		if ((deps == null) || !deps.isJsonObject()) {
			throw new PackageFileException(packageFileName, Reason.MANIFEST_DEPENDENCIES_INVALID);
		}

		for (final var property : deps.asJsonObject().getProperties()) {
			final var dependencyName = property.getName();
			final var dependencyVersion = property.getValue();
			if (!dependencyVersion.isJsonString()) {
				this.logger.error("Version of dependency {} in package {} is not a string", dependencyName, packageFileName);
				throw new PackageFileException(packageFileName, Reason.MANIFEST_DEPENDENCIES_INVALID);
			}
			result.put(dependencyName, dependencyVersion.asJsonString().getValue());
		}

		return this.logger.exit(result);
	}

}
