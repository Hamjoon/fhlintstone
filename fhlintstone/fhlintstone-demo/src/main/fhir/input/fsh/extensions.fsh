Extension: PhoneticLetterExtension
Id: ext-phonetic-letter
Context: Patient
Title: "Phonetic Letters"
Description: "Phonetic letters assigned to a Patient"
* ^url = "http://the.name.space/fhlintstone/StructureDefinition/PhoneticLetterExtension"
* value[x] 1..1
* value[x] only string
* value[x] from PhoneticAlphabetVS (required)

Extension: ColorExtension
Id: ext-color
Context: SpecializedPatient
Title: "Color Information"
Description: "Color values assigned to a Patient"
* ^url = "http://the.name.space/fhlintstone/StructureDefinition/ColorExtension"
* extension contains
    basicColor 0..1 and
    fullColor 0..1 and
    colorMissingReason 0..1 and
    validity 1..1
* extension[basicColor].value[x] only Coding
* extension[basicColor].value[x] from BasicColorsVS (required)
* extension[fullColor].value[x] only Coding
* extension[fullColor].value[x] from NamedColorsVS (required)
* extension[colorMissingReason].value[x] only Coding
* extension[colorMissingReason].value[x] from ColorAbsentReasonVS (required)
* extension[validity].value[x] only Period

