XML Security Lab | English edition | JDK 21
Extract the entire ZIP file before opening the applications.
On Windows, double-click Encrypt.bat or Sign.bat.
On any desktop with JDK 21, open a terminal in the Lab folder and run either command.
java -jar XmlEncrypt.jar
java -jar XmlSign.jar

Click Browse... to choose an XML file. See XML_Security_Lab_EN.pdf for example paths and scopes.
Use the same account for all exercises. Keep the private keys in .xml-security-lab private.
These keys are unencrypted. Use sample data only.

To compile and run the source code and tests, use the following commands.
javac -encoding UTF-8 Lab.java XmlEncrypt.java XmlSign.java LabTest.java
java LabTest
java XmlEncrypt
java XmlSign
