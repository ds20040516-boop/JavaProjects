Number Guessing Game

A zero-dependency Java command-line game where the computer picks a secret number from 1 to 100, and you try to guess it before running out of chances.

Features

• Difficulty levels: Choose between Easy (10 chances), Medium (5 chances), and Hard (3 chances).
• Higher/lower feedback: Tells you whether the secret number is greater or less than each wrong guess and displays remaining chances.
• One-time hint system: Type hint during any round to reveal whether the number is even or odd and its 10-number range (1–10, 11–20, up to 91–100) without using a chance.
• Round timer: Tracks how many seconds each round takes using System.nanoTime().
• Multiple rounds & session high scores: Play as many rounds as you want and track your fewest winning attempts separately for each difficulty level.
• Input validation: Handles non-numeric input, out-of-range guesses, and invalid menu choices without crashing.

Project Structure

Show Code
Download diagram SVG

Prerequisites

• Java Development Kit (JDK) installed and available on your PATH.

How to Compile and Run

1. Open a terminal inside the NumberGuessingGame folder:bash
   cd NumberGuessingGame
   Use code with caution.
2. Compile all Java source files:bash
   javac *.java
   Use code with caution.
3. Run the game:bash
   java Main
   Use code with caution.

Sample Gameplay

text
Welcome to the Number Guessing Game!
I'm thinking of a number between 1 and 100.
Guess the number before your chances run out.
Tip: Type 'hint' during a round for one clue (does not cost a chance).

Please select the difficulty level:
1. Easy (10 chances)
2. Medium (5 chances)
3. Hard (3 chances)
   Enter your choice: 2

Great! You have selected the Medium difficulty level.
You have 5 chances to guess the correct number.
Let's start the game!
Enter your guess: 50
Incorrect! The number is less than 50.
Chances left: 4
Enter your guess: 25
Incorrect! The number is greater than 25.
Chances left: 3
Enter your guess: 35
Incorrect! The number is less than 35.
Chances left: 2
Enter your guess: 30
Congratulations! You guessed the correct number in 4 attempts (12.4 seconds).
New high score for Medium: 4!
Use code with caution.