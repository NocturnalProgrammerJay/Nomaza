# Nozama

A Java shopping app with a buyer side and a seller side.

**[Try the web version](https://jamarandrade-demos.netlify.app/nozama)**, rebuilt in JavaScript with the same store rules.

[![The web version of Nozama, showing a T-shirt, headphones and other products](images/demo.jpg)](https://jamarandrade-demos.netlify.app/nozama)

## Run the Java app

You need Java 17 or newer and Maven.

```
cd Nozama
mvn package
java -jar target/nozama.jar
```

Choose **Shop as the buyer** or **Run the store** on the first screen. In an IDE, run `NozamaGui.Start` from the project folder.

## What we built

This was a team project for our object-oriented design class at Florida Atlantic University in fall 2022, with Jordan Diaz and Eyan Eubanks. We worked in Scrum sprints. I worked on the design patterns, class design, UML diagrams, Javadoc and JUnit tests.

## What I changed in 2026

I redrew every screen and fixed these bugs:

- An order with two sellers paid only the last one. Now each seller is paid for their own products.
- Coupons lowered the buyer's price but not the seller's sales.
- Saving added line breaks after commas inside names and descriptions.
- Typing something that isn't a price was saved, and broke the store the next time it opened. Now it's checked first.
- New bundles all shared one ID.

## Put the Java app on a web page

Copy `Nozama/target/nozama.jar` next to `Nozama/web/index.html` and `Nozama/web/start.js`, then serve that folder. It runs with CheerpJ, which is free for personal use.

## The original design

![Class diagram from 2022](https://user-images.githubusercontent.com/96387037/211725390-5e460cf7-bf2d-4c6f-a0c9-578a13c72558.png)
