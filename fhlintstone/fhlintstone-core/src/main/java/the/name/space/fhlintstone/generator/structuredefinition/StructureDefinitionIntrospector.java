package the.name.space.fhlintstone.generator.structuredefinition;

import java.util.concurrent.ExecutionException;

import javax.inject.Named;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;

/**
 * Default implementation of {@link IStructureDefinitionIntrospector}.
 */
@Named
public class StructureDefinitionIntrospector implements IStructureDefinitionIntrospector {

	final XLogger logger = XLoggerFactory.getXLogger(StructureDefinitionIntrospector.class);

	private final LoadingCache<IStructureDefinitionAccessor, ExtensionType> extensionTypeCache = CacheBuilder
		.newBuilder()
		.build(new CacheLoader<IStructureDefinitionAccessor, ExtensionType>() {
			@Override
			public ExtensionType load(IStructureDefinitionAccessor accessor) throws Exception {
				return getExtensionTypeForCache(accessor);
			}
		});

	@Override
	public ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException {
		try {
			return this.extensionTypeCache.get(accessor);
		} catch (final ExecutionException e) {
			throw new GeneratorException(String
				.format("Unable to determine extension type of StructureDefinition %s",
						accessor.getName().orElseThrow()),
					e);
		}
	}

	private ExtensionType getExtensionTypeForCache(IStructureDefinitionAccessor accessor) {
		this.logger.entry(accessor);
		final var url = accessor
			.getUrl()
			.orElseThrow(() -> this.logger
				.throwing(new IllegalArgumentException("Unable to determine URL of StructureDefinition")));
		final var type = accessor
			.getType()
			.orElseThrow(() -> this.logger
				.throwing(new IllegalArgumentException("Unable to determine type of StructureDefinition")));
		if (type.equals("Extension")) {

			final var snapshot = accessor.getSnapshot();
			final var differential = accessor.getDifferential();
			if (snapshot.isPresent()) {
				return this.logger.exit(getExtensionTypeFromSnapshot(accessor));

			} else if (differential.isPresent()) {
				return this.logger.exit(getExtensionTypeFromDifferential(accessor));

			} else {
				throw new IllegalArgumentException(
						String.format("StructureDefinition %s does not have snapshot or differential view", url));
			}
		} else {
			return this.logger.exit(ExtensionType.NONE);
		}
	}

	private ExtensionType getExtensionTypeFromSnapshot(IStructureDefinitionAccessor accessor) {
		this.logger.entry(accessor);
		final var url = accessor.getUrl().orElseThrow();
		final var elements = accessor.getSnapshot().orElseThrow().getElement();
		if (elements.isEmpty()) {
			throw this.logger
				.throwing(new IllegalStateException(String.format("StructureDefinition %s has empty snapshot", url)));
		} else {
			// https://hl7.org/fhir/elementdefinition.html#min-max:
			// "In StructureDefinition.snapshot: min and max are always required" -
			// hence the liberal use of .orElseThrow
			final var extensionsElement = elements
				.stream()
				.filter(e -> e.getId().orElseThrow().equals("Extension.extension"))
				.findFirst()
				.orElseThrow(() -> this.logger
					.throwing(new IllegalArgumentException(
							String.format("Extension.extension is missing in StructureDefinition %s", url))));
			final var valueElement = elements
				.stream()
				.filter(e -> e.getId().orElseThrow().equals("Extension.value[x]"))
				.findFirst()
				.orElseThrow(() -> this.logger
					.throwing(new IllegalArgumentException(
							String.format("Extension.value[x] is missing in StructureDefinition %s", url))));
			final var maxExtensions = extensionsElement.getMax().orElseThrow();
			final var maxValues = valueElement.getMax().orElseThrow();
			return mapMaxValuesToExtensionType(url, maxExtensions, maxValues);
		}
	}

	private ExtensionType getExtensionTypeFromDifferential(IStructureDefinitionAccessor accessor) {
		this.logger.entry(accessor);
		final var url = accessor.getUrl().orElseThrow();
		final var elements = accessor.getDifferential().orElseThrow().getElement();
		if (elements.isEmpty()) {
			throw this.logger
				.throwing(
						new IllegalStateException(String.format("StructureDefinition %s has empty differential", url)));
		} else {
			// https://hl7.org/fhir/elementdefinition.html#min-max:
			// "If there is no StructureDefinition.baseDefinition: min and max are always
			// required. Otherwise, in StructureDefinition.differential: min and max are
			// always optional; if they are not present, they default to the min and max
			// from the base definition."

			// TODO implement the min/max access logic documented above
			// for now, the values from Extension and Element are hard-coded here

			final var extensionsElement = elements
				.stream()
				.filter(e -> e.getId().orElseThrow().equals("Extension.extension"))
				.findFirst()
				.orElseThrow(() -> this.logger
					.throwing(new IllegalArgumentException(
							String.format("Extension.extension is missing in StructureDefinition %s", url))));
			final var valueElement = elements
				.stream()
				.filter(e -> e.getId().orElseThrow().equals("Extension.value[x]"))
				.findFirst()
				.orElseThrow(() -> this.logger
					.throwing(new IllegalArgumentException(
							String.format("Extension.value[x] is missing in StructureDefinition %s", url))));

			final var maxExtensions = extensionsElement.getMax().orElse("*");
			final var maxValues = valueElement.getMax().orElse("1");

			return mapMaxValuesToExtensionType(url, maxExtensions, maxValues);
		}
	}

	private ExtensionType mapMaxValuesToExtensionType(String url, final String maxExtensions, final String maxValues) {
		// simple extensions have the value[x] element unrestricted and the extension
		// element restricted to ..0
		if (!maxValues.equals("0") && maxExtensions.equals("0")) {
			return this.logger.exit(ExtensionType.SIMPLE);
		}

		// complex extensions have the value[x] element restricted to ..0 and an
		// unrestricted extension element
		if (maxValues.equals("0") && !maxExtensions.equals("0")) {
			return this.logger.exit(ExtensionType.COMPLEX);
		}

		// any other constellation should not occur
		throw this.logger
			.throwing(new IllegalStateException(
					String.format("Unable to determine whether extension %s is simple or complex", url)));
	}

}
