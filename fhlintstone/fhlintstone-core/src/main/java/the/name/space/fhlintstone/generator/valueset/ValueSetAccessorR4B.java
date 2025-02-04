package the.name.space.fhlintstone.generator.valueset;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;

/**
 * Implementation of {@link IValueSetAccessor} for FHIR version R4v.
 * i.e. wrapping {@link ValueSet}.
 */
public class ValueSetAccessorR4B implements IValueSetAccessor {

	final XLogger logger = XLoggerFactory.getXLogger(ValueSetAccessorR4B.class);

	private final IPackageRegistry packageRegistry;
	private ValueSet valueSet;

	/**
	 * Casting constructor.
	 * @param packageRegistry the {@link IPackageRegistry} to use
	 * @param resource the resource (assumed to be a {@link ValueSet}).
	 */
	public ValueSetAccessorR4B(IPackageRegistry packageRegistry, IBaseResource resource) {
		this.packageRegistry = packageRegistry;
		if (resource instanceof final ValueSet vs) {
			this.valueSet = vs;
		} else {
			throw new IllegalArgumentException(String.format("Expected type org.hl7.fhir.r4b.model.ValueSet, actual type %s",
					resource.getClass().getCanonicalName()));
		}
	}

	@Override
	public String getValueSetName() {
		return this.valueSet.getName();
	}

	@Override
	public String getValueSetUrl() {
		return this.valueSet.getUrl();
	}

	@Override
	public Optional<String> getValueSetDescription() {
		if (this.valueSet.hasDescription()) {
			return Optional.of(this.valueSet.getDescription());
		} else {
			return Optional.empty();
		}
	}

	/**
	 * Attempts to expand the value set contents.
	 * @return
	 * @throws GeneratorException
	 */
	private List<ValueSetEnumConstant> expandValueSet() throws GeneratorException {
		this.logger.entry();
		final var result = new ArrayList<ValueSetEnumConstant>();
		// TODO consider using expansions if present (the current use cases don't...)
		final var cld = this.valueSet.getCompose(); // CLD = content logical definition
		// see https://www.hl7.org/fhir/valueset.html#compositions on how to interpret the values

		if (cld.hasInclude()) {
			final var includes = cld.getInclude();
			for (final var include: includes) {
				if (include.hasValueSet()) {
					// TODO support includes with value sets
					throw this.logger.throwing(new GeneratorException(
							String.format("The ValueSet %s includes values from other value sets, which is currently not supported",
									this.valueSet.getUrl())));
				}
				if (include.hasFilter()) {
					// TODO support includes with filters
					throw this.logger.throwing(new GeneratorException(
							String.format("The ValueSet %s uses filters, which are currently not supported",
									this.valueSet.getUrl())));
				}
				if (include.hasSystem()) {
					final var codeSystem = loadCodeSystem(include);
					final var codeSystemConcepts = codeSystem.getConcept();
					if (include.hasConcept()) {
						// concept: Only the enumerated codes are selected
						for (final var concept: include.getConcept()) {
							result.add(ValueSetEnumConstant.builder()
									.withConstantName(convertCodeToConstantName(concept.getCode()))
									.withCode(concept.getCode())
									.withDisplay(Optional.ofNullable(concept.getDisplay()))
									.withSystem(codeSystem.getUrl())
									.build());
						}
					} else {
						// no concept or filter: All codes defined by the code system, independent of code status, are included
						for (final var concept: codeSystemConcepts) {
							result.add(ValueSetEnumConstant.builder()
									.withConstantName(convertCodeToConstantName(concept.getCode()))
									.withCode(concept.getCode())
									.withDisplay(Optional.ofNullable(concept.getDisplay()))
									.withSystem(codeSystem.getUrl())
									.build());
						}
					}
				}
			}
		}

		if (cld.hasExclude()) {
			// TODO support exclude statements for value sets
			this.logger.throwing(new GeneratorException(
					String.format("The ValueSet %s uses exclusions, which are currently not supported",
							this.valueSet.getUrl())));
		}
		return this.logger.exit(result);
	}

	/**
	 * Determines the constant name for the value.
	 * @param code
	 * @return
	 */
	private String convertCodeToConstantName(String code) {
		this.logger.entry(code);
		var constantName = code
				.replaceAll("[-\\.]", "_")
				.toUpperCase();
		final char c = constantName.charAt(0);
		if (c >= '0' && c <= '9') {
			constantName = "_" + constantName;
		}
		return this.logger.exit(constantName);
	}

	/**
	 * Obtains a code system from the package registry.
	 * @param include
	 * @return
	 * @throws GeneratorException
	 */
	private CodeSystem loadCodeSystem(final ConceptSetComponent include) throws GeneratorException {
		this.logger.entry(include);
		final var systemURL = include.getSystem();
		Optional<IBaseResource> system = Optional.empty();
		try {
			system = this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(systemURL));
			if (system.isEmpty()) {
				this.logger.throwing(new GeneratorException(
						String.format("The ValueSet %s references the CodeSystem %s which is not available",
								this.valueSet.getUrl(), systemURL)));
			}
		} catch (final AmbiguousResourceURIException e) {
			throw this.logger.throwing(new GeneratorException(
					String.format("The ValueSet %s references the CodeSystem %s which is ambiguous",
							this.valueSet.getUrl(), systemURL), e));
		} catch (final URISyntaxException e) {
			throw this.logger.throwing(new GeneratorException(
					String.format("The ValueSet %s uses the invalid CodeSystem reference %s",
							this.valueSet.getUrl(), systemURL)));
		}
		if (system.orElseThrow() instanceof final CodeSystem cs) {
			return this.logger.exit(cs);
		} else {
			throw this.logger.throwing(new GeneratorException(
					String.format("Expected org.hl7.fhir.r4.model.CodeSystem, received %s",
							system.getClass().getCanonicalName())));
		}
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<ImmutableList<ValueSetEnumConstant>> enumConstantsSupplier = Suppliers.memoize(() -> {
		this.logger.entry();
		try {
			final var result = expandValueSet();
			return this.logger.exit(ImmutableList.copyOf(result));
		} catch (final GeneratorException e) {
			throw new RuntimeException(e);
		}
	});

	@Override
	public ImmutableList<ValueSetEnumConstant> getEnumConstants() {
		return this.enumConstantsSupplier.get();
	}

	@Override
	public ClassName getCodingType() {
		return ClassName.get(Coding.class);
	}


}
