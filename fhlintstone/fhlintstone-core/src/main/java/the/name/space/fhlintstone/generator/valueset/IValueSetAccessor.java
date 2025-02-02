package the.name.space.fhlintstone.generator.valueset;

import java.util.Optional;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;

/**
 * This interface and the corresponding implementations are used to make the {@link ValueSetGenerator}
 * release-independent, i.e. shield it from the various HAPI FHIR release package differences.
 */
public interface IValueSetAccessor {

	/**
	 * Returns the name of the ValueSet.
	 * @return the name of the ValueSet
	 */
	String getValueSetName();

	/**
	 * Returns the URL of the ValueSet.
	 * @return the URL of the ValueSet
	 */
	String getValueSetUrl();

	/**
	 * Returns the description of the valueSet, if present.
	 * @return the description of the valueSet, if present
	 */
	Optional<String> getValueSetDescription();

	/**
	 * Returns the values contained in the value set.
	 * @return the values contained in the value set
	 */
	ImmutableList<ValueSetEnumConstant> getEnumConstants();

	/**
	 * Returns the class name used to represent a FHIR Coding.
	 * @return the class name used to represent a FHIR Coding
	 */
	ClassName getCodingType();

}
