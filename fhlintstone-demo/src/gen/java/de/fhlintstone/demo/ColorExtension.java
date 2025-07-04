package de.fhlintstone.demo;

import ca.uhn.fhir.model.api.annotation.Binding;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.Description;
import ca.uhn.fhir.util.ElementUtil;
import jakarta.annotation.Generated;
import java.util.List;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Type;

/**
 * Representation of the HL7 FHIR StructureDefinition ColorExtension.
 * (http://fhlintstone.de/StructureDefinition/ColorExtension)
 * Color values assigned to a Patient
 */
@Generated(
		value = "fhlintstone",
		date = "2025-07-02T14:10:56.690663Z"
)
@DatatypeDef(
		name = "ColorExtension"
)
public class ColorExtension extends Extension {
	/**
	 * Basic color choice
	 *
	 * The formal definition of the basic color choice.
	 */
	@Child(
			name = "basicColor"
	)
	@ca.uhn.fhir.model.api.annotation.Extension(
			url = "basicColor"
	)
	@Description(
			value = "The formal definition of the basic color choice.",
			shortDefinition = "Basic color choice"
	)
	@Binding(
			valueSet = "http://fhlintstone.de/demo/ValueSet/BasicColors"
	)
	private Coding basicColor;

	/**
	 * Full color choice
	 *
	 * The formal definition of the full color choice.
	 */
	@Child(
			name = "fullColor"
	)
	@ca.uhn.fhir.model.api.annotation.Extension(
			url = "fullColor"
	)
	@Description(
			value = "The formal definition of the full color choice.",
			shortDefinition = "Full color choice"
	)
	@Binding(
			valueSet = "http://fhlintstone.de/demo/ValueSet/NamedColors"
	)
	private Coding fullColor;

	/**
	 * Reason for missing color
	 *
	 * Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing.
	 */
	@Child(
			name = "colorAbsent",
			type = { BooleanType.class, Coding.class }
	)
	@ca.uhn.fhir.model.api.annotation.Extension(
			url = "colorAbsent"
	)
	@Description(
			value = "Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing.",
			shortDefinition = "Reason for missing color"
	)
	@Binding(
			valueSet = "http://fhlintstone.de/demo/ValueSet/ColorAbsentReason"
	)
	private Type colorAbsent;

	/**
	 * Validity period
	 *
	 * The formal definition of the color choice validity period.
	 */
	@Child(
			name = "validity",
			min = 1
	)
	@ca.uhn.fhir.model.api.annotation.Extension(
			url = "validity"
	)
	@Description(
			value = "The formal definition of the color choice validity period.",
			shortDefinition = "Validity period"
	)
	private Period validity;

	/**
	 * Retrieves the value of the element Extension.extension:basicColor.
	 * This method will automatically create an entry or raise an error according to the
	 * settings provided by Configuration.
	 * @return the value of the element Extension.extension:basicColor
	 * @throws FHIRException if the element Extension.extension:basicColor is not yet initialized and auto-creation is disabled.
	 */
	public Coding getBasicColor() throws FHIRException {
		if (this.basicColor == null) {
			if (Configuration.errorOnAutoCreate()) {
				throw new FHIRException("Unable to auto-create element Extension.extension:basicColor");
			} else if (Configuration.doAutoCreate()) {
				this.basicColor = new Coding();
			}
		}
		return this.basicColor;
	}

	/**
	 * Determines whether the element Extension.extension:basicColor is present and contains a value.
	 * @return <code>true</code> if the element Extension.extension:basicColor is present and contains a value
	 */
	public boolean hasBasicColor() {
		return this.basicColor != null && !this.basicColor.isEmpty();
	}

	/**
	 * Changes the value of the element Extension.extension:basicColor.
	 * @param value the new value of the element Extension.extension:basicColor
	 * @return the parent ColorExtension object to allow for method chaining
	 */
	public ColorExtension setBasicColor(Coding value) {
		this.basicColor = value;
		return this;
	}

	/**
	 * Retrieves the value of the element Extension.extension:fullColor.
	 * This method will automatically create an entry or raise an error according to the
	 * settings provided by Configuration.
	 * @return the value of the element Extension.extension:fullColor
	 * @throws FHIRException if the element Extension.extension:fullColor is not yet initialized and auto-creation is disabled.
	 */
	public Coding getFullColor() throws FHIRException {
		if (this.fullColor == null) {
			if (Configuration.errorOnAutoCreate()) {
				throw new FHIRException("Unable to auto-create element Extension.extension:fullColor");
			} else if (Configuration.doAutoCreate()) {
				this.fullColor = new Coding();
			}
		}
		return this.fullColor;
	}

	/**
	 * Determines whether the element Extension.extension:fullColor is present and contains a value.
	 * @return <code>true</code> if the element Extension.extension:fullColor is present and contains a value
	 */
	public boolean hasFullColor() {
		return this.fullColor != null && !this.fullColor.isEmpty();
	}

	/**
	 * Changes the value of the element Extension.extension:fullColor.
	 * @param value the new value of the element Extension.extension:fullColor
	 * @return the parent ColorExtension object to allow for method chaining
	 */
	public ColorExtension setFullColor(Coding value) {
		this.fullColor = value;
		return this;
	}

	/**
	 * @return the value of the field Extension.extension:colorAbsent
	 */
	public Type getColorAbsent() {
		return this.colorAbsent;
	}

	/**
	 * Retrieves the value of the element Extension.extension:colorAbsent as type BooleanType.
	 * This method will create a instance of BooleanType if necessary.
	 * @return the value of the field Extension.extension:colorAbsent as a BooleanType
	 * @throws FHIRException if the element Extension.extension:colorAbsent already contains an instance of a different type
	 */
	public BooleanType getColorAbsentBooleanType() throws FHIRException {
		if (this.colorAbsent == null) {
			this.colorAbsent = new BooleanType();
		}
		if (!(this.colorAbsent instanceof BooleanType)) {
			throw new FHIRException(String.format("Type mismatch: The type BooleanType was expected, but %s was encountered", this.colorAbsent.getClass().getName()));
		}
		return (BooleanType) this.colorAbsent;
	}

	/**
	 * Retrieves the value of the element Extension.extension:colorAbsent as type Coding.
	 * This method will create a instance of Coding if necessary.
	 * @return the value of the field Extension.extension:colorAbsent as a Coding
	 * @throws FHIRException if the element Extension.extension:colorAbsent already contains an instance of a different type
	 */
	public Coding getColorAbsentCoding() throws FHIRException {
		if (this.colorAbsent == null) {
			this.colorAbsent = new Coding();
		}
		if (!(this.colorAbsent instanceof Coding)) {
			throw new FHIRException(String.format("Type mismatch: The type Coding was expected, but %s was encountered", this.colorAbsent.getClass().getName()));
		}
		return (Coding) this.colorAbsent;
	}

	/**
	 * Determines whether the element Extension.extension:colorAbsent is present and contains a value.
	 * @return <code>true</code> if the element Extension.extension:colorAbsent is present and contains a value
	 */
	public boolean hasColorAbsent() {
		return this.colorAbsent != null && !this.colorAbsent.isEmpty();
	}

	/**
	 * Determines whether the element Extension.extension:colorAbsent is present and of type BooleanType.
	 * Note that this method will return <code>true</code> even if the actual
	 * value is empty; this is in accordance with the behaviour of the HAPI
	 * implementations.
	 * @return <code>true</code> if the element Extension.extension:colorAbsent is present and of type BooleanType
	 */
	public boolean hasColorAbsentBooleanType() {
		return this.colorAbsent instanceof BooleanType;
	}

	/**
	 * Determines whether the element Extension.extension:colorAbsent is present and of type Coding.
	 * Note that this method will return <code>true</code> even if the actual
	 * value is empty; this is in accordance with the behaviour of the HAPI
	 * implementations.
	 * @return <code>true</code> if the element Extension.extension:colorAbsent is present and of type Coding
	 */
	public boolean hasColorAbsentCoding() {
		return this.colorAbsent instanceof Coding;
	}

	/**
	 * Changes the value of the element Extension.extension:colorAbsent. This method accepts a generic parameter,
	 * but performs a check to only allow compatible types.
	 * @param value the new value of the element Extension.extension:colorAbsent
	 * @return the parent ColorExtension object to allow for method chaining
	 * @throws FHIRException if the value is of an unsupported type
	 */
	public ColorExtension setColorAbsent(Type value) throws FHIRException {
		if (value instanceof BooleanType) {
			this.colorAbsent = value;
			return this;
		}
		if (value instanceof Coding) {
			this.colorAbsent = value;
			return this;
		}
		throw new FHIRException(String.format("Unsupported type %s for element Extension.extension:colorAbsent", value.getClass().getName()));
	}

	/**
	 * Changes the value of the element Extension.extension:colorAbsent.
	 * @param value the new value of the element Extension.extension:colorAbsent of type BooleanType
	 * @return the parent ColorExtension object to allow for method chaining
	 */
	public ColorExtension setColorAbsent(BooleanType value) {
		this.colorAbsent = value;
		return this;
	}

	/**
	 * Changes the value of the element Extension.extension:colorAbsent.
	 * @param value the new value of the element Extension.extension:colorAbsent of type Coding
	 * @return the parent ColorExtension object to allow for method chaining
	 */
	public ColorExtension setColorAbsent(Coding value) {
		this.colorAbsent = value;
		return this;
	}

	/**
	 * Retrieves the value of the element Extension.extension:validity.
	 * This method will automatically create an entry or raise an error according to the
	 * settings provided by Configuration.
	 * @return the value of the element Extension.extension:validity
	 * @throws FHIRException if the element Extension.extension:validity is not yet initialized and auto-creation is disabled.
	 */
	public Period getValidity() throws FHIRException {
		if (this.validity == null) {
			if (Configuration.errorOnAutoCreate()) {
				throw new FHIRException("Unable to auto-create element Extension.extension:validity");
			} else if (Configuration.doAutoCreate()) {
				this.validity = new Period();
			}
		}
		return this.validity;
	}

	/**
	 * Determines whether the element Extension.extension:validity is present and contains a value.
	 * @return <code>true</code> if the element Extension.extension:validity is present and contains a value
	 */
	public boolean hasValidity() {
		return this.validity != null && !this.validity.isEmpty();
	}

	/**
	 * Changes the value of the element Extension.extension:validity.
	 * @param value the new value of the element Extension.extension:validity
	 * @return the parent ColorExtension object to allow for method chaining
	 */
	public ColorExtension setValidity(Period value) {
		this.validity = value;
		return this;
	}

	/**
	 * @see Base#addChild(String)
	 */
	public Base addChild(String name) throws FHIRException {
		if (name.equals("basicColor")) {
			throw new FHIRException("Cannot call addChild on singleton property Extension.extension:basicColor");
		}
		if (name.equals("fullColor")) {
			throw new FHIRException("Cannot call addChild on singleton property Extension.extension:fullColor");
		}
		if (name.equals("colorAbsentBoolean")) {
			throw new FHIRException("Cannot call addChild on singleton property Extension.extension:colorAbsent");
		}
		if (name.equals("colorAbsentCoding")) {
			throw new FHIRException("Cannot call addChild on singleton property Extension.extension:colorAbsent");
		}
		if (name.equals("validity")) {
			throw new FHIRException("Cannot call addChild on singleton property Extension.extension:validity");
		}
		return super.addChild(name);
	}

	/**
	 * @see Extension#copy()
	 */
	public ColorExtension copy() {
		var dst = new ColorExtension();
		copyValues(dst);
		return dst;
	}

	/**
	 * @see Extension#copyValues(Extension)
	 */
	public void copyValues(ColorExtension dst) {
		super.copyValues(dst);
		dst.basicColor = basicColor == null ? null : basicColor.copy();
		dst.fullColor = fullColor == null ? null : fullColor.copy();
		dst.colorAbsent = colorAbsent == null ? null : colorAbsent.copy();
		dst.validity = validity == null ? null : validity.copy();
	}

	@Override
	public boolean equalsDeep(Base other) {
		if (!super.equalsDeep(other)) {
			return false;
		}
		if (!(other instanceof ColorExtension castOther)) {
			return false;
		}
		if (!compareDeep(this.basicColor, castOther.basicColor, true)) {
			return false;
		}
		if (!compareDeep(this.fullColor, castOther.fullColor, true)) {
			return false;
		}
		if (!compareDeep(this.colorAbsent, castOther.colorAbsent, true)) {
			return false;
		}
		if (!compareDeep(this.validity, castOther.validity, true)) {
			return false;
		}
		return true;
	}

	@Override
	public boolean equalsShallow(Base other) {
		if (!super.equalsShallow(other)) {
			return false;
		}
		if (!(other instanceof ColorExtension castOther)) {
			return false;
		}
		return true;
	}

	@Override
	public boolean isEmpty() {
		return super.isEmpty() && ElementUtil.isEmpty(basicColor, fullColor, colorAbsent, validity);
	}

	@Override
	public Property getNamedProperty(int hash, String name, boolean checkValid) {
		switch(hash) {
			case -1149970475:
				// basicColor
				return new Property("basicColor", "Coding", "The formal definition of the basic color choice.", 0, 1, this.basicColor);
			case -1702994412:
				// fullColor
				return new Property("fullColor", "Coding", "The formal definition of the full color choice.", 0, 1, this.fullColor);
			case 450275452:
				// colorAbsent
				return new Property("colorAbsent", "boolean|Coding", "Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing.", 0, 1, this.colorAbsent);
			case 973216388:
				// colorAbsent[x]
				return new Property("colorAbsent[x]", "boolean|Coding", "Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing.", 0, 1, this.colorAbsent);
			case -1509812212:
				// colorAbsentBoolean
				return new Property("colorAbsentBoolean", "boolean|Coding", "Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing.", 0, 1, this.colorAbsent);
			case 1365068550:
				// colorAbsentCoding
				return new Property("colorAbsentCoding", "boolean|Coding", "Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing.", 0, 1, this.colorAbsent);
			case -1421265102:
				// validity
				return new Property("validity", "Period", "The formal definition of the color choice validity period.", 1, 1, this.validity);
			default:
				return super.getNamedProperty(hash, name, checkValid);
		}
	}

	@Override
	public Base[] getProperty(int hash, String name, boolean checkValid) throws FHIRException {
		switch(hash) {
			case -1149970475:
				// basicColor
				return this.basicColor == null ? new Base[0] : new Base[] { this.basicColor } ;
			case -1702994412:
				// fullColor
				return this.fullColor == null ? new Base[0] : new Base[] { this.fullColor } ;
			case 450275452:
				// colorAbsent
				return this.colorAbsent == null ? new Base[0] : new Base[] { this.colorAbsent } ;
			case -1421265102:
				// validity
				return this.validity == null ? new Base[0] : new Base[] { this.validity } ;
			default:
				return super.getProperty(hash, name, checkValid);
		}
	}

	@Override
	public String[] getTypesForProperty(int hash, String name) throws FHIRException {
		switch(hash) {
			case -1149970475:
				// basicColor
				return new String[] { "Coding" };
			case -1702994412:
				// fullColor
				return new String[] { "Coding" };
			case 450275452:
				// colorAbsent
				return new String[] { "boolean", "Coding" };
			case -1421265102:
				// validity
				return new String[] { "Period" };
			default:
				return super.getTypesForProperty(hash, name);
		}
	}

	@Override
	protected void listChildren(List<Property> children) {
		super.listChildren(children);
		children.add(new Property("basicColor", "Coding", "The formal definition of the basic color choice.", 0, 1, this.basicColor));
		children.add(new Property("fullColor", "Coding", "The formal definition of the full color choice.", 0, 1, this.fullColor));
		children.add(new Property("colorAbsent[x]", "boolean|Coding", "Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing.", 0, 1, this.colorAbsent));
		children.add(new Property("validity", "Period", "The formal definition of the color choice validity period.", 1, 1, this.validity));
	}

	@Override
	public Base makeProperty(int hash, String name) throws FHIRException {
		switch(hash) {
			case -1149970475:
				// basicColor
				return getBasicColor();
			case -1702994412:
				// fullColor
				return getFullColor();
			case 450275452:
				// colorAbsent
				return getColorAbsent();
			case 973216388:
				// colorAbsent[x]
				return getColorAbsent();
			case -1421265102:
				// validity
				return getValidity();
			default:
				return super.makeProperty(hash, name);
		}
	}

	@Override
	public void removeChild(String name, Base value) throws FHIRException {
		switch(name) {
			case "basicColor":
				this.basicColor = null;
				break;
			case "fullColor":
				this.fullColor = null;
				break;
			case "colorAbsent":
				this.colorAbsent = null;
				break;
			case "colorAbsent[x]":
				this.colorAbsent = null;
				break;
			case "validity":
				this.validity = null;
				break;
			default:
				super.removeChild(name, value);
		}
	}

	/**
	 * @see Base#setProperty(int, String, Base)
	 */
	public Base setProperty(int hash, String name, Base value) throws FHIRException {
		switch(hash) {
			case -1149970475:
				// basicColor
				this.basicColor = (Coding)value;
				return value;
			case -1702994412:
				// fullColor
				this.fullColor = (Coding)value;
				return value;
			case 450275452:
				// colorAbsent
				this.colorAbsent = (Type)value;
				return value;
			case 973216388:
				// colorAbsent[x]
				this.colorAbsent = (Type)value;
				return value;
			case -1421265102:
				// validity
				this.validity = (Period)value;
				return value;
			default:
				return super.setProperty(name, value);
		}
	}

	/**
	 * @see Base#setProperty(int, String, Base)
	 */
	public Base setProperty(String name, Base value) throws FHIRException {
		switch(name) {
			case "basicColor":
				this.basicColor = (Coding)value;
				return value;
			case "fullColor":
				this.fullColor = (Coding)value;
				return value;
			case "colorAbsent":
				this.colorAbsent = (Type)value;
				return value;
			case "colorAbsent[x]":
				this.colorAbsent = (Type)value;
				return value;
			case "validity":
				this.validity = (Period)value;
				return value;
			default:
				return super.setProperty(name, value);
		}
	}

	@Override
	public List<Extension> getExtension() {
		final var extensions = super.getExtension();
		if (extensions.stream().noneMatch(e -> e.getUrl().equals("basicColor")) && (this.basicColor != null)) {
			extensions.add(new Extension("basicColor").setValue(this.basicColor));
		}
		if (extensions.stream().noneMatch(e -> e.getUrl().equals("fullColor")) && (this.fullColor != null)) {
			extensions.add(new Extension("fullColor").setValue(this.fullColor));
		}
		if (extensions.stream().noneMatch(e -> e.getUrl().equals("colorAbsent")) && (this.colorAbsent != null)) {
			extensions.add(new Extension("colorAbsent").setValue(this.colorAbsent));
		}
		if (extensions.stream().noneMatch(e -> e.getUrl().equals("validity")) && (this.validity != null)) {
			extensions.add(new Extension("validity").setValue(this.validity));
		}
		return extensions;
	}

	@Override
	public boolean hasExtension() {
		var hasExtension = super.hasExtension();
		hasExtension |= this.hasBasicColor();
		hasExtension |= this.hasFullColor();
		hasExtension |= this.hasColorAbsent();
		hasExtension |= this.hasValidity();
		return hasExtension;
	}

	@Override
	public String fhirType() {
		return "ColorExtension";
	}
}
