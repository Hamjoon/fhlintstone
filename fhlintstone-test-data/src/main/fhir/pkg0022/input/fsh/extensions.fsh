Extension: LevelOneExtension
Id: test-extension-level-one
Context: Patient
Title: "Level One Extension"
Description: "Complex Extension on Level One (extends Patient)"
* ^url = "http://fhlintstone.org/test/pkg0022/test-extension-level-one"
* extension contains 
    stringField 0..* and
    LevelTwoExtension named levelTwo 0..*
* extension[stringField]
  * ^definition = "The formal definition of the Level One String Field."
  * ^short = "String Field on Level One"
  * ^comment = "A comment on the Level One String Field."
  * value[x] only string

Extension: LevelTwoExtension
Id: test-extension-level-two
Context: Extension
Title: "Level Two Extension"
Description: "Complex Extension on Level Two (extends the Level One Extension)"
* ^url = "http://fhlintstone.org/test/pkg0022/test-extension-level-two"
* extension contains 
    stringField 0..* and
    LevelThreeExtension named levelThree 0..*
* extension[stringField]
  * ^definition = "The formal definition of the Level Two String Field."
  * ^short = "String Field on Level Two"
  * ^comment = "A comment on the Level Two String Field."
  * value[x] only string

Extension: LevelThreeExtension
Id: test-extension-level-three
Context: Extension
Title: "Level Three Extension"
Description: "Complex Extension on Level Three (extends the Level Two Extension)"
* ^url = "http://fhlintstone.org/test/pkg0022/test-extension-level-three"
* extension contains 
    stringField 0..*  
* extension[stringField]
  * ^definition = "The formal definition of the Level Three String Field."
  * ^short = "String Field on Level Three"
  * ^comment = "A comment on the Level Three String Field."
  * value[x] only string  