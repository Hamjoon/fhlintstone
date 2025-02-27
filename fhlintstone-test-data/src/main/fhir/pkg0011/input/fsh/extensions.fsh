Extension: TestSingleExtension
Id: test-extension-single
Context: Patient
Title: "Single Extension"
Description: "Complex Extension (used with multiplicity 0..1)"
* ^url = "http://the.name.space/fhlintstone/test/pkg0011/test-extension-single"
* extension contains 
    fieldOne 0..* and
    fieldTwo 0..1 and
    fieldThree 1..* and
    fieldFour 1..1
* extension[fieldOne].value[x] only string
* extension[fieldTwo].value[x] only date
* extension[fieldThree].value[x] only integer
* extension[fieldFour].value[x] only boolean  

Extension: TestMultipleExtension
Id: test-extension-multiple
Context: Patient
Title: "Multiple Extension"
Description: "Complex Extension (used with multiplicity 0..*)"
* ^url = "http://the.name.space/fhlintstone/test/pkg0011/test-extension-multiple"
* extension contains 
    fieldFive 0..* and
    fieldSix 0..1 and
    fieldSeven 1..* and
    fieldEight 1..1
* extension[fieldFive].value[x] only Period
* extension[fieldSix].value[x] only Coding
* extension[fieldSeven].value[x] only CodeableConcept
* extension[fieldEight].value[x] only Quantity  

