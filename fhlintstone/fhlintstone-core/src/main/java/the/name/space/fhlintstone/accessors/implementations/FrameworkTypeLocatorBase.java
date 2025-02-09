package the.name.space.fhlintstone.accessors.implementations;

import java.net.URI;
import java.util.Optional;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import ca.uhn.fhir.context.FhirContext;
import the.name.space.fhlintstone.process.IContextProvider;

/**
 * Base class for all {@link IFrameworkTypeLocator} implementations.
 */
public abstract class FrameworkTypeLocatorBase implements IFrameworkTypeLocator {

	private final XLogger logger = XLoggerFactory.getXLogger(FrameworkTypeLocatorBase.class);

	/**
	 * The common prefix for HL7 StructureDefinition URLs
	 */
	public static final String HL7_STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

	/**
	 * The common prefix for HL7 ValueSet URLs
	 */
	public static final String HL7_VALUE_SET_PREFIX = "http://hl7.org/fhir/ValueSet/";

	private final IContextProvider contextProvider;

	/**
	 * Default constructor
	 *
	 * @param contextProvider the {@link IContextProvider} to use
	 */
	FrameworkTypeLocatorBase(IContextProvider contextProvider) {
		super();
		this.contextProvider = contextProvider;
	}

	@Override
	public Optional<TypeName> determineFrameworkType(URI resourceURI) {
		this.logger.entry(resourceURI);
		final var uriString = resourceURI.toString();
		Optional<TypeName> result = getWiredImplementation(uriString);
		if (result.isEmpty()) {
			if (uriString.startsWith(HL7_STRUCTURE_DEFINITION_PREFIX)) {
				final var name = uriString.substring(HL7_STRUCTURE_DEFINITION_PREFIX.length());

				final var elementDefinition = this.contextProvider.getElementDefinition(name);
				if (elementDefinition.isPresent()) {
					result = Optional.of(ClassName.get(elementDefinition.get().getImplementingClass()));
				}

				if (result.isEmpty()) {
					final var resourceDefinition = this.contextProvider.getResourceDefinition(name);
					if (resourceDefinition.isPresent()) {
						result = Optional.of(ClassName.get(resourceDefinition.get().getImplementingClass()));
					}
				}
			}
		}
		return this.logger.exit(result);
	}

	/**
	 * Attempts to determine the class using a manual wiring. This is necessary
	 * because the HAPI {@link FhirContext} will not return abstract or base types
	 * like BackbonElement, Element or Resource.
	 *
	 * @param resourceURI the URI of the resource to lookup
	 * @return the framework type, if mapped
	 */
	protected abstract Optional<TypeName> getWiredImplementation(String resourceURI);

}
