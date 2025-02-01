package the.name.space.fhlintstone.packages;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.inject.Named;
import javax.inject.Singleton;

import org.hl7.fhir.utilities.json.model.JsonObject;
import org.hl7.fhir.utilities.npm.NpmPackage;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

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
			throw new PackageFileException(String.format("Package file %s is not a file or could not be read", packageFileName));
		}

		// load the package contents
		this.logger.debug("Attempting to load package file {}", packageFileName);
		try (var is = new FileInputStream(packageFile)) {
			final var npmPackage = NpmPackage.fromPackage(is);
			final var manifest = npmPackage.getNpm();

			// extract and validate manifest information
			final var name = readName(packageFileName, manifest);
			final var version = readVersion(packageFileName, manifest);
			final var canonicalURL = readCanonicalURL(packageFileName, manifest);

			// check folder structure
			final var folders = npmPackage.getFolders();
			if (!folders.containsKey("package")) {
				throw new PackageFileException(String.format("Package file %s does not contain a package folder", packageFileName));
			}
			//			final var packageFolder = folders.get("package");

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

			final var fhirPackage = FhirPackage.builder()
					.withSourceFile(packageFile)
					.withName(name)
					.withVersion(version)
					.withCanonicalURL(canonicalURL)
					.withDependencies(dependencies)
					.build();
			this.packages.add(fhirPackage);
			return this.logger.exit(fhirPackage);
		} catch (final IOException e) {
			throw this.logger.throwing(new PackageFileException(String.format("Package file %s is not a valid .tar.gz archive or contains an invalid manifest", packageFileName), e));
		}
	}

	private String readName(final String packageFileName, JsonObject manifest) throws PackageFileException {
		this.logger.entry(manifest);
		final var entries = manifest.getStrings("name");
		if (entries.size() != 1) {
			throw this.logger.throwing(new PackageFileException(String.format("Manifest of package file %s contains an invalid name", packageFileName)));
		}
		return this.logger.exit(entries.getFirst());
	}

	private String readVersion(final String packageFileName, JsonObject manifest) throws PackageFileException {
		this.logger.entry(manifest);
		final var entries = manifest.getStrings("version");
		if (entries.size() != 1) {
			throw new PackageFileException(String.format("Manifest of package file %s contains an invalid version", packageFileName));
		}
		return this.logger.exit(entries.getFirst());
	}

	private Optional<URL> readCanonicalURL(final String packageFileName, JsonObject manifest) throws PackageFileException {
		this.logger.entry(manifest);
		final var entries = manifest.getStrings("canonical");
		switch(entries.size()) {
		case 0:
			this.logger.warn("Manifest of package file {} does not contain a canonical URL", packageFileName);
			return this.logger.exit(Optional.empty());
		case 1:
			final var canonical = entries.getFirst();
			try {
				final var canonicalURL = new URI(canonical).toURL();
				return this.logger.exit(Optional.of(canonicalURL));
			} catch (final MalformedURLException | URISyntaxException e) {
				throw new PackageFileException(String.format("Manifest of package file %s contains an invalid canonical URL %s", packageFileName, canonical));
			}
		default:
			throw new PackageFileException(String.format("Manifest of package file %s contains an invalid canonical URL", packageFileName));
		}
	}

	private Map<String, String> getDependencies(String packageFileName, JsonObject manifest) throws PackageFileException {
		this.logger.entry(manifest);
		final var result = new HashMap<String, String>();

		// dependencies entry must exist and be an object
		// see https://hl7.org/fhir/packages.html#2.1.10.2: "A dependency on a core
		// package is required"
		final var deps = manifest.get("dependencies");
		if ((deps == null) || !deps.isJsonObject()) {
			throw new PackageFileException(String.format("Manifest file of package file %s does not contain any dependencies.", packageFileName));
		}

		for (final var property : deps.asJsonObject().getProperties()) {
			final var dependencyName = property.getName();
			final var dependencyVersion = property.getValue();
			if (!dependencyVersion.isJsonString()) {
				this.logger.error("Version of dependency {} in package {} is not a string", dependencyName, packageFileName);
				throw new PackageFileException(String.format("Manifest file of package file %s contains an invalid dependency.", packageFileName));
			}
			result.put(dependencyName, dependencyVersion.asJsonString().getValue());
		}

		return this.logger.exit(result);
	}

}
