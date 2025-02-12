ValueSet: PhoneticAlphabetVS
Id: vs-phonetic-alphabet
Title: "Letters according to NATO phonetic alphabet"
* ^url = "http://the.name.space/fhlintstone/demo/ValueSet/PhoneticAlphabet"
* include codes from system PhoneticAlphabetCS

ValueSet: NamedColorsVS
Id: vs-named-colors
Title: "Named colors available in a variety of UI frameworks"
* ^url = "http://the.name.space/fhlintstone/demo/ValueSet/NamedColors"
* include codes from system NamedColorsCS

ValueSet: BasicColorsVS
Id: vs-basic-colors
Title: "Basic colors available in a variety of UI frameworks"
* ^url = "http://the.name.space/fhlintstone/demo/ValueSet/BasicColors"
* NamedColorsCS#Black "Black"
* NamedColorsCS#Blue "Blue"
* NamedColorsCS#Lime "Lime"
* NamedColorsCS#Cyan "Cyan"
* NamedColorsCS#Red "Red"
* NamedColorsCS#Magenta "Magenta"
* NamedColorsCS#Yellow "Yellow"
* NamedColorsCS#White "White"

ValueSet: ColorAbsentReasonVS
Id: vs-color-absent-reason
Title: "Reasons why a color might not be documented"
* ^url = "http://the.name.space/fhlintstone/demo/ValueSet/ColorAbsentReason"
* $DataAbsentReason#asked-unknown
* $DataAbsentReason#asked-declined
* $DataAbsentReason#not-asked
