Extension: TestExtensionSimple
Id: test-extension-simple
Context: Patient
Title: "Simple Extension"
Description: "Simple Extension with multi-type element"
* ^url = "http://fhlintstone.de/test/pkg0018/test-extension-simple"
* value[x] 0..1
* value[x] only string or dateTime or boolean

Extension: TestExtensionComplex
Id: test-extension-complex
Context: Patient
Title: "Complex Extension"
Description: "Complex Extension with multi-type element"
* ^url = "http://fhlintstone.de/test/pkg0018/test-extension-complex"
* extension contains
    data 0..1 and
    validity 1..1 and
    choice 0..1

* extension[data]
  * ^definition = "The actual data."
  * ^short = "Data"
  * value[x] 1..1
  * value[x] only string or dateTime or boolean

* extension[validity]
  * ^definition = "The formal definition of the validity period."
  * ^short = "Validity"
  * value[x] only Period

* extension[choice] only TestSubExtensionString or TestSubExtensionDatetime

Extension: TestSubExtensionString
Id: test-sub-extension-string
Context: Patient
Title: "String Sub-Extension"
Description: "Simple sub-extension with string value"
* ^url = "http://fhlintstone.de/test/pkg0018/test-sub-extension-string"
* value[x] 0..1
* value[x] only string

Extension: TestSubExtensionDatetime
Id: test-sub-extension-datetime
Context: Patient
Title: "DateTime Sub-Extension"
Description: "Simple sub-extension with datetime value"
* ^url = "http://fhlintstone.de/test/pkg0018/test-sub-extension-datetime"
* value[x] 0..1
* value[x] only dateTime
