package the.name.space.fhlintstone.packages;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.utilities.json.model.JsonObject;
import org.hl7.fhir.utilities.npm.NpmPackage;
import org.hl7.fhir.utilities.npm.NpmPackage.NpmPackageFolder;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;

import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.parser.IParser;
import ca.uhn.fhir.parser.LenientErrorHandler;
import the.name.space.fhlintstone.process.IContextProvider;

/**
 * Default implementation of {@link IPackageRegistry}.
 */
@Named
@Singleton
public class PackageRegistry implements IPackageRegistry {

	/**
	 * Structure used to transfer the values extracted from the resource URI (may
	 * also contain a version).
	 */
	private record ResourceURIContents(Optional<URI> uri, Optional<String> version) {
	}

	/**
	 * Structure used to keep the information extracted for a resource during the
	 * package scan process.
	 */
	private record ResourceInformation(FhirResourceType resourceType, URI uri, Optional<String> version,
			IFhirPackage fhirPackage, IBaseResource resource) {
	}

	final XLogger logger = XLoggerFactory.getXLogger(PackageRegistry.class);

	private final IContextProvider contextProvider;

	final Collection<IFhirPackage> packages = new ArrayList<>();

	Multimap<IFhirPackage, ResourceInformation> resourcesByPackage = MultimapBuilder.hashKeys().linkedListValues()
			.build();
	Multimap<URI, ResourceInformation> resourcesByURI = MultimapBuilder.hashKeys().linkedListValues().build();
	Multimap<FhirResourceType, ResourceInformation> resourcesByType = MultimapBuilder.hashKeys().linkedListValues()
			.build();

	/**
	 * Constructor for dependency injection
	 * @param contextProvider the {@link IContextProvider} to use
	 */
	@Inject
	public PackageRegistry(IContextProvider contextProvider) {
		this.contextProvider = contextProvider;
	}

	@Override
	public IFhirPackage register(File packageFile) throws PackageFileException {
		this.logger.entry(packageFile);

		// ensure that we're dealing with a readable file
		final String packageFileName = packageFile.getAbsolutePath();
		if (!packageFile.isFile() || !packageFile.canRead()) {
			throw new PackageFileException(
					String.format("Package file %s is not a file or could not be read", packageFileName));
		}

		// load the package contents
		this.logger.debug("Attempting to load package file {}", packageFileName);
		try (var is = new FileInputStream(packageFile)) {
			// prepare access to contents and check folder structure
			final var npmPackage = NpmPackage.fromPackage(is);
			final var folders = npmPackage.getFolders();
			if (!folders.containsKey("package")) {
				throw new PackageFileException(
						String.format("Package file %s does not contain a package folder", packageFileName));
			}

			// extract and validate manifest information
			final var fhirPackage = loadPackageHeader(packageFile, npmPackage);

			// check folder structure and read contents
			readPackageContents(fhirPackage, folders.get("package"));

			this.logger.info("Loaded package {} version {} from file {}", fhirPackage.getName(),
					fhirPackage.getVersion(), packageFileName);
			return this.logger.exit(fhirPackage);
		} catch (final IOException e) {
			throw this.logger.throwing(new PackageFileException(
					String.format("Package file %s is not a valid .tar.gz archive or contains an invalid manifest",
							packageFileName),
					e));
		}
	}

	private IFhirPackage loadPackageHeader(File packageFile, NpmPackage npmPackage) throws PackageFileException {
		this.logger.entry(npmPackage);
		final var packageFileName = packageFile.getAbsolutePath();
		final var manifest = npmPackage.getNpm();
		final var name = readName(packageFileName, manifest);
		final var version = readVersion(packageFileName, manifest);
		final var canonicalURL = readCanonicalURL(packageFileName, manifest);
		final var dependencies = readDependencies(packageFileName, manifest);
		final var fhirPackage = FhirPackage.builder().withSourceFile(packageFile).withNpmPackage(npmPackage)
				.withName(name).withVersion(version).withCanonicalURL(canonicalURL).withDependencies(dependencies)
				.build();
		this.packages.add(fhirPackage);
		return this.logger.exit(fhirPackage);
	}

	/**
	 * Reads the name from the package manifest.
	 * @param packageFileName
	 * @param manifest
	 * @return the package name
	 * @throws PackageFileException
	 */
	private String readName(final String packageFileName, JsonObject manifest) throws PackageFileException {
		this.logger.entry(manifest);
		final var entries = manifest.getStrings("name");
		if (entries.size() != 1) {
			throw this.logger.throwing(new PackageFileException(
					String.format("Manifest of package file %s contains an invalid name", packageFileName)));
		}
		return this.logger.exit(entries.getFirst());
	}

	/**
	 * Reads the version from the package manifest.
	 * @param packageFileName
	 * @param manifest
	 * @return the package version
	 * @throws PackageFileException
	 */
	private String readVersion(final String packageFileName, JsonObject manifest) throws PackageFileException {
		this.logger.entry(manifest);
		final var entries = manifest.getStrings("version");
		if (entries.size() != 1) {
			throw new PackageFileException(
					String.format("Manifest of package file %s contains an invalid version", packageFileName));
		}
		return this.logger.exit(entries.getFirst());
	}

	/**
	 * Reads the canonical URL from the package manifest.
	 * @param packageFileName
	 * @param manifest
	 * @return the canonical URL, if set
	 * @throws PackageFileException
	 */
	private Optional<URL> readCanonicalURL(final String packageFileName, JsonObject manifest)
			throws PackageFileException {
		this.logger.entry(manifest);
		final var entries = manifest.getStrings("canonical");
		switch (entries.size()) {
		case 0:
			this.logger.warn("Manifest of package file {} does not contain a canonical URL", packageFileName);
			return this.logger.exit(Optional.empty());
		case 1:
			final var canonical = entries.getFirst();
			try {
				final var canonicalURL = new URI(canonical).toURL();
				return this.logger.exit(Optional.of(canonicalURL));
			} catch (final MalformedURLException | URISyntaxException e) {
				throw new PackageFileException(
						String.format("Manifest of package file %s contains an invalid canonical URL %s",
								packageFileName, canonical));
			}
		default:
			throw new PackageFileException(
					String.format("Manifest of package file %s contains an invalid canonical URL", packageFileName));
		}
	}

	/**
	 * Reads the dependencies from the package manifest.
	 * @param packageFileName
	 * @param manifest
	 * @return the dependencies (list may be empty in special cases)
	 * @throws PackageFileException
	 */
	private Map<String, String> readDependencies(String packageFileName, JsonObject manifest)
			throws PackageFileException {
		this.logger.entry(manifest);
		final var result = new HashMap<String, String>();

		// dependencies entry must exist and be an object
		// see https://hl7.org/fhir/packages.html#2.1.10.2: "A dependency on a core
		// package is required"
		// HOWEVER: The core packages themselves do not declare any dependencies, so
		// make this a warning only.
		final var deps = manifest.get("dependencies");
		if ((deps == null) || !deps.isJsonObject()) {
			// TODO check whether this is a core package - no message if it is, exception
			// otherwise
			// TODO add a unit test to cover this case
			this.logger.warn("Manifest file of package file {} does not contain any dependencies.", packageFileName);
		} else {
			for (final var property : deps.asJsonObject().getProperties()) {
				final var dependencyName = property.getName();
				final var dependencyVersion = property.getValue();
				if (!dependencyVersion.isJsonString()) {
					this.logger.error("Version of dependency {} in package {} is not a string", dependencyName,
							packageFileName);
					throw new PackageFileException(String.format(
							"Manifest file of package file %s contains an invalid dependency.", packageFileName));
				}
				result.put(dependencyName, dependencyVersion.asJsonString().getValue());
			}
		}
		return this.logger.exit(result);
	}

	/**
	 * Reads the package contents and adds the resources to the index
	 * @param fhirPackage
	 * @param packageFolder
	 */
	private void readPackageContents(IFhirPackage fhirPackage, final NpmPackageFolder packageFolder) {
		for (final String nextFile : packageFolder.listFiles()) {
			if (nextFile.toLowerCase(Locale.US).endsWith(".json")) {
				final String input = new String(packageFolder.getContent().get(nextFile), StandardCharsets.UTF_8);
				final IParser parser = this.contextProvider.get().newJsonParser();
				parser.setParserErrorHandler(new LenientErrorHandler(false));
				final IBaseResource resource = parser.parseResource(input);

				final var resourceType = readResourceType(resource, nextFile);
				if (resourceType.isPresent()) {
					final var resourceURI = readResourceURI(resource, nextFile);
					if (resourceURI.uri.isEmpty()) {
						this.logger.warn("Unable to determine URI of resource contained in {}, file is ignored",
								nextFile);
					} else {
						final var info = new ResourceInformation(resourceType.get(), resourceURI.uri.get(),
								resourceURI.version, fhirPackage, resource);
						this.resourcesByPackage.put(fhirPackage, info);
						this.resourcesByURI.put(info.uri, info);
						this.resourcesByType.put(resourceType.get(), info);
					}
				}
			}
		}
	}

	/**
	 * Reads the FHIR type of a resource.
	 * @param resource
	 * @param fileName
	 * @return
	 */
	private Optional<FhirResourceType> readResourceType(IBaseResource resource, String fileName) {
		this.logger.entry(resource, fileName);
		FhirResourceType resourceType = null;
		final var typeString = resource.fhirType();
		if (Strings.isNullOrEmpty(typeString)) {
			this.logger.warn("Unable to determine type of resource contained in {}, file is ignored", fileName);
		} else {
			try {
				resourceType = FhirResourceType.fromString(resource.fhirType());
			} catch (final IllegalArgumentException e) {
				this.logger.warn("Unable to determine type of resource contained in {}, file is ignored", fileName,
						e);
			}
		}
		return this.logger.exit(Optional.ofNullable(resourceType));
	}

	/**
	 * Reads the URI and version information of a resource.
	 * @param resource
	 * @param fileName
	 * @return
	 */
	private ResourceURIContents readResourceURI(IBaseResource resource, String fileName) {
		this.logger.entry(resource, fileName);
		Optional<URI> resultURI = Optional.empty();
		Optional<String> resultVersion = Optional.empty();
		var uriString = readResourceURL(resource, fileName);
		if (uriString == null) {
			// TODO this happens with NamingSystems - find a workaround for this issue
			this.logger.warn("No URI reported for resource {}", fileName);
		} else {
			// split version suffix if present
			final var pipeIndex = uriString.indexOf("|");
			if (pipeIndex >= 0) {
				resultVersion = Optional.of(uriString.substring(pipeIndex + 1));
				uriString = uriString.substring(0, pipeIndex - 1);
			}

			// parse the remaining URI
			if (!uriString.isEmpty()) {
				try {
					final var uri = new URI(uriString);
					resultURI = Optional.of(uri);
				} catch (final URISyntaxException e) {
					this.logger.error("Malformed resource URI: {}", uriString, e);
				}

			}
		}
		return this.logger.exit(new ResourceURIContents(resultURI, resultVersion));
	}

	/**
	 * Read the URL string of a resource (which might contain a |x.y.z version suffix!).
	 * @param resource
	 * @param fileName
	 * @return
	 */
	private String readResourceURL(IBaseResource resource, String fileName) {
		var uriString = "";
		final FhirVersionEnum fhirVersion = resource.getStructureFhirVersionEnum();
		if (fhirVersion == null) {
			// TODO this use case currently only occurs during unit tests - adapt tests and
			// remove this
			this.logger.warn("No FHIR version reported for resource {}", fileName);
		} else {
			switch (fhirVersion) {
			case R4:
				if (resource instanceof final org.hl7.fhir.r4.model.MetadataResource metadataResource) {
					uriString = metadataResource.getUrl();
				}
				break;
			case R4B:
				if (resource instanceof final org.hl7.fhir.r4b.model.MetadataResource metadataResource) {
					uriString = metadataResource.getUrl();
				}
				break;
			case R5:
				if (resource instanceof final org.hl7.fhir.r5.model.MetadataResource metadataResource) {
					uriString = metadataResource.getUrl();
				}
				break;
			default:
				this.logger.warn("Unsupported FHIR version {}", fhirVersion);
			}
		}
		return uriString;
	}

	@Override
	public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) {
		this.logger.entry(fhirPackage);
		if (!this.resourcesByPackage.containsKey(fhirPackage)) {
			throw this.logger.throwing(new IllegalArgumentException(String.format("Package %s has not been registered",
					fhirPackage.getName())));
		}
		final var result = this.resourcesByPackage.get(fhirPackage).stream().map(info -> info.resource).toList();
		return this.logger.exit(ImmutableList.copyOf(result));
	}

	@Override
	public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) {
		this.logger.entry(resourceType, fhirPackage);
		if (!this.resourcesByPackage.containsKey(fhirPackage)) {
			throw this.logger.throwing(new IllegalArgumentException(String.format("Package %s has not been registered",
					fhirPackage.getName())));
		}
		final var result = this.resourcesByPackage.get(fhirPackage).stream()
				.filter(info -> info.resourceType.equals(resourceType)).map(info -> info.resource).toList();
		return this.logger.exit(ImmutableList.copyOf(result));
	}

	@Override
	public ImmutableList<IBaseResource> getResources(URI resourceURI) {
		this.logger.entry(resourceURI);
		final var result = this.resourcesByURI.get(resourceURI).stream().map(info -> info.resource).toList();
		return this.logger.exit(ImmutableList.copyOf(result));
	}

	@Override
	public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) {
		this.logger.entry(resourceType, resourceURI);
		final var result = this.resourcesByURI.get(resourceURI).stream()
				.filter(info -> info.resourceType.equals(resourceType)).map(info -> info.resource).toList();
		return this.logger.exit(ImmutableList.copyOf(result));
	}

	@Override
	public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
		this.logger.entry(resourceURI);
		final var result = this.resourcesByURI.get(resourceURI).stream().map(info -> info.resource).toList();
		switch (result.size()) {
		case 0:
			return this.logger.exit(Optional.empty());
		case 1:
			return this.logger.exit(Optional.of(result.getFirst()));
		default:
			throw new AmbiguousResourceURIException(resourceURI);
		}
	}

	@Override
	public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI)
			throws AmbiguousResourceURIException {
		this.logger.entry(resourceURI);
		final var result = this.resourcesByURI.get(resourceURI).stream()
				.filter(info -> info.resourceType.equals(resourceType)).map(info -> info.resource).toList();
		switch (result.size()) {
		case 0:
			return this.logger.exit(Optional.empty());
		case 1:
			return this.logger.exit(Optional.of(result.getFirst()));
		default:
			throw new AmbiguousResourceURIException(resourceURI);
		}
	}

}