Extension: PhoneticLetterExtension
Id: ext-phonetic-letter
Context: Patient
Title: "Phonetic Letters"
Description: "Phonetic letters assigned to a Patient"
* ^url = "http://fhlintstone.org/StructureDefinition/PhoneticLetterExtension"
* value[x] 1..1
* value[x] only string
* value[x] from PhoneticAlphabetVS (required)

Extension: ColorExtension
Id: ext-color
Context: SpecializedPatient
Title: "Color Information"
Description: "Color values assigned to a Patient"
* ^url = "http://fhlintstone.org/StructureDefinition/ColorExtension"
* extension contains
    basicColor 0..1 and
    fullColor 0..1 and
    colorMissingReason 0..1 and
    validity 1..1
* extension[basicColor]
  * ^definition = "The formal definition of the basic color choice."
  * ^short = "Basic color choice"
  * ^comment = "A comment on the basic color choice."
  * value[x] only Coding
  * value[x] from BasicColorsVS (required)

* extension[fullColor]
  * ^definition = "The formal definition of the full color choice."
  * ^short = "Full color choice"
  * ^comment = "A comment on the full color choice."
  * value[x] only Coding
  * value[x] from NamedColorsVS (required)

* extension[colorMissingReason]
  * ^definition = "The formal definition of the reason why the color choices are missing."
  * ^short = "Reason for missing color"
  * ^comment = "A comment on the reason."
  * value[x] only Coding
  * value[x] from ColorAbsentReasonVS (required)

* extension[validity]
  * ^definition = "The formal definition of the color choice validity period."
  * ^short = "Validity period"
  * ^comment = "A comment on the validity period."
  * value[x] only Period
