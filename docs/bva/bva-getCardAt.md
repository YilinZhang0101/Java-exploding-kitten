# BVA Analysis for PLAYER

## Method 1: ```public Card getCardAt(int index)```
### Step 1-3 Results
|        | Input                                          | (if more to consider for input)          | Output                             |
| ------ | ---------------------------------------------- | ---------------------------------------- | ---------------------------------- |
| Step 1 | `index`                                        | Must be within \[0, hand.size()-1]       | Card at that index or Exception    |
| Step 2 | `int`                                          | boundary values around size 0 and size n | Card or `IllegalArgumentException` |
| Step 3 | `-1`, `0`, `1`, `hand.size()`, `> hand.size()` | Valid and invalid boundaries             | Card / Exception                   |

### Step 4:
##### All-combination or each-choice: each choice
| Test Case # | System Under Test                       | Expected Output                   | Implemented? |
|-------------| --------------------------------------- | --------------------------------- | ------------ |
| 1           | `hand = [A, B], index = 0`              | Returns Card A                    | ✅ Yes        |
| 2           | `hand = [A, B], index = 1`              | Returns Card B                    | ✅ Yes        |
| 3           | `hand = [A], index = -1`                | Throws `IllegalArgumentException` | ✅ Yes        |
| 4           | `hand = [A], index = 1`                 | Throws `IllegalArgumentException` | ✅ Yes        |
| 5           | `hand = [A], index = 0`                 | Returns Card A                    | ✅ Yes        |





## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
