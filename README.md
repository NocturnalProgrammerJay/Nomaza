# JAVA GUI SHOPPING CART APPLICATION 
## Object-Oriented-Design-Programming-Group-Project FALL 2022

My responsibilities included implementing design patterns, creating concrete classes/interfaces, creating UML diagrams, JavaDocs, and JUnit testing.

### Run it

You need Java 17 or newer and Maven.

```
cd Nozama
mvn package
java -jar target/nozama.jar
```

Choose **Shop as the buyer** or **Run the store** on the first screen. In an IDE, run `NozamaGui.Start` from the project folder.

### Put it on a web page

Copy `Nozama/target/nozama.jar` next to `Nozama/web/index.html` and `Nozama/web/start.js`, then serve that folder. It runs with CheerpJ, which is free for personal use.

### 2026 redesign

Every screen was redrawn, and these bugs were fixed:

- An order with two sellers paid only the last one. Now each seller is paid for their own products.
- Coupons lowered the buyer's price but not the seller's sales.
- Saving added line breaks after commas inside names and descriptions.
- Typing something that isn't a price was saved, and broke the store the next time it opened. Now it's checked first.
- New bundles all shared one ID.

Note: This project was completed as a team following Scrum methodologies.

![image](https://user-images.githubusercontent.com/96387037/211725390-5e460cf7-bf2d-4c6f-a0c9-578a13c72558.png)
