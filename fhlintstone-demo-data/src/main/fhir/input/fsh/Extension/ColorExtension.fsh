//
// Demonstration of a Complex Extension attached to a SpecializedPatient.
//
Extension: ColorExtension
Id: ext-color
Context: SpecializedPatient
Title: "Color Information"
Description: "Color values assigned to a Patient"
* ^url = "http://fhlintstone.org/StructureDefinition/ColorExtension"

// define four elements within the extension
* extension contains
    basicColor 0..1 and
    fullColor 0..1 and
    colorAbsent 0..1 and
    validity 1..1

* extension[basicColor]
  * ^definition = "The formal definition of the basic color choice."
  * ^short = "Basic color choice"
  * ^comment = "A comment on the basic color choice."
  * value[x] only Coding
  * valueCoding from BasicColorsVS (required)

* extension[fullColor]
  * ^definition = "The formal definition of the full color choice."
  * ^short = "Full color choice"
  * ^comment = "A comment on the full color choice."
  * value[x] only Coding
  * value[x] from NamedColorsVS (required)

* extension[colorAbsent]
  * ^definition = "Either a flag that the color choice is absent or the formal definition of the reason why the color choices are missing."
  * ^short = "Reason for missing color"
  * ^comment = "A comment on the reason."
  * value[x] only boolean or Coding 
  * value[x] from ColorAbsentReasonVS

* extension[validity]
  * ^definition = "The formal definition of the color choice validity period."
  * ^short = "Validity period"
  * ^comment = "A comment on the validity period."
  * value[x] only Period
