# BVA Analysis for Player

## Method 1: ```public List<Card> getHand()```
### Step 1-3 Results
|        | Input                            | (if more to consider for input)              | Output                                                |
| ------ | -------------------------------- | -------------------------------------------- | ----------------------------------------------------- |
| Step 1 | Internal `hand` list with 1 card | Injected via constructor from `Instantiator` | A new `ArrayList` instance containing the same card   |
| Step 2 | `List<Card>` (object reference)  | Caller receives the result of `getHand()`    | Should not return the same reference as internal list |
| Step 3 | Clear the returned list          | `player.getHand().size()` remains 1          | Confirms internal state is unaffected                 |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION

|             | System under test                         | Expected output                                 | Implemented?                  |
| ----------- | ----------------------------------------- | ----------------------------------------------- | ----------------------------- |
| Test Case 1 | Call `getHand()` and modify returned list | Internal list remains unchanged                 | ✅                             |
| Test Case 2 | Internal list has exactly 1 card          | Returned list also contains exactly 1 card      | ✅                             |
| Test Case 3 | Clear the returned list                   | `player.getHand().size()` still returns 1       | ✅                             |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
