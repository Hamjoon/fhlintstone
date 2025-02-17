package the.name.space.fhlintstone.accessors.valueset;

import java.util.ArrayList;

import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;

/**
 * Implementation of {@link IValueSetComposeComponentAccessor} for FHIR version
 * R4B. i.e. wrapping {@link ValueSet}.
 */
public class ValueSetComposeComponentAccessorR4B implements IValueSetComposeComponentAccessor {

	final XLogger logger = XLoggerFactory.getXLogger(ValueSetComposeComponentAccessorR4B.class);

	private ValueSetComposeComponent composeComponent = null;

	/**
	 * Creates a new wrapper.
	 *
	 * @param composeComponent the {@link ValueSetComposeComponent} to wrap
	 */
	public ValueSetComposeComponentAccessorR4B(ValueSetComposeComponent composeComponent) {
		super();
		this.composeComponent = composeComponent;
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<ImmutableList<IConceptSetComponentAccessor>> includeSupplier = Suppliers.memoize(() -> {
		this.logger.entry();
		final var result = new ArrayList<IConceptSetComponentAccessor>();
		for (final var include : this.composeComponent.getInclude()) {
			result.add(new ConceptSetComponentAccessorR4B(include));
		}
		return this.logger.exit(ImmutableList.copyOf(result));
	});

	/**
	 * @return the wrapped contents of the include section
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#getInclude()
	 */
	@Override
	public ImmutableList<IConceptSetComponentAccessor> getInclude() {
		return this.includeSupplier.get();
	}

	/**
	 * @return whether an include section is present
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#hasInclude()
	 */
	@Override
	public boolean hasInclude() {
		return this.composeComponent.hasInclude();
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<ImmutableList<IConceptSetComponentAccessor>> excludeSupplier = Suppliers.memoize(() -> {
		this.logger.entry();
		final var result = new ArrayList<IConceptSetComponentAccessor>();
		for (final var exclude : this.composeComponent.getExclude()) {
			result.add(new ConceptSetComponentAccessorR4B(exclude));
		}
		return this.logger.exit(ImmutableList.copyOf(result));
	});

	/**
	 * @return the wrapped contents of the exclude section
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#getExclude()
	 */
	@Override
	public ImmutableList<IConceptSetComponentAccessor> getExclude() {
		return this.excludeSupplier.get();
	}

	/**
	 * @return whether an exclude section is present
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#hasExclude()
	 */
	@Override
	public boolean hasExclude() {
		return this.composeComponent.hasExclude();
	}

	@Override
	public String toString() {
		return this.composeComponent.toString();
	}
}
