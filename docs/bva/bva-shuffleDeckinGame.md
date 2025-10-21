# BVA Analysis for Game

## Method 1: ```shuffleDeck()```
### Step 1-3 Results
|        | Input                          | (More for Input)     | Output           |
| ------ | ------------------------------ | -------------------- | ---------------- |
| Step 1 | No parameters                  | Uses internal Deck   | Deck is shuffled |
| Step 2 | Method call (no argument)      | Triggers side effect | Void             |
| Step 3 | `deck.shuffleDeck()` triggered |                      | No Exception     |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION
|             | System under test     | Expected output                  | Implemented? |
| ----------- |-----------------------|----------------------------------|--------------|
| Test Case 1 | `game.shuffleDeck()`  | `deck.shuffleDeck()` is called   | ✅ Yes        |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
